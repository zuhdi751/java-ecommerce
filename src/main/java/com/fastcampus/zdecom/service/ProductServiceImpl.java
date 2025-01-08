package com.fastcampus.zdecom.service;

import com.fastcampus.zdecom.common.errors.ResourceNotFoundException;
import com.fastcampus.zdecom.entity.Product;
import com.fastcampus.zdecom.entity.ProductCategory;
import com.fastcampus.zdecom.model.CategoryResponse;
import com.fastcampus.zdecom.model.ProductResponse;
import com.fastcampus.zdecom.repository.CategoryRepository;
import com.fastcampus.zdecom.repository.ProductCategoryRepository;
import com.fastcampus.zdecom.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class ProductServiceImpl implements ProductService{

    private final ProductRepository productRepository;
    private final ProductCategoryRepository productCategoryRepository;
    private final CategoryRepository categoryRepository;

    @Override
    public ProductResponse findById(Long productId) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with id: " + productId));
        List<CategoryResponse> productCategories = getProductCategories(productId);

        return ProductResponse.fromProductAndCategories(product, productCategories);
    }

    @Override
    public List<ProductResponse> findAll() {
        return productRepository.findAll().stream()
                .map(product -> {
                    List<CategoryResponse> productCategories = getProductCategories(product.getProductId());
                    return ProductResponse.fromProductAndCategories(product, productCategories);
                })
                .toList();
    }

    @Override
    public Page<ProductResponse> findAllPageable(Pageable pageable) {
        return productRepository.findAllPageable(pageable)
                .map(product -> {
                    List<CategoryResponse> productCategories = getProductCategories(product.getProductId());
                    return ProductResponse.fromProductAndCategories(product, productCategories);
                });
    }

    @Override
    public Page<ProductResponse> findByNamePageable(String name, Pageable pageable) {
        name = "%" + name + "%";
        name = name.toLowerCase();

        return productRepository.findByNamePageable(name, pageable)
                .map(product -> {
                    List<CategoryResponse> productCategoryResponses = getProductCategories(product.getProductId());
                    return ProductResponse.fromProductAndCategories(product, productCategoryResponses);
                });
    }


    private List<CategoryResponse> getProductCategories(Long productId) {
        List<ProductCategory> productCategories = productCategoryRepository.findCategoriesByProductId(productId);
        List<Long> categoryIds = productCategories.stream()
                .map(productCategory -> {
                    return productCategory.getId().getCategoryId();
                })
                .toList();
        return categoryRepository.findAllById(categoryIds).stream()
                .map(category -> {
                    return CategoryResponse.fromCategory(category);
                })
                .toList();
    }
}
