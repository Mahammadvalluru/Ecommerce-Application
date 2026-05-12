package com.ecommerce.app.service;

import com.ecommerce.app.dto.ReviewDto;
import com.ecommerce.app.exception.*;
import com.ecommerce.app.model.*;
import com.ecommerce.app.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Service
@RequiredArgsConstructor
public class ReviewService {

    private final ReviewRepository reviewRepository;
    private final ProductRepository productRepository;
    private final OrderRepository orderRepository;
    private final UserRepository userRepository;

    @Transactional
    public ReviewDto.ReviewResponse createOrUpdateReview(Long userId, ReviewDto.CreateRequest request) {
        Product product = productRepository.findByIdAndDeletedFalse(request.getProductId())
                .orElseThrow(() -> new ResourceNotFoundException("Product", request.getProductId()));

        Order order = orderRepository.findById(request.getOrderId())
                .orElseThrow(() -> new ResourceNotFoundException("Order", request.getOrderId()));

        if (!order.getUser().getId().equals(userId)) throw new BadRequestException("You can only review your own orders");
        if (order.getStatus() != Order.OrderStatus.DELIVERED) throw new BadRequestException("You can only review delivered orders");

        boolean hasProduct = order.getItems().stream().anyMatch(oi -> oi.getProduct().getId().equals(request.getProductId()));
        if (!hasProduct) throw new BadRequestException("This product is not in the specified order");

        User user = userRepository.findById(userId).orElseThrow(() -> new ResourceNotFoundException("User", userId));

        Review review = reviewRepository.findByUserIdAndProductId(userId, request.getProductId()).orElse(null);

        if (review == null) {
            review = Review.builder().user(user).product(product).order(order).build();
        }

        review.setRating(request.getRating());
        review.setTitle(request.getTitle());
        review.setComment(request.getComment());
        review = reviewRepository.save(review);

        updateProductRating(product.getId());

        return mapToResponse(review);
    }

    public Page<ReviewDto.ReviewResponse> getProductReviews(Long productId, int page, int size) {
        return reviewRepository.findByProductId(productId, PageRequest.of(page, size, Sort.by("createdAt").descending()))
                .map(this::mapToResponse);
    }

    @Transactional
    public void deleteReview(Long reviewId) {
        Review review = reviewRepository.findById(reviewId)
                .orElseThrow(() -> new ResourceNotFoundException("Review", reviewId));
        Long productId = review.getProduct().getId();
        reviewRepository.delete(review);
        updateProductRating(productId);
    }

    private void updateProductRating(Long productId) {
        Double avgRating = reviewRepository.averageRatingByProductId(productId);
        long count = reviewRepository.countByProductId(productId);
        Product product = productRepository.findById(productId).orElseThrow();
        product.setAverageRating(avgRating != null ? BigDecimal.valueOf(avgRating).setScale(2, RoundingMode.HALF_UP) : BigDecimal.ZERO);
        product.setReviewCount((int) count);
        productRepository.save(product);
    }

    private ReviewDto.ReviewResponse mapToResponse(Review r) {
        return ReviewDto.ReviewResponse.builder()
                .id(r.getId())
                .userName(r.getUser().getFirstName() + " " + r.getUser().getLastName())
                .userAvatar(r.getUser().getAvatarUrl())
                .rating(r.getRating()).title(r.getTitle()).comment(r.getComment())
                .createdAt(r.getCreatedAt().toString()).build();
    }
}
