package com.fastcampus.zdecom.repository;

import com.fastcampus.zdecom.entity.Order;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface OrderRepository extends JpaRepository<Order, Long> {

    List<Order> findByUserId(Long userId);
    List<Order> findByStatus(String status);

    @Query(value = """
            SELECT * FROM orders
            WHERE user_id = :userId
            AND order_date BETWEEN :startDate AND :endDate
            """, nativeQuery = true)
    List<Order> findByUserIdAndDateRange(Long userId, LocalDateTime startDate, LocalDateTime endDate);

    // for xendit in payment service
    Optional<Order> findByXenditInvoiceId(String xenditInvoiceId);
}
