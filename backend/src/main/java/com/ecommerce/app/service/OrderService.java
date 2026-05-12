package com.ecommerce.app.service;

import com.ecommerce.app.dto.OrderDto;
import com.ecommerce.app.exception.*;
import com.ecommerce.app.model.*;
import com.ecommerce.app.repository.*;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;
    private final CartItemRepository cartItemRepository;
    private final ProductRepository productRepository;
    private final ProductVariantRepository productVariantRepository;
    private final AddressRepository addressRepository;
    private final CouponRepository couponRepository;
    private final UserRepository userRepository;
    private final EmailService emailService;
    private final ObjectMapper objectMapper;

    private static final BigDecimal GST_RATE = new BigDecimal("0.18");
    private static final BigDecimal FREE_SHIPPING_THRESHOLD = new BigDecimal("999");
    private static final BigDecimal SHIPPING_FEE = new BigDecimal("49");

    @Transactional
    public OrderDto.OrderResponse placeOrder(Long userId, OrderDto.PlaceOrderRequest request) {
        User user = userRepository.findById(userId).orElseThrow(() -> new ResourceNotFoundException("User", userId));
        Address address = addressRepository.findByIdAndUserId(request.getAddressId(), userId)
                .orElseThrow(() -> new ResourceNotFoundException("Address", request.getAddressId()));
        List<CartItem> cartItems = cartItemRepository.findByUserId(userId);
        if (cartItems.isEmpty()) throw new BadRequestException("Cart is empty");

        // Calculate subtotal and reserve stock atomically
        BigDecimal subtotal = BigDecimal.ZERO;
        List<OrderItem> orderItems = new ArrayList<>();

        for (CartItem ci : cartItems) {
            Product product = ci.getProduct();
            BigDecimal unitPrice;
            int reserved;

            if (ci.getVariant() != null) {
                ProductVariant variant = ci.getVariant();
                unitPrice = variant.getPriceOverride() != null ? variant.getPriceOverride() : product.getEffectivePrice();
                reserved = productVariantRepository.decrementStock(variant.getId(), ci.getQuantity());
                if (reserved == 0) throw new InsufficientStockException("Insufficient stock for: " + product.getName() + " (" + variant.getSku() + ")");
            } else {
                unitPrice = product.getEffectivePrice();
                reserved = productRepository.decrementStock(product.getId(), ci.getQuantity());
                if (reserved == 0) throw new InsufficientStockException("Insufficient stock for: " + product.getName());
            }

            BigDecimal totalPrice = unitPrice.multiply(BigDecimal.valueOf(ci.getQuantity()));
            subtotal = subtotal.add(totalPrice);

            String variantInfo = ci.getVariant() != null
                    ? (ci.getVariant().getSize() != null ? "Size: " + ci.getVariant().getSize() : "")
                    + (ci.getVariant().getColor() != null ? " Color: " + ci.getVariant().getColor() : "") : null;

            orderItems.add(OrderItem.builder()
                    .product(product).variant(ci.getVariant())
                    .productName(product.getName()).variantInfo(variantInfo)
                    .quantity(ci.getQuantity()).unitPrice(unitPrice).totalPrice(totalPrice)
                    .build());
        }

        // Apply coupon
        BigDecimal discountAmount = BigDecimal.ZERO;
        Coupon coupon = null;
        if (request.getCouponCode() != null && !request.getCouponCode().isBlank()) {
            coupon = couponRepository.findByCodeAndActiveTrue(request.getCouponCode())
                    .orElseThrow(() -> new BadRequestException("Invalid coupon code"));
            if (!coupon.isValid()) throw new BadRequestException("Coupon has expired or reached usage limit");
            if (coupon.getMinOrderAmount() != null && subtotal.compareTo(coupon.getMinOrderAmount()) < 0) {
                throw new BadRequestException("Minimum order amount for this coupon is ₹" + coupon.getMinOrderAmount());
            }

            if (coupon.getDiscountType() == Coupon.DiscountType.PERCENTAGE) {
                discountAmount = subtotal.multiply(coupon.getDiscountValue()).divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
                if (coupon.getMaxDiscountAmount() != null && discountAmount.compareTo(coupon.getMaxDiscountAmount()) > 0) {
                    discountAmount = coupon.getMaxDiscountAmount();
                }
            } else {
                discountAmount = coupon.getDiscountValue();
            }
            coupon.setUsedCount(coupon.getUsedCount() + 1);
            couponRepository.save(coupon);
        }

        BigDecimal afterDiscount = subtotal.subtract(discountAmount);
        BigDecimal taxAmount = afterDiscount.multiply(GST_RATE).setScale(2, RoundingMode.HALF_UP);
        BigDecimal shippingFee = subtotal.compareTo(FREE_SHIPPING_THRESHOLD) >= 0 ? BigDecimal.ZERO : SHIPPING_FEE;
        BigDecimal totalAmount = afterDiscount.add(taxAmount).add(shippingFee);

        String addressSnapshot;
        try {
            addressSnapshot = objectMapper.writeValueAsString(Map.of(
                    "fullName", address.getFullName(), "phone", address.getPhone(),
                    "addressLine1", address.getAddressLine1(), "addressLine2", address.getAddressLine2() != null ? address.getAddressLine2() : "",
                    "city", address.getCity(), "state", address.getState(), "postalCode", address.getPostalCode(), "country", address.getCountry()));
        } catch (Exception e) { addressSnapshot = "{}"; }

        Order order = Order.builder()
                .orderNumber(generateOrderNumber())
                .user(user).address(address).shippingAddressSnapshot(addressSnapshot)
                .status(Order.OrderStatus.PLACED)
                .subtotal(subtotal).discountAmount(discountAmount).taxAmount(taxAmount)
                .shippingFee(shippingFee).totalAmount(totalAmount)
                .coupon(coupon).couponCode(request.getCouponCode()).notes(request.getNotes())
                .build();
        order = orderRepository.save(order);

        for (OrderItem oi : orderItems) {
            oi.setOrder(order);
            orderItemRepository.save(oi);

            // Update total_sold
            Product p = oi.getProduct();
            p.setTotalSold(p.getTotalSold() + oi.getQuantity());
            productRepository.save(p);
        }

        cartItemRepository.deleteByUserId(userId);

        emailService.sendOrderStatusEmail(user.getEmail(), user.getFirstName(), order.getOrderNumber(), "PLACED");

        return mapToOrderResponse(order);
    }

    @Transactional
    public OrderDto.OrderResponse updateStatus(Long orderId, String newStatus, String reason) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order", orderId));

        Order.OrderStatus status = Order.OrderStatus.valueOf(newStatus);
        order.setStatus(status);

        if (status == Order.OrderStatus.CANCELLED || status == Order.OrderStatus.RETURNED) {
            order.setCancelledReason(reason);
            // Restore stock
            for (OrderItem oi : order.getItems()) {
                if (oi.getVariant() != null) {
                    productVariantRepository.incrementStock(oi.getVariant().getId(), oi.getQuantity());
                } else {
                    productRepository.incrementStock(oi.getProduct().getId(), oi.getQuantity());
                }
            }
        }

        order = orderRepository.save(order);
        User user = order.getUser();
        emailService.sendOrderStatusEmail(user.getEmail(), user.getFirstName(), order.getOrderNumber(), newStatus);
        return mapToOrderResponse(order);
    }

    public Page<OrderDto.OrderListResponse> getUserOrders(Long userId, int page, int size) {
        return orderRepository.findByUserId(userId, PageRequest.of(page, size, Sort.by("createdAt").descending()))
                .map(this::mapToListResponse);
    }

    public Page<OrderDto.OrderListResponse> getAllOrders(String status, int page, int size) {
        if (status != null && !status.isBlank()) {
            return orderRepository.findByStatus(Order.OrderStatus.valueOf(status), PageRequest.of(page, size, Sort.by("createdAt").descending()))
                    .map(this::mapToListResponse);
        }
        return orderRepository.findAll(PageRequest.of(page, size, Sort.by("createdAt").descending()))
                .map(this::mapToListResponse);
    }

    public OrderDto.OrderResponse getOrder(Long orderId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order", orderId));
        return mapToOrderResponse(order);
    }

    public OrderDto.OrderResponse getOrderByNumber(String orderNumber) {
        Order order = orderRepository.findByOrderNumber(orderNumber)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found: " + orderNumber));
        return mapToOrderResponse(order);
    }

    private String generateOrderNumber() {
        return "SV-" + System.currentTimeMillis() + "-" + new Random().nextInt(9000 + 1000);
    }

    private OrderDto.OrderResponse mapToOrderResponse(Order o) {
        List<OrderDto.OrderItemResponse> items = o.getItems().stream()
                .map(oi -> OrderDto.OrderItemResponse.builder()
                        .id(oi.getId()).productId(oi.getProduct().getId()).productName(oi.getProductName())
                        .variantInfo(oi.getVariantInfo()).quantity(oi.getQuantity())
                        .unitPrice(oi.getUnitPrice()).totalPrice(oi.getTotalPrice()).build())
                .collect(Collectors.toList());

        OrderDto.PaymentInfo paymentInfo = null;
        if (o.getPayment() != null) {
            Payment p = o.getPayment();
            paymentInfo = OrderDto.PaymentInfo.builder()
                    .paymentIntentId(p.getStripePaymentIntentId()).status(p.getStatus().name())
                    .amount(p.getAmount()).paymentMethod(p.getPaymentMethod()).build();
        }

        return OrderDto.OrderResponse.builder()
                .id(o.getId()).orderNumber(o.getOrderNumber()).status(o.getStatus().name())
                .items(items).subtotal(o.getSubtotal()).discountAmount(o.getDiscountAmount())
                .taxAmount(o.getTaxAmount()).shippingFee(o.getShippingFee()).totalAmount(o.getTotalAmount())
                .couponCode(o.getCouponCode()).notes(o.getNotes()).cancelledReason(o.getCancelledReason())
                .payment(paymentInfo).createdAt(o.getCreatedAt().toString()).updatedAt(o.getUpdatedAt().toString())
                .build();
    }

    private OrderDto.OrderListResponse mapToListResponse(Order o) {
        return OrderDto.OrderListResponse.builder()
                .id(o.getId()).orderNumber(o.getOrderNumber()).status(o.getStatus().name())
                .totalAmount(o.getTotalAmount()).itemCount(o.getItems().size())
                .createdAt(o.getCreatedAt().toString()).build();
    }
}
