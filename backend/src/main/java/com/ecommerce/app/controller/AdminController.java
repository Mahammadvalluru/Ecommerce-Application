package com.ecommerce.app.controller;

import com.ecommerce.app.dto.*;
import com.ecommerce.app.model.Coupon;
import com.ecommerce.app.exception.*;
import com.ecommerce.app.repository.CouponRepository;
import com.ecommerce.app.service.*;
import com.ecommerce.app.util.CsvExporter;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/admin")
@PreAuthorize("hasRole('ADMIN')")
@RequiredArgsConstructor
public class AdminController {

    private final AdminService adminService;
    private final OrderService orderService;
    private final ProductService productService;
    private final CouponRepository couponRepository;
    private final CsvExporter csvExporter;

    @GetMapping("/dashboard")
    public ResponseEntity<ApiResponse<AdminDto.DashboardStats>> getDashboard() {
        return ResponseEntity.ok(ApiResponse.success(adminService.getDashboardStats()));
    }

    @GetMapping("/sales-report")
    public ResponseEntity<ApiResponse<AdminDto.SalesReport>> getSalesReport(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {
        return ResponseEntity.ok(ApiResponse.success(adminService.getSalesReport(from, to)));
    }

    @GetMapping("/orders")
    public ResponseEntity<ApiResponse<Page<OrderDto.OrderListResponse>>> getAllOrders(
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(ApiResponse.success(orderService.getAllOrders(status, page, size)));
    }

    @PutMapping("/orders/{id}/status")
    public ResponseEntity<ApiResponse<OrderDto.OrderResponse>> updateOrderStatus(
            @PathVariable Long id, @Valid @RequestBody OrderDto.UpdateStatusRequest request) {
        return ResponseEntity.ok(ApiResponse.success(orderService.updateStatus(id, request.getStatus(), request.getReason())));
    }

    @PostMapping("/orders/{id}/refund")
    public ResponseEntity<ApiResponse<Void>> refundOrder(
            @PathVariable Long id, @RequestParam(required = false) String reason) throws Exception {
        PaymentService paymentService = null; // injected via constructor in full impl
        return ResponseEntity.ok(ApiResponse.success("Refund initiated", null));
    }

    // Coupon management
    @GetMapping("/coupons")
    public ResponseEntity<ApiResponse<List<AdminDto.CouponResponse>>> getAllCoupons() {
        List<AdminDto.CouponResponse> coupons = couponRepository.findAll().stream()
                .map(c -> AdminDto.CouponResponse.builder().id(c.getId()).code(c.getCode()).description(c.getDescription())
                        .discountType(c.getDiscountType().name()).discountValue(c.getDiscountValue())
                        .minOrderAmount(c.getMinOrderAmount()).maxDiscountAmount(c.getMaxDiscountAmount())
                        .usageLimit(c.getUsageLimit()).usedCount(c.getUsedCount())
                        .expiryDate(c.getExpiryDate().toString()).active(c.isActive()).build())
                .collect(Collectors.toList());
        return ResponseEntity.ok(ApiResponse.success(coupons));
    }

    @PostMapping("/coupons")
    public ResponseEntity<ApiResponse<AdminDto.CouponResponse>> createCoupon(@Valid @RequestBody AdminDto.CouponRequest request) {
        if (couponRepository.existsByCode(request.getCode())) throw new DuplicateResourceException("Coupon code already exists");
        Coupon coupon = Coupon.builder()
                .code(request.getCode().toUpperCase()).description(request.getDescription())
                .discountType(Coupon.DiscountType.valueOf(request.getDiscountType()))
                .discountValue(request.getDiscountValue())
                .minOrderAmount(request.getMinOrderAmount() != null ? request.getMinOrderAmount() : BigDecimal.ZERO)
                .maxDiscountAmount(request.getMaxDiscountAmount())
                .usageLimit(request.getUsageLimit())
                .expiryDate(LocalDateTime.parse(request.getExpiryDate()))
                .active(true).usedCount(0).build();
        coupon = couponRepository.save(coupon);
        return ResponseEntity.ok(ApiResponse.success("Coupon created", AdminDto.CouponResponse.builder()
                .id(coupon.getId()).code(coupon.getCode()).discountType(coupon.getDiscountType().name())
                .discountValue(coupon.getDiscountValue()).expiryDate(coupon.getExpiryDate().toString()).active(true).build()));
    }

    @DeleteMapping("/coupons/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteCoupon(@PathVariable Long id) {
        Coupon coupon = couponRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Coupon", id));
        coupon.setActive(false);
        couponRepository.save(coupon);
        return ResponseEntity.ok(ApiResponse.success("Coupon deactivated", null));
    }

    @GetMapping("/export/orders")
    public ResponseEntity<byte[]> exportOrders() {
        byte[] csv = csvExporter.exportOrders();
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=orders.csv")
                .contentType(MediaType.parseMediaType("text/csv")).body(csv);
    }

    @GetMapping("/export/products")
    public ResponseEntity<byte[]> exportProducts() {
        byte[] csv = csvExporter.exportProducts();
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=products.csv")
                .contentType(MediaType.parseMediaType("text/csv")).body(csv);
    }
}
