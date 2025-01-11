package com.fastcampus.zdecom.service;

import com.fastcampus.zdecom.entity.Order;
import com.fastcampus.zdecom.model.CheckoutRequest;
import com.fastcampus.zdecom.model.OrderItemResponse;
import com.fastcampus.zdecom.model.OrderResponse;
import com.fastcampus.zdecom.model.OrderStatus;

import java.util.List;
import java.util.Optional;

public interface OrderService {

    // Order checkout(CheckoutRequest checkoutRequest);
    OrderResponse checkout(CheckoutRequest checkoutRequest);
    Optional<Order> findOrderById(Long orderId);
    List<Order> findOrdersByUserId(Long userId);
    List<Order> findOrdersByStatus(String status);

    void cancelOrder(Long orderId);

    List<OrderItemResponse> findOrderItemsByOrderId(Long orderId);

    void updateOrderStatus(Long orderId, OrderStatus newStatus);

    Double calculateOrderTotal(Long orderId);
}
