package com.inventory.modules.products.service;

import com.inventory.common.exception.BadRequestException;
import com.inventory.modules.categories.entity.Category;
import com.inventory.modules.categories.repository.CategoryRepository;
import com.inventory.modules.products.dto.ProductImportPreviewDto;
import com.inventory.modules.products.repository.ProductRepository;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockMultipartFile;

import java.io.ByteArrayOutputStream;
import java.io.ByteArrayInputStream;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProductImportServiceTest {
    @Mock private ProductRepository productRepository;
    @Mock private CategoryRepository categoryRepository;
    @Mock private ProductImportRowPersister rowPersister;

    @Test
    void generatesTemplateWithDropdownOfActiveCategories() throws Exception {
        when(categoryRepository.findAllByActiveTrue()).thenReturn(List.of(
                Category.builder().id(1L).name("Laptops").active(true).build(),
                Category.builder().id(2L).name("Monitores").active(true).build()));
        ProductImportService service = new ProductImportService(productRepository, categoryRepository, rowPersister, 10485760, 1000, 15);

        try (XSSFWorkbook workbook = new XSSFWorkbook(new ByteArrayInputStream(service.generateTemplate()))) {
            assertThat(workbook.getSheet("Productos").getRow(0).getLastCellNum()).isEqualTo((short) 8);
            assertThat(workbook.isSheetHidden(workbook.getSheetIndex("Categorias"))).isTrue();
            assertThat(workbook.getSheet("Categorias").getRow(0).getCell(0).getStringCellValue()).isEqualTo("Laptops");
            assertThat(workbook.getSheet("Productos").getDataValidations())
                    .singleElement()
                    .satisfies(validation -> assertThat(validation.getValidationConstraint().getFormula1())
                            .isEqualTo("ActiveCategories"));
        }
    }

    @Test
    void refusesToGenerateTemplateWithoutActiveCategories() {
        when(categoryRepository.findAllByActiveTrue()).thenReturn(List.of());
        ProductImportService service = new ProductImportService(productRepository, categoryRepository, rowPersister, 10485760, 1000, 15);

        assertThatThrownBy(service::generateTemplate)
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("categoría activa");
    }

    @Test
    void previewsValidExcelAndDetectsDuplicateSku() throws Exception {
        Category category = Category.builder().id(1L).name("Electrónica").active(true).build();
        when(categoryRepository.findByNameIgnoreCase("Electrónica")).thenReturn(Optional.of(category));
        when(productRepository.existsBySku("PROD-001")).thenReturn(false);

        ProductImportService service = new ProductImportService(productRepository, categoryRepository, rowPersister, 10485760, 1000, 15);
        ProductImportPreviewDto preview = service.preview(new MockMultipartFile("file", "productos.xlsx", "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet", workbook(
                "PROD-001", "Laptop", "Electrónica", 650, 899, 10, 2)), "admin");

        assertThat(preview.getTotalRows()).isEqualTo(1);
        assertThat(preview.getValidCount()).isEqualTo(1);
        assertThat(preview.getRows().get(0).getSku()).isEqualTo("PROD-001");
    }

    @Test
    void rejectsEmptyFile() {
        ProductImportService service = new ProductImportService(productRepository, categoryRepository, rowPersister, 10485760, 1000, 15);
        MockMultipartFile file = new MockMultipartFile("file", "empty.xlsx", "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet", new byte[0]);

        assertThatThrownBy(() -> service.preview(file, "admin"))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("vacío");
    }

    @Test
    void detectsMissingCategoryAndNegativePrice() throws Exception {
        when(categoryRepository.findByNameIgnoreCase("Inexistente")).thenReturn(Optional.empty());
        ProductImportService service = new ProductImportService(productRepository, categoryRepository, rowPersister, 10485760, 1000, 15);

        ProductImportPreviewDto preview = service.preview(new MockMultipartFile("file", "productos.xlsx", "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
                workbook("PROD-2", "Producto", "Inexistente", -1, 20, 1, 0)), "admin");

        assertThat(preview.getErrorCount()).isEqualTo(1);
        assertThat(preview.getMissingCategoryCount()).isEqualTo(1);
        assertThat(preview.getRows().get(0).getErrors()).anyMatch(error -> error.contains("Precio de compra"));
    }

    private byte[] workbook(String sku, String name, String category, double purchase, double sale, int stock, int minimum) throws Exception {
        try (XSSFWorkbook workbook = new XSSFWorkbook(); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            var sheet = workbook.createSheet("Productos");
            var header = sheet.createRow(0);
            String[] headers = {"SKU", "Nombre del producto", "Categoría", "Precio de compra", "Precio de venta", "Stock inicial", "Stock mínimo", "Descripción"};
            for (int i = 0; i < headers.length; i++) header.createCell(i).setCellValue(headers[i]);
            var row = sheet.createRow(1);
            row.createCell(0).setCellValue(sku);
            row.createCell(1).setCellValue(name);
            row.createCell(2).setCellValue(category);
            row.createCell(3).setCellValue(purchase);
            row.createCell(4).setCellValue(sale);
            row.createCell(5).setCellValue(stock);
            row.createCell(6).setCellValue(minimum);
            row.createCell(7).setCellValue("Descripción");
            workbook.write(out);
            return out.toByteArray();
        }
    }
}
