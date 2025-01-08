package com.fastcampus.zdecom.repository;

import com.fastcampus.zdecom.entity.Category;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CategoryRepository extends JpaRepository<Category, Long> {
}
