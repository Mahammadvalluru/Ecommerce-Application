package com.ecommerce.app.dto;

import jakarta.validation.constraints.*;
import lombok.*;
import java.math.BigDecimal;
import java.util.List;

public class CartDto {

    @Getter @Setter @NoArgsConstructor @AllArgsConstructor
    public static class AddItemRequest {
        @NotNull private Long productId;
        private Long variantId;
        @Min(1) private int quantity = 1;
    }

    @Getter @Setter @NoArgsConstructor @AllArgsConstructor
    public static class UpdateQuantityRequest {
        @Min(1) private int quantity;
    }

    @Getter @Setter @NoArgsConstructor @AllArgsConstructor
    public static class MergeCartRequest {
        private List<AddItemRequest> items;
    }

    @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
    public static class CartResponse {
        private List<CartItemResponse> items;
        private BigDecimal subtotal;
        private int totalItems;
    }

    @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
    public static class CartItemResponse {
        private Long id;
        private Long productId;
        private String productName;
        private String productSlug;
        private String primaryImage;
        private Long variantId;
        private String variantInfo;
        private BigDecimal unitPrice;
        private BigDecimal totalPrice;
        private int quantity;
        private int availableStock;
    }
}
