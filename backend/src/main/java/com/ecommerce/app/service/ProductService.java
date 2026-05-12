package com.ecommerce.app.service;

import com.ecommerce.app.dto.ProductDto;
import com.ecommerce.app.exception.*;
import com.ecommerce.app.model.*;
import com.ecommerce.app.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.text.Normalizer;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ProductService {

    private final ProductRepository productRepository;
    private final ProductImageRepository productImageRepository;
    private final ProductVariantRepository productVariantRepository;
    private final CategoryRepository categoryRepository;
    private final UserRepository userRepository;
    private final CloudinaryService cloudinaryService;

    @Transactional
    public ProductDto.ProductResponse createProduct(ProductDto.CreateRequest request, Long sellerId) {
        User seller = userRepository.findById(sellerId)
                .orElseThrow(() -> new ResourceNotFoundException("User", sellerId));

        String slug = generateSlug(request.getName());

        Product product = Product.builder()
                .name(request.getName())
                .slug(slug)
                .description(request.getDescription())
                .shortDescription(request.getShortDescription())
                .price(request.getPrice())
                .discountPercent(request.getDiscountPercent() != null ? request.getDiscountPercent() : BigDecimal.ZERO)
                .stockQuantity(request.getStockQuantity())
                .seller(seller)
                .build();

        if (request.getCategoryId() != null) {
            Category cat = categoryRepository.findById(request.getCategoryId())
                    .orElseThrow(() -> new ResourceNotFoundException("Category", request.getCategoryId()));
            product.setCategory(cat);
        }

        product = productRepository.save(product);

        if (request.getVariants() != null) {
            for (ProductDto.VariantRequest vr : request.getVariants()) {
                if (productVariantRepository.existsBySku(vr.getSku())) {
                    throw new DuplicateResourceException("SKU already exists: " + vr.getSku());
                }
                ProductVariant variant = ProductVariant.builder()
                        .product(product)
                        .sku(vr.getSku())
                        .size(vr.getSize())
                        .color(vr.getColor())
                        .priceOverride(vr.getPriceOverride())
                        .stockQuantity(vr.getStockQuantity())
                        .build();
                productVariantRepository.save(variant);
            }
        }

        return mapToProductResponse(productRepository.findById(product.getId()).get());
    }

    @Transactional
    public ProductDto.ProductResponse updateProduct(Long id, ProductDto.UpdateRequest request, Long sellerId) {
        Product product = productRepository.findByIdAndDeletedFalse(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product", id));

        if (!product.getSeller().getId().equals(sellerId)) {
            throw new BadRequestException("You can only update your own products");
        }

        if (request.getName() != null) { product.setName(request.getName()); product.setSlug(generateSlug(request.getName())); }
        if (request.getDescription() != null) product.setDescription(request.getDescription());
        if (request.getShortDescription() != null) product.setShortDescription(request.getShortDescription());
        if (request.getPrice() != null) product.setPrice(request.getPrice());
        if (request.getDiscountPercent() != null) product.setDiscountPercent(request.getDiscountPercent());
        if (request.getStockQuantity() != null) product.setStockQuantity(request.getStockQuantity());
        if (request.getActive() != null) product.setActive(request.getActive());
        if (request.getCategoryId() != null) {
            Category cat = categoryRepository.findById(request.getCategoryId())
                    .orElseThrow(() -> new ResourceNotFoundException("Category", request.getCategoryId()));
            product.setCategory(cat);
        }

        product = productRepository.save(product);
        return mapToProductResponse(product);
    }

    @Transactional
    public void uploadImages(Long productId, MultipartFile[] files, Long sellerId) {
        Product product = productRepository.findByIdAndDeletedFalse(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Product", productId));
        if (!product.getSeller().getId().equals(sellerId)) {
            throw new BadRequestException("You can only update your own products");
        }

        List<Map<String, String>> uploadResults = cloudinaryService.uploadImages(files);
        boolean hasPrimary = product.getImages().stream().anyMatch(ProductImage::isPrimary);

        int sortOrder = product.getImages().size();
        for (int i = 0; i < uploadResults.size(); i++) {
            Map<String, String> result = uploadResults.get(i);
            ProductImage image = ProductImage.builder()
                    .product(product)
                    .url(result.get("url"))
                    .publicId(result.get("publicId"))
                    .primary(!hasPrimary && i == 0)
                    .sortOrder(sortOrder + i)
                    .build();
            productImageRepository.save(image);
        }
    }

    @Transactional
    public void softDeleteProduct(Long id, Long sellerId) {
        Product product = productRepository.findByIdAndDeletedFalse(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product", id));
        if (!product.getSeller().getId().equals(sellerId)) {
            throw new BadRequestException("You can only delete your own products");
        }
        product.setDeleted(true);
        product.setActive(false);
        productRepository.save(product);
    }

    public ProductDto.ProductResponse getProduct(Long id) {
        Product product = productRepository.findByIdAndDeletedFalse(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product", id));
        return mapToProductResponse(product);
    }

    public ProductDto.ProductResponse getProductBySlug(String slug) {
        Product product = productRepository.findBySlugAndDeletedFalse(slug)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found"));
        return mapToProductResponse(product);
    }

    public Page<ProductDto.ProductListResponse> getProducts(String search, Long categoryId, BigDecimal minPrice,
            BigDecimal maxPrice, Integer minRating, Boolean inStock, String sort, int page, int size) {

        Specification<Product> spec = Specification.where(
                (root, query, cb) -> cb.and(cb.isFalse(root.get("deleted")), cb.isTrue(root.get("active"))));

        if (categoryId != null) {
            spec = spec.and((root, query, cb) -> cb.equal(root.get("category").get("id"), categoryId));
        }
        if (minPrice != null) {
            spec = spec.and((root, query, cb) -> cb.greaterThanOrEqualTo(root.get("price"), minPrice));
        }
        if (maxPrice != null) {
            spec = spec.and((root, query, cb) -> cb.lessThanOrEqualTo(root.get("price"), maxPrice));
        }
        if (minRating != null) {
            spec = spec.and((root, query, cb) -> cb.greaterThanOrEqualTo(root.get("averageRating"), new BigDecimal(minRating)));
        }
        if (Boolean.TRUE.equals(inStock)) {
            spec = spec.and((root, query, cb) -> cb.greaterThan(root.get("stockQuantity"), 0));
        }
        if (search != null && !search.isBlank()) {
            spec = spec.and((root, query, cb) -> cb.or(
                    cb.like(cb.lower(root.get("name")), "%" + search.toLowerCase() + "%"),
                    cb.like(cb.lower(root.get("description")), "%" + search.toLowerCase() + "%")));
        }

        Sort sortBy = switch (sort != null ? sort : "newest") {
            case "price_asc" -> Sort.by("price").ascending();
            case "price_desc" -> Sort.by("price").descending();
            case "popularity" -> Sort.by("totalSold").descending();
            case "rating" -> Sort.by("averageRating").descending();
            default -> Sort.by("createdAt").descending();
        };

        Page<Product> products = productRepository.findAll(spec, PageRequest.of(page, size, sortBy));
        return products.map(this::mapToListResponse);
    }

    public Page<ProductDto.ProductListResponse> getSellerProducts(Long sellerId, int page, int size) {
        return productRepository.findBySellerIdAndDeletedFalse(sellerId, PageRequest.of(page, size, Sort.by("createdAt").descending()))
                .map(this::mapToListResponse);
    }

    private String generateSlug(String name) {
        String slug = Normalizer.normalize(name, Normalizer.Form.NFD)
                .replaceAll("[^\\p{ASCII}]", "")
                .toLowerCase().replaceAll("[^a-z0-9]+", "-")
                .replaceAll("^-|-$", "");
        String finalSlug = slug;
        int counter = 1;
        while (productRepository.existsBySlug(finalSlug)) {
            finalSlug = slug + "-" + counter++;
        }
        return finalSlug;
    }

    public ProductDto.ProductResponse mapToProductResponse(Product p) {
        List<ProductDto.ImageResponse> images = p.getImages().stream()
                .map(i -> ProductDto.ImageResponse.builder().id(i.getId()).url(i.getUrl()).primary(i.isPrimary()).sortOrder(i.getSortOrder()).build())
                .collect(Collectors.toList());
        List<ProductDto.VariantResponse> variants = p.getVariants().stream()
                .map(v -> ProductDto.VariantResponse.builder().id(v.getId()).sku(v.getSku()).size(v.getSize()).color(v.getColor())
                        .priceOverride(v.getPriceOverride()).stockQuantity(v.getStockQuantity()).active(v.isActive()).build())
                .collect(Collectors.toList());

        return ProductDto.ProductResponse.builder()
                .id(p.getId()).name(p.getName()).slug(p.getSlug()).description(p.getDescription()).shortDescription(p.getShortDescription())
                .price(p.getPrice()).discountPercent(p.getDiscountPercent()).effectivePrice(p.getEffectivePrice())
                .stockQuantity(p.getStockQuantity())
                .category(p.getCategory() != null ? ProductDto.CategoryResponse.builder().id(p.getCategory().getId()).name(p.getCategory().getName()).slug(p.getCategory().getSlug()).build() : null)
                .seller(ProductDto.SellerInfo.builder().id(p.getSeller().getId()).firstName(p.getSeller().getFirstName()).lastName(p.getSeller().getLastName()).build())
                .images(images).variants(variants)
                .averageRating(p.getAverageRating()).reviewCount(p.getReviewCount()).totalSold(p.getTotalSold())
                .active(p.isActive()).createdAt(p.getCreatedAt().toString())
                .build();
    }

    private ProductDto.ProductListResponse mapToListResponse(Product p) {
        String primaryImage = p.getImages().stream().filter(ProductImage::isPrimary).findFirst().map(ProductImage::getUrl)
                .orElse(p.getImages().isEmpty() ? null : p.getImages().get(0).getUrl());
        return ProductDto.ProductListResponse.builder()
                .id(p.getId()).name(p.getName()).slug(p.getSlug())
                .price(p.getPrice()).discountPercent(p.getDiscountPercent()).effectivePrice(p.getEffectivePrice())
                .stockQuantity(p.getStockQuantity()).primaryImage(primaryImage)
                .averageRating(p.getAverageRating()).reviewCount(p.getReviewCount())
                .categoryName(p.getCategory() != null ? p.getCategory().getName() : null)
                .build();
    }
}
