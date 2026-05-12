package com.ecommerce.app.service;

import com.ecommerce.app.dto.ProductDto;
import com.ecommerce.app.exception.*;
import com.ecommerce.app.model.Category;
import com.ecommerce.app.repository.CategoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.text.Normalizer;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CategoryService {

    private final CategoryRepository categoryRepository;

    @Transactional
    public ProductDto.CategoryResponse createCategory(String name, String description, Long parentId, String imageUrl) {
        String slug = generateSlug(name);
        Category category = Category.builder()
                .name(name).slug(slug).description(description).imageUrl(imageUrl)
                .parent(parentId != null ? categoryRepository.findById(parentId).orElseThrow(() -> new ResourceNotFoundException("Parent category", parentId)) : null)
                .sortOrder(0).active(true).build();
        category = categoryRepository.save(category);
        return new ProductDto.CategoryResponse(category.getId(), category.getName(), category.getSlug());
    }

    @Transactional
    public ProductDto.CategoryResponse updateCategory(Long id, String name, String description, Long parentId, String imageUrl) {
        Category category = categoryRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Category", id));
        if (name != null) { category.setName(name); category.setSlug(generateSlug(name)); }
        if (description != null) category.setDescription(description);
        if (imageUrl != null) category.setImageUrl(imageUrl);
        if (parentId != null) {
            category.setParent(categoryRepository.findById(parentId).orElseThrow(() -> new ResourceNotFoundException("Parent category", parentId)));
        }
        category = categoryRepository.save(category);
        return new ProductDto.CategoryResponse(category.getId(), category.getName(), category.getSlug());
    }

    public List<ProductDto.CategoryResponse> getRootCategories() {
        return categoryRepository.findByParentIsNullAndActiveTrue().stream()
                .map(c -> new ProductDto.CategoryResponse(c.getId(), c.getName(), c.getSlug())).collect(Collectors.toList());
    }

    public List<ProductDto.CategoryResponse> getSubCategories(Long parentId) {
        return categoryRepository.findByParentIdAndActiveTrue(parentId).stream()
                .map(c -> new ProductDto.CategoryResponse(c.getId(), c.getName(), c.getSlug())).collect(Collectors.toList());
    }

    public List<ProductDto.CategoryResponse> getAllCategories() {
        return categoryRepository.findAll().stream()
                .map(c -> new ProductDto.CategoryResponse(c.getId(), c.getName(), c.getSlug())).collect(Collectors.toList());
    }

    @Transactional
    public void deleteCategory(Long id) {
        Category category = categoryRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Category", id));
        category.setActive(false);
        categoryRepository.save(category);
    }

    private String generateSlug(String name) {
        String slug = Normalizer.normalize(name, Normalizer.Form.NFD).replaceAll("[^\\p{ASCII}]", "")
                .toLowerCase().replaceAll("[^a-z0-9]+", "-").replaceAll("^-|-$", "");
        String finalSlug = slug;
        int counter = 1;
        while (categoryRepository.existsBySlug(finalSlug)) { finalSlug = slug + "-" + counter++; }
        return finalSlug;
    }
}
