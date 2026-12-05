package com.inventory.modules.products.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProductImportRowDto {
    private int rowNumber;
    private String sku;
    private String name;
    private String categoryName;
    private BigDecimal purchasePrice;
    private BigDecimal salePrice;
    private Integer stockQuantity;
    private Integer minimumStock;
    private String description;
    private Long categoryId;
    @Builder.Default
    private boolean valid = false;
    @Builder.Default
    private List<String> errors = new ArrayList<>();
}
