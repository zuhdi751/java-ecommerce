package com.fastcampus.zdecom.service;

import com.fastcampus.zdecom.common.OrderStateTransition;
import com.fastcampus.zdecom.common.errors.ResourceNotFoundException;
import com.fastcampus.zdecom.entity.Order;
import com.fastcampus.zdecom.entity.OrderItem;
import com.fastcampus.zdecom.entity.Product;
import com.fastcampus.zdecom.model.*;
import com.fastcampus.zdecom.repository.OrderItemRepository;
import com.fastcampus.zdecom.repository.OrderRepository;
import com.fastcampus.zdecom.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Random;

@Service
@RequiredArgsConstructor
@Slf4j
public class ShippingServiceMockingImpl  implements ShippingService {

    private static final BigDecimal BASE_RATE = BigDecimal.valueOf(10000);
    private static final BigDecimal RATE_PER_KG = BigDecimal.valueOf(2500);
    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;
    private final ProductRepository productRepository;


    @Override
    public ShippingRateResponse calculateShippingRate(ShippingRateRequest request) {

        // shipping_fee = base_rate + (weight * rate_per_kg)
        BigDecimal shippingFee = BASE_RATE.add(request.getTotalWeightInGrams().divide(BigDecimal.valueOf(1000)).multiply(RATE_PER_KG)).setScale(2, RoundingMode.HALF_UP);
        String estimatedDeliveryTime = "3 - 5 Hari kerja";

        return ShippingRateResponse.builder()
                .ShippingFee(shippingFee)
                .estimatedDeliveryTime(estimatedDeliveryTime)
                .build();
    }

    @Override
    public ShippingOrderResponse createShippingOrder(ShippingOrderRequest request) {
        String awbNumber = generateAwbNumber(request.getOrderId());

        Order order = orderRepository.findById(request.getOrderId())
                .orElseThrow(() -> new ResourceNotFoundException("Order not found with id: " + request.getOrderId()));

        // validation for shiiping order
        if (!OrderStateTransition.isValidTransition(order.getStatus(), OrderStatus.SHIPPED)) {
            throw new IllegalStateException("Invalid order status transition from: " + order.getStatus() + " into SHIPPED");
        }

        order.setStatus(OrderStatus.SHIPPED);
        order.setAwbNumber(awbNumber);
        orderRepository.save(order);

        String estimatedDeliveryTime = "3 - 5 Hari kerja";
        return ShippingOrderResponse.builder()
                .awbNumber(awbNumber)
                .estimatedDeliveryTime(estimatedDeliveryTime)
                .build();
    }

    @Override
    public String generateAwbNumber(Long orderId) {
        Random random = new Random();
        String prefix = "AWB";

        return String.format("%s%011d", prefix, random.nextInt(100000000));
    }

    @Override
    public BigDecimal calculateTotalWeight(Long orderId) {
        List<OrderItem> orderItems = orderItemRepository.findByOrderId(orderId);

        return orderItems.stream()
                .map(orderItem -> {
                    Product product = productRepository.findById(orderItem.getProductId())
                            .orElseThrow(() -> new ResourceNotFoundException("Product not found with id: " + orderItem.getProductId()));

                    BigDecimal totalWeight = product.getWeight().multiply(BigDecimal.valueOf(orderItem.getQuantity()));

                    return totalWeight;
                })
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}
