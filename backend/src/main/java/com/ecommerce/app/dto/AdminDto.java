package com.ecommerce.app.dto;

import jakarta.validation.constraints.*;
import lombok.*;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

public class AdminDto {

    @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
    public static class DashboardStats {
        private BigDecimal totalRevenue;
        private long totalOrders;
        private long ordersToday;
        private long newUsersToday;
        private List<LowStockAlert> lowStockAlerts;
        private Map<String, Long> ordersByStatus;
    }

    @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
    public static class LowStockAlert {
        private Long productId;
        private String productName;
        private int stockQuantity;
    }

    @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
    public static class SalesReport {
        private List<RevenueByDate> revenueByDate;
        private List<TopProduct> topProducts;
        private BigDecimal totalRevenue;
        private long totalOrders;
    }

    @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
    public static class RevenueByDate {
        private String date;
        private BigDecimal revenue;
    }

    @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
    public static class TopProduct {
        private String productName;
        private long totalQuantity;
        private BigDecimal totalRevenue;
    }

    @Getter @Setter @NoArgsConstructor @AllArgsConstructor
    public static class CouponRequest {
        @NotBlank private String code;
        private String description;
        @NotBlank private String discountType;
        @NotNull @DecimalMin("0.01") private BigDecimal discountValue;
        private BigDecimal minOrderAmount;
        private BigDecimal maxDiscountAmount;
        private Integer usageLimit;
        @NotNull private String expiryDate;
    }

    @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
    public static class CouponResponse {
        private Long id;
        private String code;
        private String description;
        private String discountType;
        private BigDecimal discountValue;
        private BigDecimal minOrderAmount;
        private BigDecimal maxDiscountAmount;
        private Integer usageLimit;
        private int usedCount;
        private String expiryDate;
        private boolean active;
    }
}
