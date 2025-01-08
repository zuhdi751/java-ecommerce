package com.fastcampus.zdecom.service;

import com.fastcampus.zdecom.model.ProductResponse;

import java.util.List;

public interface ProductService {

    ProductResponse findById(Long productId);

    List<ProductResponse> findAll();

}
