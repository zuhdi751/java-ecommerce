package com.fastcampus.zdecom.service;

import com.fastcampus.zdecom.model.ProductRequest;
import com.fastcampus.zdecom.model.ProductResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface ProductService {

    ProductResponse findById(Long productId);

    List<ProductResponse> findAll();

    Page<ProductResponse> findAllPageable(Pageable pageable);

    Page<ProductResponse> findByNamePageable(String name, Pageable pageable);

    ProductResponse create(ProductRequest request);

    ProductResponse update(Long productId, ProductRequest request);

    void delete(Long productId);
}
