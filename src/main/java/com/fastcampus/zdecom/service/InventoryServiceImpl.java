package com.fastcampus.zdecom.service;

import com.fastcampus.zdecom.common.errors.InventoryException;
import com.fastcampus.zdecom.entity.Product;
import com.fastcampus.zdecom.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class InventoryServiceImpl implements InventoryService {

    private final ProductRepository productRepository;

    @Override
    @Transactional
    public boolean checkAndLockInventory(Map<Long, Integer> productQuantities) {
        for (Map.Entry<Long, Integer> entry : productQuantities.entrySet()) {
            Product product = productRepository.findByIdWithPessimisticLock(entry.getKey())
                    .orElseThrow(() -> new InventoryException("Product not found with id: " + entry.getKey()));

            if (product.getStockQuantity() < entry.getValue()) {
                return false;
            }
        }

        return true;
    }

    @Override
    @Transactional
    public void decreaseQuantity(Map<Long, Integer> productQuantities) {
        for (Map.Entry<Long, Integer> entry : productQuantities.entrySet()) {
            Product product = productRepository.findByIdWithPessimisticLock(entry.getKey())
                    .orElseThrow(() -> new InventoryException("Product not found with id: " + entry.getKey()));

            if (product.getStockQuantity() < entry.getValue()) {
                throw new InventoryException("Insufficient inventory for product with idt: " + entry.getKey());
            }

            Integer newQuantity = product.getStockQuantity() - entry.getValue();
            product.setStockQuantity(newQuantity);

            productRepository.save(product);
        }
    }

    @Override
    @Transactional
    public void increaseQuantity(Map<Long, Integer> productQuantities) {
        for (Map.Entry<Long, Integer> entry : productQuantities.entrySet()) {
            Product product = productRepository.findByIdWithPessimisticLock(entry.getKey())
                    .orElseThrow(() -> new InventoryException("Product not found with id: " + entry.getKey()));

            Integer newQuantity = product.getStockQuantity() + entry.getValue();
            product.setStockQuantity(newQuantity);

            productRepository.save(product);
        }
    }
}
