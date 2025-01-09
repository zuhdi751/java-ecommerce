package com.fastcampus.zdecom.service;

import com.fastcampus.zdecom.common.errors.BadRequestException;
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

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
public class CartServiceImpl implements CartService{

    private final CartRepository cartRepository;
    private final CartItemRepository cartItemRepository;
    private final ProductRepository productRepository;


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

        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException("product not found with id: " + productId));

        if (product.getUserId().equals(userId)) {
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
                    .price(product.getPrice())
                    .build();
            cartItemRepository.save(newItem);
        }
    }

    @Override
    public void updateCartItemQuantity(Long userId, Long productId, int quantity) {

    }

    @Override
    public void removeItemFromCart(Long userId, Long cartItemId) {

    }

    @Override
    public void clearCart(Long userId) {

    }

    @Override
    public List<CartItemResponse> getCartItems(Long userId) {
        return List.of();
    }
}
