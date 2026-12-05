package com.inventory.modules.products.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.List;

@Getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProductImportResultDto {
    private int importedCount;
    private int skippedCount;
    private int errorCount;
    private List<ProductImportRowDto> errors;
}
