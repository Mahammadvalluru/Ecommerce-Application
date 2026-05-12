package com.ecommerce.app.service;

import com.ecommerce.app.dto.CartDto;
import com.ecommerce.app.exception.*;
import com.ecommerce.app.model.*;
import com.ecommerce.app.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CartService {

    private final CartItemRepository cartItemRepository;
    private final ProductRepository productRepository;
    private final ProductVariantRepository productVariantRepository;

    @Transactional
    public CartDto.CartResponse addItem(Long userId, CartDto.AddItemRequest request) {
        Product product = productRepository.findByIdAndDeletedFalse(request.getProductId())
                .orElseThrow(() -> new ResourceNotFoundException("Product", request.getProductId()));

        int availableStock = product.getStockQuantity();
        if (request.getVariantId() != null) {
            ProductVariant variant = productVariantRepository.findById(request.getVariantId())
                    .orElseThrow(() -> new ResourceNotFoundException("Variant", request.getVariantId()));
            availableStock = variant.getStockQuantity();
        }

        CartItem existing = cartItemRepository.findByUserIdAndProductIdAndVariantId(
                userId, request.getProductId(), request.getVariantId()).orElse(null);

        if (existing != null) {
            int newQty = existing.getQuantity() + request.getQuantity();
            if (newQty > availableStock) throw new BadRequestException("Not enough stock available");
            existing.setQuantity(newQty);
            cartItemRepository.save(existing);
        } else {
            if (request.getQuantity() > availableStock) throw new BadRequestException("Not enough stock available");
            CartItem item = CartItem.builder()
                    .user(User.builder().id(userId).build())
                    .product(product)
                    .variant(request.getVariantId() != null ? ProductVariant.builder().id(request.getVariantId()).build() : null)
                    .quantity(request.getQuantity())
                    .build();
            cartItemRepository.save(item);
        }

        return getCart(userId);
    }

    @Transactional
    public CartDto.CartResponse updateQuantity(Long userId, Long cartItemId, int quantity) {
        CartItem item = cartItemRepository.findById(cartItemId)
                .orElseThrow(() -> new ResourceNotFoundException("CartItem", cartItemId));
        if (!item.getUser().getId().equals(userId)) throw new BadRequestException("Cart item not found");

        int availableStock = item.getVariant() != null ? item.getVariant().getStockQuantity() : item.getProduct().getStockQuantity();
        if (quantity > availableStock) throw new BadRequestException("Not enough stock available");

        item.setQuantity(quantity);
        cartItemRepository.save(item);
        return getCart(userId);
    }

    @Transactional
    public CartDto.CartResponse removeItem(Long userId, Long cartItemId) {
        CartItem item = cartItemRepository.findById(cartItemId)
                .orElseThrow(() -> new ResourceNotFoundException("CartItem", cartItemId));
        if (!item.getUser().getId().equals(userId)) throw new BadRequestException("Cart item not found");
        cartItemRepository.delete(item);
        return getCart(userId);
    }

    public CartDto.CartResponse getCart(Long userId) {
        List<CartItem> items = cartItemRepository.findByUserId(userId);
        List<CartDto.CartItemResponse> itemResponses = items.stream().map(this::mapToCartItemResponse).collect(Collectors.toList());
        BigDecimal subtotal = itemResponses.stream().map(CartDto.CartItemResponse::getTotalPrice).reduce(BigDecimal.ZERO, BigDecimal::add);

        return CartDto.CartResponse.builder()
                .items(itemResponses).subtotal(subtotal).totalItems(items.size()).build();
    }

    @Transactional
    public CartDto.CartResponse mergeGuestCart(Long userId, CartDto.MergeCartRequest request) {
        if (request.getItems() != null) {
            for (CartDto.AddItemRequest item : request.getItems()) {
                try { addItem(userId, item); } catch (Exception ignored) {}
            }
        }
        return getCart(userId);
    }

    @Transactional
    public void clearCart(Long userId) {
        cartItemRepository.deleteByUserId(userId);
    }

    private CartDto.CartItemResponse mapToCartItemResponse(CartItem item) {
        Product p = item.getProduct();
        BigDecimal unitPrice = item.getVariant() != null && item.getVariant().getPriceOverride() != null
                ? item.getVariant().getPriceOverride() : p.getEffectivePrice();
        String primaryImage = p.getImages().stream().filter(ProductImage::isPrimary).findFirst()
                .map(ProductImage::getUrl).orElse(p.getImages().isEmpty() ? null : p.getImages().get(0).getUrl());
        String variantInfo = item.getVariant() != null
                ? (item.getVariant().getSize() != null ? "Size: " + item.getVariant().getSize() : "")
                + (item.getVariant().getColor() != null ? " Color: " + item.getVariant().getColor() : "") : null;
        int availableStock = item.getVariant() != null ? item.getVariant().getStockQuantity() : p.getStockQuantity();

        return CartDto.CartItemResponse.builder()
                .id(item.getId()).productId(p.getId()).productName(p.getName()).productSlug(p.getSlug())
                .primaryImage(primaryImage).variantId(item.getVariant() != null ? item.getVariant().getId() : null)
                .variantInfo(variantInfo).unitPrice(unitPrice).totalPrice(unitPrice.multiply(BigDecimal.valueOf(item.getQuantity())))
                .quantity(item.getQuantity()).availableStock(availableStock)
                .build();
    }
}
