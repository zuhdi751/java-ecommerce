package com.fastcampus.zdecom.service;

import com.fastcampus.zdecom.common.errors.ResourceNotFoundException;
import com.fastcampus.zdecom.entity.Category;
import com.fastcampus.zdecom.entity.Product;
import com.fastcampus.zdecom.entity.ProductCategory;
import com.fastcampus.zdecom.model.CategoryResponse;
import com.fastcampus.zdecom.model.ProductRequest;
import com.fastcampus.zdecom.model.ProductResponse;
import com.fastcampus.zdecom.repository.CategoryRepository;
import com.fastcampus.zdecom.repository.ProductCategoryRepository;
import com.fastcampus.zdecom.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class ProductServiceImpl implements ProductService{

    private final ProductRepository productRepository;
    private final ProductCategoryRepository productCategoryRepository;
    private final CategoryRepository categoryRepository;

    @Override
    public ProductResponse create(ProductRequest request) {
        List<Category> categories = getCategoriesByIds(request.getCategoryId());

        Product product = Product.builder()
                .name(request.getName())
                .description(request.getDescription())
                .price(request.getPrice())
                .stockQuantity(request.getStockQuantity())
                .userId(request.getUser().getUserId())
                .weight(request.getWeight())
                .build();

        Product createdProduct = productRepository.save(product);

        List<ProductCategory> productCategories = categories.stream()
                .map(category -> {
                    ProductCategory productCategory = ProductCategory.builder().build();
                    ProductCategory.ProductCategoryId productCategoryId = new ProductCategory.ProductCategoryId();
                    productCategoryId.setCategoryId(category.getCategoryId());
                    productCategoryId.setProductId(createdProduct.getProductId());
                    productCategory.setId(productCategoryId);
                    return productCategory;
                }).toList();

        productCategoryRepository.saveAll(productCategories);

        List<CategoryResponse> categoryResponseList = categories.stream()
                .map(category -> {
                    return CategoryResponse.fromCategory(category);
                }).toList();

        ProductResponse productResponse = ProductResponse.fromProductAndCategories(createdProduct, categoryResponseList);

        return productResponse;
    }

    @Override
    public ProductResponse update(Long productId, ProductRequest request) {
        Product existingProduct = productRepository.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with id: " + productId));

        List<Category> categories = getCategoriesByIds(request.getCategoryId());

        existingProduct.setProductId(productId);
        existingProduct.setName(request.getName());
        existingProduct.setDescription(request.getDescription());
        existingProduct.setPrice(request.getPrice());
        existingProduct.setStockQuantity(request.getStockQuantity());
        existingProduct.setWeight(request.getWeight());
        existingProduct.setUpdatedAt(LocalDateTime.now());
        productRepository.save(existingProduct);

        List<ProductCategory> existingProductCategories = productCategoryRepository.findCategoriesByProductId(productId);
        productCategoryRepository.deleteAll(existingProductCategories);

        List<ProductCategory> newProductCategories = categories.stream()
                .map(category -> {
                    ProductCategory productCategory = ProductCategory.builder().build();
                    ProductCategory.ProductCategoryId productCategoryId = new ProductCategory.ProductCategoryId();
                    productCategoryId.setCategoryId(category.getCategoryId());
                    productCategoryId.setProductId(productId);
                    productCategory.setId(productCategoryId);
                    return productCategory;
                }).toList();

        productCategoryRepository.saveAll(newProductCategories);

        List<CategoryResponse> categoryResponseList = categories.stream()
                .map(category -> {
                    return CategoryResponse.fromCategory(category);
                })
                .toList();

        ProductResponse productResponse = ProductResponse.fromProductAndCategories(existingProduct, categoryResponseList);

        return productResponse;
    }

    @Override
    public void delete(Long productId) {
        Product existingProduct = productRepository.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with id: " + productId));

        List<ProductCategory> productCategories = productCategoryRepository.findCategoriesByProductId(productId);

        productCategoryRepository.deleteAll(productCategories);
        productRepository.delete(existingProduct);
    }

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

    private List<Category> getCategoriesByIds(List<Long> categoryIds) {
        return categoryIds.stream()
                .map(categoryId -> categoryRepository.findById(categoryId)
                        .orElseThrow(() -> new ResourceNotFoundException("Category not found for id: " + categoryId))
                )
                .toList();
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
