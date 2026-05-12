package com.ecommerce.app.controller;

import com.ecommerce.app.dto.*;
import com.ecommerce.app.security.UserPrincipal;
import com.ecommerce.app.service.AddressService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/addresses")
@RequiredArgsConstructor
public class AddressController {

    private final AddressService addressService;

    @GetMapping
    public ResponseEntity<ApiResponse<List<AddressDto.AddressResponse>>> getAddresses(@AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(ApiResponse.success(addressService.getUserAddresses(principal.getId())));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<AddressDto.AddressResponse>> createAddress(
            @AuthenticationPrincipal UserPrincipal principal, @Valid @RequestBody AddressDto.CreateRequest request) {
        return ResponseEntity.ok(ApiResponse.success("Address saved", addressService.createAddress(principal.getId(), request)));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<AddressDto.AddressResponse>> updateAddress(
            @AuthenticationPrincipal UserPrincipal principal, @PathVariable Long id, @Valid @RequestBody AddressDto.CreateRequest request) {
        return ResponseEntity.ok(ApiResponse.success(addressService.updateAddress(principal.getId(), id, request)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteAddress(
            @AuthenticationPrincipal UserPrincipal principal, @PathVariable Long id) {
        addressService.deleteAddress(principal.getId(), id);
        return ResponseEntity.ok(ApiResponse.success("Address deleted", null));
    }
}
