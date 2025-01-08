package com.fastcampus.zdecom.repository;

import com.fastcampus.zdecom.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByUsername(String username);
    boolean existsByUsername(String username);
    boolean existsByEmail(String email);

    @Query(value = """
            SELECT * FROM users
            WHERE lower(username) LIKE :keyword OR
            lower(email) LIKE :keyword
            """, nativeQuery = true)
    Page<User> searchUsers(String keyword, Pageable pageable);

    @Query(value = """
            SELECT * FROM users
            WHERE username = :keyword OR
            email = :keyword
            """, nativeQuery = true)
    Optional<User> findByKeyword(String keyword);
}
