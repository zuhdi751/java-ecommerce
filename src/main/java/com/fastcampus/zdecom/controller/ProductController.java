package com.fastcampus.zdecom.controller;

import com.fastcampus.zdecom.model.PaginatedProductResponse;
import com.fastcampus.zdecom.model.ProductRequest;
import com.fastcampus.zdecom.model.ProductResponse;
import com.fastcampus.zdecom.model.UserInfo;
import com.fastcampus.zdecom.service.ProductService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/products")
@RequiredArgsConstructor
@SecurityRequirement(name = "Bearer")
public class ProductController {

    private final ProductService productService;

    @PostMapping
    public ResponseEntity<ProductResponse> createProduct(@Valid @RequestBody ProductRequest request) {
        // to give user information into product
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        UserInfo userInfo = (UserInfo) authentication.getPrincipal();

        request.setUser(userInfo.getUser());

        ProductResponse productResponse = productService.create(request);
        return ResponseEntity.ok(productResponse);
    }

    @PutMapping("/{id}")
    public ResponseEntity<ProductResponse> updateProduct(@PathVariable Long productId, @Valid @RequestBody ProductRequest request) {
        ProductResponse response = productService.update(productId, request);

        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteProduct(@PathVariable(name = "id") Long productId) {
        productService.delete(productId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}")
    public ResponseEntity<ProductResponse> getProductById(@PathVariable(name = "id") Long productId) {
        ProductResponse productResponse = productService.findById(productId);
        return ResponseEntity.ok(productResponse);
    }

    @GetMapping
    public ResponseEntity<List<ProductResponse>> getAllProducts() {
        List<ProductResponse> responses = productService.findAll();
        return ResponseEntity.ok(responses);
    }

    @GetMapping("/pageable")
    public ResponseEntity<Page<ProductResponse>> getAllProductsPageable(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "product_id, asc") String[] sort
    ) {
        List<Sort.Order> orders = new ArrayList<>();
        if (sort[0].contains(",")) {
            for (String sortOrder: sort) {
                // ?sort=product_id,asc&sort=price,desc
                String[] _sort = sortOrder.split(",");
                orders.add(new Sort.Order(getSortDirection(_sort[1]), _sort[0]));
            }
        } else {
            orders.add(new Sort.Order(getSortDirection(sort[1]), sort[0]));
        }

        Pageable pageable = PageRequest.of(page, size, Sort.by(orders));
        Page<ProductResponse> productResponses = productService.findAllPageable(pageable);

        return ResponseEntity.ok(productResponses);
    }

    @GetMapping("/pageable/better-response")
    public ResponseEntity<PaginatedProductResponse> getAllProductsPageableBetterResponse(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "product_id, asc") String[] sort
    ) {
        List<Sort.Order> orders = new ArrayList<>();
        if (sort[0].contains(",")) {
            for (String sortOrder: sort) {
                // ?sort=product_id,asc&sort=price,desc
                String[] _sort = sortOrder.split(",");
                orders.add(new Sort.Order(getSortDirection(_sort[1]), _sort[0]));
            }
        } else {
            orders.add(new Sort.Order(getSortDirection(sort[1]), sort[0]));
        }

        Pageable pageable = PageRequest.of(page, size, Sort.by(orders));

        Page<ProductResponse> productResponsePage = productService.findAllPageable(pageable);

        PaginatedProductResponse paginatedProductResponse = PaginatedProductResponse.builder()
                .data(productResponsePage.getContent())
                .pageNo(productResponsePage.getNumber())
                .pageSize(productResponsePage.getSize())
                .totalElement(productResponsePage.getTotalElements())
                .totalPage(productResponsePage.getTotalPages())
                .last(productResponsePage.isLast())
                .build();
        return ResponseEntity.ok(paginatedProductResponse);
    }

    @GetMapping("/byname/pageable")
    public ResponseEntity<PaginatedProductResponse> getAllProductsByName(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "product_id,asc") String[] sort,
            @RequestParam(required = false) String name
    ) {
        List<Sort.Order> orders = new ArrayList<>();
        if (sort[0].contains(",")) {
            for (String sortOrder: sort) {
                // ?sort=product_id,asc&sort=price,desc
                String[] _sort = sortOrder.split(",");
                orders.add(new Sort.Order(getSortDirection(_sort[1]), _sort[0]));
            }
        } else {
            orders.add(new Sort.Order(getSortDirection(sort[1]), sort[0]));
        }

        Pageable pageable = PageRequest.of(page, size, Sort.by(orders));

        Page<ProductResponse> productResponsePage;
        if (name != null && !name.isEmpty()) {
            productResponsePage = productService.findByNamePageable(name, pageable);
        } else {
            productResponsePage = productService.findAllPageable(pageable);
        }

        PaginatedProductResponse paginatedProductResponse = PaginatedProductResponse.builder()
                .data(productResponsePage.getContent())
                .pageNo(productResponsePage.getNumber())
                .pageSize(productResponsePage.getSize())
                .totalElement(productResponsePage.getTotalElements())
                .totalPage(productResponsePage.getTotalPages())
                .last(productResponsePage.isLast())
                .build();
        return ResponseEntity.ok(paginatedProductResponse);
    }


    private Sort.Direction getSortDirection(String direction) {
        if (direction.equals("asc")) {
            return Sort.Direction.ASC;
        } else if (direction.equals("desc")) {
            return Sort.Direction.DESC;
        }
        return Sort.Direction.ASC;
    }
}
