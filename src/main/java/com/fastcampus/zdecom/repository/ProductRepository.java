package com.fastcampus.zdecom.repository;

import com.fastcampus.zdecom.entity.Product;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface ProductRepository extends JpaRepository<Product, Long> {

    @Query(value = """
            SELECT * FROM product
            WHERE lower("name") like :name
            """, nativeQuery = true)
    List<Product> findByName(String name);

    @Query(value = """
            SELECT * FROM product
            """, nativeQuery = true)
    Page<Product> findAllPageable(Pageable pageable);

    @Query(value = """
            SELECT * FROM product
            WHERE lower("name") like :name
            """, nativeQuery = true)
    Page<Product> findByNamePageable(String name, Pageable pageable);
}
