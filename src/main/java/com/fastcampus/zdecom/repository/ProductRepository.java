package com.fastcampus.zdecom.repository;

import com.fastcampus.zdecom.entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProductRepository extends JpaRepository<Product, Long> {
}
