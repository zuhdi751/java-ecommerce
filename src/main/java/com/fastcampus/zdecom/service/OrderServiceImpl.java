package com.fastcampus.zdecom.service;

import com.fastcampus.zdecom.common.errors.InventoryException;
import com.xendit.exception.XenditException;
import com.xendit.model.Invoice;
import com.fastcampus.zdecom.common.errors.ResourceNotFoundException;
import com.fastcampus.zdecom.entity.*;
import com.fastcampus.zdecom.model.*;
import com.fastcampus.zdecom.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class OrderServiceImpl implements OrderService {

    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;
    private final CartItemRepository cartItemRepository;
    private final UserAddressRepository userAddressRepository;
    private final ProductRepository productRepository;

    private final ShippingService shippingService;
    private final PaymentService paymentService;
    private final InventoryService inventoryService;

    private final BigDecimal TAX_RATE = BigDecimal.valueOf(0.03);

    @Override
    @Transactional
    public OrderResponse checkout(CheckoutRequest checkoutRequest) {
        List<CartItem> selectedCartItems = cartItemRepository.findAllById(checkoutRequest.getSelectedCartItemIds());
        if (selectedCartItems.isEmpty()) {
            throw new ResourceNotFoundException("No cartItem found for checkout");
        }

        UserAddress shippingAddress = userAddressRepository.findById(checkoutRequest.getUserAddressId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Shipping address not found with id: " + checkoutRequest.getUserAddressId()));

        // for Inventory service
        Map<Long, Integer> productQuantities = selectedCartItems.stream()
                .collect(Collectors.toMap(CartItem::getProductId, CartItem::getQuantity));
        if (!inventoryService.checkAndLockInventory(productQuantities)) {
            throw new InventoryException("Insufficient inventory for one or more products");
        }
        // for Inventory service end

        Order newOrder = Order.builder()
                .userId(checkoutRequest.getUserId())
                .status(OrderStatus.PENDING)
                .orderDate(LocalDateTime.now())
                .totalAmount(BigDecimal.ZERO)
                .taxFee(BigDecimal.ZERO)
                .subtotal(BigDecimal.ZERO)
                .shippingFee(BigDecimal.ZERO)
                .build();
        Order savedOrder = orderRepository.save(newOrder);

        List<OrderItem> orderItems = selectedCartItems.stream()
                .map(cartItem -> {
                    return OrderItem.builder()
                            .orderId(savedOrder.getOrderId())
                            .productId(cartItem.getProductId())
                            .quantity(cartItem.getQuantity())
                            .price(cartItem.getPrice())
                            .userAddressId(shippingAddress.getUserAddressId())
                            .build();
                })
                .toList();
        orderItemRepository.saveAll(orderItems);
        cartItemRepository.deleteAll(selectedCartItems);

         // Revision for accommodating shipping fee and tax
       // BigDecimal totalAmount = orderItems.stream()
       //         .map(orderItem -> orderItem.getPrice().multiply(BigDecimal.valueOf(orderItem.getQuantity())))
       //         .reduce(BigDecimal.ZERO, BigDecimal::add);
        // Revision for accommodating shipping fee and tax

        // SHIPPING fee and Tax
        BigDecimal subTotal = orderItems.stream()
                .map(orderItem -> orderItem.getPrice().multiply(BigDecimal.valueOf(orderItem.getQuantity())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal shippingFee = orderItems.stream()
                .map(orderItem -> {
                    Optional<Product> product = productRepository.findById(orderItem.getProductId());
                    if (product.isEmpty()) {
                        return BigDecimal.ZERO;
                    }

                    Optional<UserAddress> sellerAddress = userAddressRepository
                            .findByUserIdAndIsDefaultTrue(product.get().getUserId());
                    if (sellerAddress.isEmpty()) {
                        return BigDecimal.ZERO;
                    }

                    BigDecimal totalWeight = product.get().getWeight()
                            .multiply(BigDecimal.valueOf(orderItem.getQuantity()));

                    // calculate shipping rate
                    ShippingRateRequest shippingRateRequest = ShippingRateRequest.builder()
                            .totalWeightInGrams(totalWeight)
                            .fromAddress(ShippingRateRequest.fromUserAddress(sellerAddress.get()))
                            .toAddress(ShippingRateRequest.fromUserAddress(shippingAddress))
                            .build();

                    ShippingRateResponse shippingRateResponse = shippingService.calculateShippingRate(shippingRateRequest);

                    return shippingRateResponse.getShippingFee();
                })
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal taxFee = subTotal.multiply(TAX_RATE);
        BigDecimal totalAmount = subTotal.add(taxFee).add(shippingFee);

        savedOrder.setSubtotal(subTotal);
        savedOrder.setShippingFee(shippingFee);
        savedOrder.setTaxFee(taxFee);
        savedOrder.setTotalAmount(totalAmount);

        orderRepository.save(savedOrder);
        // SHIPPING fee and Tax end

        // This is for payment service
        String paymentUrl;

        try {
            PaymentResponse paymentResponse = paymentService.create(savedOrder);
            savedOrder.setXenditInvoiceId(paymentResponse.getXenditInvoiceId());
            savedOrder.setXenditPaymentStatus(paymentResponse.getXenditInvoiceStatus());
            paymentUrl = paymentResponse.getXenditPaymentUrl();

            orderRepository.save(savedOrder);

        //     INVENTORY
            inventoryService.decreaseQuantity(productQuantities);

        } catch (Exception e) {
            log.error("Payment creation for order: " + savedOrder.getOrderId() + " is failed. Reason is: " + e);
            savedOrder.setStatus(OrderStatus.PAYMENT_FAILED);

            orderRepository.save(savedOrder);
            return OrderResponse.fromOrder(savedOrder);
        }
        // This is for payment service end


        OrderResponse response = OrderResponse.fromOrder(savedOrder);
        response.setPaymentUrl(paymentUrl);

        return response;
    }

    @Override
    public Optional<Order> findOrderById(Long orderId) {
        return orderRepository.findById(orderId);
    }

    @Override
    public List<Order> findOrdersByUserId(Long userId) {
        return orderRepository.findByUserId(userId);
    }

    @Override
    public List<Order> findOrdersByStatus(String status) {
        return orderRepository.findByStatus(status);
    }

    @Override
    public void cancelOrder(Long orderId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found with id: " + orderId));

        if (!OrderStatus.PENDING.equals(order.getStatus())) {
            throw new IllegalStateException("Only PENDING orders can be cancelled");
        }

        // INVENTORY---validation
        List<OrderItem> orderItems = orderItemRepository.findByOrderId(orderId);
        Map<Long, Integer> productQuantities = orderItems.stream()
                .collect(Collectors.toMap(OrderItem::getProductId, OrderItem::getQuantity));

        order.setStatus(OrderStatus.CANCELLED);
        orderRepository.save(order);

        // additional validation for Xendit payment
        if (order.getStatus().equals(OrderStatus.CANCELLED)) {
            cancelXenditInvoice(order);

            // INVENTORY--- increase quantity after cancelOrder
            inventoryService.increaseQuantity(productQuantities);
        }
    }

    @Override
    public List<OrderItemResponse> findOrderItemsByOrderId(Long orderId) {
        List<OrderItem> orderItems = orderItemRepository.findByOrderId(orderId);
        if (orderItems.isEmpty()) {
            return Collections.emptyList();
        }

        List<Long> productIds = orderItems.stream()
                .map(orderItem -> orderItem.getProductId())
                .toList();
        List<Long> shippingAddressId = orderItems.stream()
                .map(orderItem -> orderItem.getUserAddressId())
                .toList();

        // query the list of products and shipping address from the orders
        List<Product> products = productRepository.findAllById(productIds);
        List<UserAddress> shippingAddress = userAddressRepository.findAllById(shippingAddressId);

        Map<Long, Product> productMap = products.stream()
                .collect(Collectors.toMap(Product::getProductId, Function.identity()));
        Map<Long, UserAddress> userAddressMap = shippingAddress.stream()
                .collect(Collectors.toMap(UserAddress::getUserAddressId, Function.identity()));

        return orderItems.stream()
                .map(orderItem -> {
                    Product product = productMap.get(orderItem.getProductId());
                    UserAddress userAddress = userAddressMap.get(orderItem.getUserAddressId());

                    if (product == null) {
                        throw new ResourceNotFoundException("Product not found with id : " + orderItem.getProductId());
                    }

                    if (userAddress == null) {
                        throw new ResourceNotFoundException(
                                "UserAddress not found with id : " + orderItem.getUserAddressId());
                    }

                    return OrderItemResponse.fromOrderItemProductAndAddress(orderItem, product, userAddress);
                })
                .toList();
    }

    @Override
    public void updateOrderStatus(Long orderId, OrderStatus newStatus) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found with id: " + orderId));


        order.setStatus(newStatus);
        orderRepository.save(order);

        // additional validation for Xendit payment
        if (newStatus.equals(OrderStatus.CANCELLED)) {
            cancelXenditInvoice(order);

            // INVENTORY---validation
            List<OrderItem> orderItems = orderItemRepository.findByOrderId(orderId);
            Map<Long, Integer> productQuantities = orderItems.stream()
                    .collect(Collectors.toMap(OrderItem::getProductId, OrderItem::getQuantity));

            inventoryService.increaseQuantity(productQuantities);
        }

    }

    @Override
    public Double calculateOrderTotal(Long orderId) {
        return orderItemRepository.calculateTotalOrder(orderId);
    }

    private void cancelXenditInvoice(Order order) {
        try {
            Invoice invoice = Invoice.expire(order.getXenditInvoiceId());

            order.setXenditPaymentStatus(invoice.getStatus());
            orderRepository.save(order);
        } catch (XenditException e) {
            log.error("Error while request invoice cancellation for order with xendit id: " + order.getXenditInvoiceId());
            // throw new RuntimeException(e);
        }
    }
}
