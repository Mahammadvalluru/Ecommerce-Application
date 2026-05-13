package com.ecommerce.app.controller;

import com.ecommerce.app.dto.ApiResponse;
import com.ecommerce.app.dto.OrderDto;
import com.ecommerce.app.security.UserPrincipal;
import com.ecommerce.app.service.OrderService;
import com.ecommerce.app.service.PaymentService;
import com.ecommerce.app.util.InvoiceGenerator;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;
    private final PaymentService paymentService;
    private final InvoiceGenerator invoiceGenerator;

    @PostMapping
    public ResponseEntity<ApiResponse<OrderDto.OrderResponse>> placeOrder(
            @AuthenticationPrincipal UserPrincipal principal, @Valid @RequestBody OrderDto.PlaceOrderRequest request) {
        return ResponseEntity.ok(ApiResponse.success("Order placed", orderService.placeOrder(principal.getId(), request)));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<OrderDto.OrderListResponse>>> getMyOrders(
            @AuthenticationPrincipal UserPrincipal principal,
            @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "10") int size) {
        Page<OrderDto.OrderListResponse> orders = orderService.getUserOrders(principal.getId(), page, size);
        return ResponseEntity.ok(ApiResponse.success(orders.getContent()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<OrderDto.OrderResponse>> getOrder(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success(orderService.getOrder(id)));
    }

    @PostMapping("/{id}/pay")
    public ResponseEntity<ApiResponse<Map<String, String>>> createPayment(@PathVariable Long id) throws Exception {
        String clientSecret = paymentService.createPaymentIntent(id);
        return ResponseEntity.ok(ApiResponse.success(Map.of("clientSecret", clientSecret)));
    }

    @GetMapping("/{id}/invoice")
    public ResponseEntity<byte[]> downloadInvoice(@PathVariable Long id) {
        OrderDto.OrderResponse order = orderService.getOrder(id);
        byte[] pdf = invoiceGenerator.generateInvoice(order);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=invoice-" + order.getOrderNumber() + ".pdf")
                .contentType(MediaType.APPLICATION_PDF).body(pdf);
    }

    @PutMapping("/{id}/cancel")
    public ResponseEntity<ApiResponse<OrderDto.OrderResponse>> cancelOrder(
            @PathVariable Long id, @RequestParam(required = false) String reason) {
        return ResponseEntity.ok(ApiResponse.success(orderService.updateStatus(id, "CANCELLED", reason)));
    }
}
