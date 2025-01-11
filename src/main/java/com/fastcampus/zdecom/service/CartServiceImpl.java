package com.fastcampus.zdecom.service;

import com.fastcampus.zdecom.common.errors.BadRequestException;
import com.fastcampus.zdecom.common.errors.ForbiddenAccessException;
import com.fastcampus.zdecom.common.errors.InventoryException;
import com.fastcampus.zdecom.common.errors.ResourceNotFoundException;
import com.fastcampus.zdecom.entity.Cart;
import com.fastcampus.zdecom.entity.CartItem;
import com.fastcampus.zdecom.entity.Product;
import com.fastcampus.zdecom.model.CartItemResponse;
import com.fastcampus.zdecom.repository.CartItemRepository;
import com.fastcampus.zdecom.repository.CartRepository;
import com.fastcampus.zdecom.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class CartServiceImpl implements CartService{

    private final CartRepository cartRepository;
    private final CartItemRepository cartItemRepository;
    private final ProductRepository productRepository;
    private final InventoryService inventoryService;


    @Override
    @Transactional
    public void addItemToCart(Long userId, Long productId, int quantity) {
        Cart cart = cartRepository.findByUserId(userId)
                .orElseGet(() -> {
                    Cart newCart = Cart.builder()
                            .userId(userId)
                            .build();
                    return cartRepository.save(newCart);
                });

        // Product product = productRepository.findById(productId)
        //         .orElseThrow(() -> new ResourceNotFoundException("product not found with id: " + productId));
        Product productAfterLock = productRepository.findByIdWithPessimisticLock(productId)
                .orElseThrow(() -> new ResourceNotFoundException("product with id " + productId + " is not found"));

        Map<Long, Integer> productQuantities = productAfterLock.stream()
                .collect(Collectors.toMap(productAfterLock::getProductId, productAfterLock::getQuantity));
        if (!inventoryService.checkAndLockInventory(productQuantities)) {
            throw new InventoryException("Insufficient inventory for one or more products");
        }

        log.info("addItemToCart, product: {}", productAfterLock);

        if (productAfterLock.getUserId().equals(userId)) {
            throw new BadRequestException("Can not add your own product to cart");
        }

        Optional<CartItem> existingCartItemOpt = cartItemRepository.findByCartIdAndProductId(cart.getCartId(), productId);
        if (existingCartItemOpt.isPresent()) {
            CartItem existingItem = existingCartItemOpt.get();
            existingItem.setQuantity(existingItem.getQuantity() + quantity);

            cartItemRepository.save(existingItem);
        } else {
            CartItem newItem = CartItem.builder()
                    .cartId(cart.getCartId())
                    .productId(productId)
                    .quantity(quantity)
                    .price(productAfterLock.getPrice())
                    .build();
            cartItemRepository.save(newItem);
        }
    }

    @Override
    @Transactional
    public void updateCartItemQuantity(Long userId, Long productId, int quantity) {
        Cart cart = cartRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Cart not found for user with id: " + userId));
        Optional<CartItem> existingCartItemOpt = cartItemRepository.findByCartIdAndProductId(cart.getCartId(), productId);
        if (existingCartItemOpt.isEmpty()) {
            throw new ResourceNotFoundException("Product: " + productId + " is not yet added to cart");
        }

        CartItem item = existingCartItemOpt.get();
        if (!item.getCartId().equals(cart.getCartId())) {
            throw new ForbiddenAccessException("Cart item does not belong to user's cart");
        }

        if (quantity <= 0) {
            cartItemRepository.deleteById(item.getCartItemId());
        } else {
            item.setQuantity(quantity);
            cartItemRepository.save(item);
        }
    }

    @Override
    @Transactional
    public void removeItemFromCart(Long userId, Long cartItemId) {
        Cart cart = cartRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Cart not found for user with id " + userId));

        Optional<CartItem> existingItemOpt = cartItemRepository.findById(cartItemId);
        if (existingItemOpt.isEmpty()) {
            throw new ResourceNotFoundException("cart item not found");
        }

        CartItem item = existingItemOpt.get();
        if (!item.getCartId().equals(cart.getCartId())) {
            throw new ForbiddenAccessException("Cart item doesn't belong to user's cart");
        }

        cartItemRepository.deleteById(cartItemId);
    }

    @Override
    @Transactional
    public void clearCart(Long userId) {
        Cart cart = cartRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Can not found for user with id " + userId));
        cartItemRepository.deleteAllByCartId(cart.getCartId());
    }

    @Override
    public List<CartItemResponse> getCartItems(Long userId) {
        List<CartItem> cartItems = cartItemRepository.getUserCartItems(userId);
        if (cartItems.isEmpty()) {
            return Collections.emptyList(); // optinal, bebas experiment. for simplicity
        }

        List<Long> productIds = cartItems.stream()
                .map(cartItem -> cartItem.getProductId())
                .toList();

        List<Product> products = productRepository.findAllById(productIds);

        // pay attention to this map
        // Map<Long, Product> productMap = products.stream()
        //        .collect(Collectors.toMap(product -> product.getProductId(), product -> product));

        Map<Long, Product> productMap = products.stream()
                .collect(Collectors.toMap(Product::getProductId, Function.identity()));

        return cartItems.stream()
                .map(cartItem -> {
                    Product product = productMap.get(cartItem.getProductId());
                    if (product == null) {
                        throw new ResourceNotFoundException("Product not found with id " + cartItem.getProductId());
                    }

                    return CartItemResponse.fromCartItemAndProduct(cartItem, product);
                })
                .toList();
    }
}
