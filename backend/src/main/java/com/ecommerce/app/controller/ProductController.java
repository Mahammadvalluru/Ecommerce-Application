package com.ecommerce.app.controller;

import com.ecommerce.app.dto.ApiResponse;
import com.ecommerce.app.dto.ProductDto;
import com.ecommerce.app.security.UserPrincipal;
import com.ecommerce.app.service.ProductService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/products")
@RequiredArgsConstructor
public class ProductController {

    private final ProductService productService;

    @GetMapping
    public ResponseEntity<ApiResponse<List<ProductDto.ProductListResponse>>> getProducts(
            @RequestParam(required = false) String search, @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) BigDecimal minPrice, @RequestParam(required = false) BigDecimal maxPrice,
            @RequestParam(required = false) Integer minRating, @RequestParam(required = false) Boolean inStock,
            @RequestParam(defaultValue = "newest") String sort,
            @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "12") int size) {
        Page<ProductDto.ProductListResponse> products = productService.getProducts(search, categoryId, minPrice, maxPrice, minRating, inStock, sort, page, size);
        ApiResponse.PageInfo pageInfo = new ApiResponse.PageInfo(products.getNumber(), products.getSize(), products.getTotalElements(), products.getTotalPages());
        return ResponseEntity.ok(ApiResponse.success("Products retrieved", products.getContent(), pageInfo));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<ProductDto.ProductResponse>> getProduct(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success(productService.getProduct(id)));
    }

    @GetMapping("/slug/{slug}")
    public ResponseEntity<ApiResponse<ProductDto.ProductResponse>> getProductBySlug(@PathVariable String slug) {
        return ResponseEntity.ok(ApiResponse.success(productService.getProductBySlug(slug)));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('SELLER','ADMIN')")
    public ResponseEntity<ApiResponse<ProductDto.ProductResponse>> createProduct(
            @Valid @RequestBody ProductDto.CreateRequest request, @AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(ApiResponse.success("Product created", productService.createProduct(request, principal.getId())));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('SELLER','ADMIN')")
    public ResponseEntity<ApiResponse<ProductDto.ProductResponse>> updateProduct(
            @PathVariable Long id, @Valid @RequestBody ProductDto.UpdateRequest request, @AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(ApiResponse.success("Product updated", productService.updateProduct(id, request, principal.getId())));
    }

    @PostMapping("/{id}/images")
    @PreAuthorize("hasAnyRole('SELLER','ADMIN')")
    public ResponseEntity<ApiResponse<Void>> uploadImages(
            @PathVariable Long id, @RequestParam("files") MultipartFile[] files, @AuthenticationPrincipal UserPrincipal principal) {
        productService.uploadImages(id, files, principal.getId());
        return ResponseEntity.ok(ApiResponse.success("Images uploaded", null));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('SELLER','ADMIN')")
    public ResponseEntity<ApiResponse<Void>> deleteProduct(
            @PathVariable Long id, @AuthenticationPrincipal UserPrincipal principal) {
        productService.softDeleteProduct(id, principal.getId());
        return ResponseEntity.ok(ApiResponse.success("Product deleted", null));
    }

    @GetMapping("/seller/me")
    @PreAuthorize("hasAnyRole('SELLER','ADMIN')")
    public ResponseEntity<ApiResponse<List<ProductDto.ProductListResponse>>> getMyProducts(
            @AuthenticationPrincipal UserPrincipal principal,
            @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "12") int size) {
        Page<ProductDto.ProductListResponse> products = productService.getSellerProducts(principal.getId(), page, size);
        return ResponseEntity.ok(ApiResponse.success(products.getContent()));
    }
}
