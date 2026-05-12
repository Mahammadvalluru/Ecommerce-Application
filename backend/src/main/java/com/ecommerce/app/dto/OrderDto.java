package com.ecommerce.app.dto;

import jakarta.validation.constraints.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public class OrderDto {

    @Getter @Setter @NoArgsConstructor @AllArgsConstructor
    public static class PlaceOrderRequest {
        @NotNull private Long addressId;
        private String couponCode;
        private String notes;
    }

    @Getter @Setter @NoArgsConstructor @AllArgsConstructor
    public static class UpdateStatusRequest {
        @NotNull private String status;
        private String reason;
    }

    @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
    public static class OrderResponse {
        private Long id;
        private String orderNumber;
        private String status;
        private List<OrderItemResponse> items;
        private AddressDto.AddressResponse shippingAddress;
        private BigDecimal subtotal;
        private BigDecimal discountAmount;
        private BigDecimal taxAmount;
        private BigDecimal shippingFee;
        private BigDecimal totalAmount;
        private String couponCode;
        private String notes;
        private String cancelledReason;
        private PaymentInfo payment;
        private String createdAt;
        private String updatedAt;
    }

    @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
    public static class OrderItemResponse {
        private Long id;
        private Long productId;
        private String productName;
        private String variantInfo;
        private int quantity;
        private BigDecimal unitPrice;
        private BigDecimal totalPrice;
    }

    @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
    public static class OrderListResponse {
        private Long id;
        private String orderNumber;
        private String status;
        private BigDecimal totalAmount;
        private int itemCount;
        private String createdAt;
    }

    @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
    public static class PaymentInfo {
        private String paymentIntentId;
        private String status;
        private BigDecimal amount;
        private String paymentMethod;
    }

    @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
    public static class PriceSummary {
        private BigDecimal subtotal;
        private BigDecimal discountAmount;
        private BigDecimal taxAmount;
        private BigDecimal shippingFee;
        private BigDecimal totalAmount;
        private String couponCode;
    }
}
