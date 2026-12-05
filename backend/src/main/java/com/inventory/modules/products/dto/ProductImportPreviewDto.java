package com.inventory.modules.products.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.List;

@Getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProductImportPreviewDto {
    private String importId;
    private int totalRows;
    private int validCount;
    private int errorCount;
    private int duplicateCount;
    private int missingCategoryCount;
    private Instant expiresAt;
    private List<ProductImportRowDto> rows;
}
