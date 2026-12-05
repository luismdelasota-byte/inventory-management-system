package com.inventory.modules.products.service;

import com.inventory.modules.categories.entity.Category;
import com.inventory.modules.products.dto.ProductImportRowDto;
import com.inventory.modules.products.entity.Product;
import com.inventory.modules.products.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Component
@RequiredArgsConstructor
public class ProductImportRowPersister {
    private final ProductRepository productRepository;

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public boolean saveIfValid(ProductImportRowDto row, Category category) {
        if (productRepository.existsBySku(row.getSku())) {
            return false;
        }

        Product product = Product.builder()
                .sku(row.getSku())
                .name(row.getName())
                .description(row.getDescription())
                .category(category)
                .purchasePrice(row.getPurchasePrice())
                .salePrice(row.getSalePrice())
                .stockQuantity(row.getStockQuantity())
                .minimumStock(row.getMinimumStock())
                .active(true)
                .build();
        try {
            productRepository.saveAndFlush(product);
            return true;
        } catch (DataIntegrityViolationException ex) {
            return false;
        }
    }
}
