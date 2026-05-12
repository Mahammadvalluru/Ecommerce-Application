package com.ecommerce.app.dto;

import jakarta.validation.constraints.*;
import lombok.*;
import java.math.BigDecimal;
import java.util.List;

public class ProductDto {

    @Getter @Setter @NoArgsConstructor @AllArgsConstructor
    public static class CreateRequest {
        @NotBlank @Size(max = 255) private String name;
        private String description;
        private String shortDescription;
        @NotNull @DecimalMin("0.01") private BigDecimal price;
        @DecimalMin("0") @DecimalMax("100") private BigDecimal discountPercent;
        @Min(0) private int stockQuantity;
        private Long categoryId;
        private List<VariantRequest> variants;
    }

    @Getter @Setter @NoArgsConstructor @AllArgsConstructor
    public static class UpdateRequest {
        @Size(max = 255) private String name;
        private String description;
        private String shortDescription;
        @DecimalMin("0.01") private BigDecimal price;
        @DecimalMin("0") @DecimalMax("100") private BigDecimal discountPercent;
        @Min(0) private Integer stockQuantity;
        private Long categoryId;
        private Boolean active;
    }

    @Getter @Setter @NoArgsConstructor @AllArgsConstructor
    public static class VariantRequest {
        @NotBlank private String sku;
        private String size;
        private String color;
        private BigDecimal priceOverride;
        @Min(0) private int stockQuantity;
    }

    @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
    public static class ProductResponse {
        private Long id;
        private String name;
        private String slug;
        private String description;
        private String shortDescription;
        private BigDecimal price;
        private BigDecimal discountPercent;
        private BigDecimal effectivePrice;
        private int stockQuantity;
        private CategoryResponse category;
        private SellerInfo seller;
        private List<ImageResponse> images;
        private List<VariantResponse> variants;
        private BigDecimal averageRating;
        private int reviewCount;
        private int totalSold;
        private boolean active;
        private String createdAt;
    }

    @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
    public static class ProductListResponse {
        private Long id;
        private String name;
        private String slug;
        private BigDecimal price;
        private BigDecimal discountPercent;
        private BigDecimal effectivePrice;
        private int stockQuantity;
        private String primaryImage;
        private BigDecimal averageRating;
        private int reviewCount;
        private String categoryName;
    }

    @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
    public static class ImageResponse {
        private Long id;
        private String url;
        private boolean primary;
        private int sortOrder;
    }

    @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
    public static class VariantResponse {
        private Long id;
        private String sku;
        private String size;
        private String color;
        private BigDecimal priceOverride;
        private int stockQuantity;
        private boolean active;
    }

    @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
    public static class CategoryResponse {
        private Long id;
        private String name;
        private String slug;
    }

    @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
    public static class SellerInfo {
        private Long id;
        private String firstName;
        private String lastName;
    }
}
