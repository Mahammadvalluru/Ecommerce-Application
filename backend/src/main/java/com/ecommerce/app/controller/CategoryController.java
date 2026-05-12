package com.ecommerce.app.controller;

import com.ecommerce.app.dto.ApiResponse;
import com.ecommerce.app.dto.ProductDto;
import com.ecommerce.app.service.CategoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/categories")
@RequiredArgsConstructor
public class CategoryController {

    private final CategoryService categoryService;

    @GetMapping
    public ResponseEntity<ApiResponse<List<ProductDto.CategoryResponse>>> getRootCategories() {
        return ResponseEntity.ok(ApiResponse.success(categoryService.getRootCategories()));
    }

    @GetMapping("/{id}/subcategories")
    public ResponseEntity<ApiResponse<List<ProductDto.CategoryResponse>>> getSubCategories(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success(categoryService.getSubCategories(id)));
    }

    @GetMapping("/all")
    public ResponseEntity<ApiResponse<List<ProductDto.CategoryResponse>>> getAllCategories() {
        return ResponseEntity.ok(ApiResponse.success(categoryService.getAllCategories()));
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<ProductDto.CategoryResponse>> createCategory(@RequestBody Map<String, Object> body) {
        return ResponseEntity.ok(ApiResponse.success("Category created",
                categoryService.createCategory((String) body.get("name"), (String) body.get("description"),
                        body.get("parentId") != null ? Long.valueOf(body.get("parentId").toString()) : null,
                        (String) body.get("imageUrl"))));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<ProductDto.CategoryResponse>> updateCategory(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        return ResponseEntity.ok(ApiResponse.success(
                categoryService.updateCategory(id, (String) body.get("name"), (String) body.get("description"),
                        body.get("parentId") != null ? Long.valueOf(body.get("parentId").toString()) : null,
                        (String) body.get("imageUrl"))));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Void>> deleteCategory(@PathVariable Long id) {
        categoryService.deleteCategory(id);
        return ResponseEntity.ok(ApiResponse.success("Category deleted", null));
    }
}
