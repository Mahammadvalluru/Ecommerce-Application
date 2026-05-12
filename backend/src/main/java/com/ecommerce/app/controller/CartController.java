package com.ecommerce.app.controller;

import com.ecommerce.app.dto.ApiResponse;
import com.ecommerce.app.dto.CartDto;
import com.ecommerce.app.security.UserPrincipal;
import com.ecommerce.app.service.CartService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/cart")
@RequiredArgsConstructor
public class CartController {

    private final CartService cartService;

    @GetMapping
    public ResponseEntity<ApiResponse<CartDto.CartResponse>> getCart(@AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(ApiResponse.success(cartService.getCart(principal.getId())));
    }

    @PostMapping("/items")
    public ResponseEntity<ApiResponse<CartDto.CartResponse>> addItem(
            @AuthenticationPrincipal UserPrincipal principal, @Valid @RequestBody CartDto.AddItemRequest request) {
        return ResponseEntity.ok(ApiResponse.success("Item added to cart", cartService.addItem(principal.getId(), request)));
    }

    @PutMapping("/items/{itemId}")
    public ResponseEntity<ApiResponse<CartDto.CartResponse>> updateQuantity(
            @AuthenticationPrincipal UserPrincipal principal, @PathVariable Long itemId, @Valid @RequestBody CartDto.UpdateQuantityRequest request) {
        return ResponseEntity.ok(ApiResponse.success(cartService.updateQuantity(principal.getId(), itemId, request.getQuantity())));
    }

    @DeleteMapping("/items/{itemId}")
    public ResponseEntity<ApiResponse<CartDto.CartResponse>> removeItem(
            @AuthenticationPrincipal UserPrincipal principal, @PathVariable Long itemId) {
        return ResponseEntity.ok(ApiResponse.success(cartService.removeItem(principal.getId(), itemId)));
    }

    @PostMapping("/merge")
    public ResponseEntity<ApiResponse<CartDto.CartResponse>> mergeGuestCart(
            @AuthenticationPrincipal UserPrincipal principal, @RequestBody CartDto.MergeCartRequest request) {
        return ResponseEntity.ok(ApiResponse.success(cartService.mergeGuestCart(principal.getId(), request)));
    }

    @DeleteMapping
    public ResponseEntity<ApiResponse<Void>> clearCart(@AuthenticationPrincipal UserPrincipal principal) {
        cartService.clearCart(principal.getId());
        return ResponseEntity.ok(ApiResponse.success("Cart cleared", null));
    }
}
