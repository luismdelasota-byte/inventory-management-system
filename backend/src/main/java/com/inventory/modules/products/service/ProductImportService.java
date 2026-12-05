package com.inventory.modules.products.service;

import com.inventory.common.exception.BadRequestException;
import com.inventory.common.exception.ConflictException;
import com.inventory.modules.categories.entity.Category;
import com.inventory.modules.categories.repository.CategoryRepository;
import com.inventory.modules.products.dto.ProductImportConfirmRequestDto;
import com.inventory.modules.products.dto.ProductImportPreviewDto;
import com.inventory.modules.products.dto.ProductImportResultDto;
import com.inventory.modules.products.dto.ProductImportRowDto;
import com.inventory.modules.products.repository.ProductRepository;
import lombok.Getter;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.ss.util.CellRangeAddressList;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class ProductImportService {
    private static final List<String> HEADERS = List.of(
            "SKU", "Nombre del producto", "Categoría", "Precio de compra",
            "Precio de venta", "Stock inicial", "Stock mínimo", "Descripción");

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;
    private final ProductImportRowPersister rowPersister;
    private final long maxFileSize;
    private final int maxRows;
    private final long expirationMillis;
    private final Map<String, ImportSession> sessions = new ConcurrentHashMap<>();

    public ProductImportService(ProductRepository productRepository,
                                CategoryRepository categoryRepository,
                                ProductImportRowPersister rowPersister,
                                @Value("${app.product-import.max-file-size:10485760}") long maxFileSize,
                                @Value("${app.product-import.max-rows:1000}") int maxRows,
                                @Value("${app.product-import.expiration-minutes:15}") long expirationMinutes) {
        this.productRepository = productRepository;
        this.categoryRepository = categoryRepository;
        this.rowPersister = rowPersister;
        this.maxFileSize = maxFileSize;
        this.maxRows = maxRows;
        this.expirationMillis = expirationMinutes * 60_000L;
    }

    public byte[] generateTemplate() {
        try (XSSFWorkbook workbook = new XSSFWorkbook(); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            List<Category> activeCategories = categoryRepository.findAllByActiveTrue().stream()
                    .sorted(Comparator.comparing(Category::getName, String.CASE_INSENSITIVE_ORDER))
                    .toList();
            if (activeCategories.isEmpty()) {
                throw new BadRequestException("Crea al menos una categoría activa antes de descargar la plantilla.");
            }

            Sheet sheet = workbook.createSheet("Productos");
            Row header = sheet.createRow(0);
            for (int i = 0; i < HEADERS.size(); i++) {
                Cell cell = header.createCell(i);
                cell.setCellValue(HEADERS.get(i));
                sheet.setColumnWidth(i, switch (i) {
                    case 0 -> 18 * 256;
                    case 1 -> 34 * 256;
                    case 2 -> 24 * 256;
                    case 7 -> 40 * 256;
                    default -> 20 * 256;
                });
            }
            CellStyle currency = workbook.createCellStyle();
            currency.setDataFormat(workbook.createDataFormat().getFormat("$#,##0.00"));
            for (int i = 1; i <= 10; i++) {
                Row row = sheet.createRow(i);
                row.createCell(3).setCellStyle(currency);
                row.createCell(4).setCellStyle(currency);
            }

            Sheet categorySheet = workbook.createSheet("Categorias");
            for (int i = 0; i < activeCategories.size(); i++) {
                categorySheet.createRow(i).createCell(0).setCellValue(activeCategories.get(i).getName());
            }
            Name categoryRange = workbook.createName();
            categoryRange.setNameName("ActiveCategories");
            categoryRange.setRefersToFormula("'Categorias'!$A$1:$A$" + activeCategories.size());
            DataValidationHelper validationHelper = sheet.getDataValidationHelper();
            DataValidationConstraint constraint = validationHelper.createFormulaListConstraint("ActiveCategories");
            DataValidation validation = validationHelper.createValidation(
                    constraint, new CellRangeAddressList(1, maxRows, 2, 2));
            validation.setShowErrorBox(true);
            validation.createPromptBox("Categoría del producto", "Selecciona una categoría activa de la lista.");
            validation.createErrorBox("Categoría no válida", "Elige una categoría de la lista.");
            sheet.addValidationData(validation);
            workbook.setSheetHidden(1, true);

            workbook.write(out);
            return out.toByteArray();
        } catch (IOException ex) {
            throw new BadRequestException("No se pudo generar la plantilla Excel.");
        }
    }

    public ProductImportPreviewDto preview(MultipartFile file, String username) {
        validateFile(file);
        byte[] bytes;
        try {
            bytes = file.getBytes();
        } catch (IOException ex) {
            throw new BadRequestException("No se pudo leer el archivo Excel.");
        }
        if (bytes.length < 4 || bytes[0] != 0x50 || bytes[1] != 0x4B
                || bytes[2] != 0x03 || bytes[3] != 0x04) {
            throw new BadRequestException("El archivo no tiene un formato Excel .xlsx válido.");
        }

        List<ProductImportRowDto> rows;
        try (XSSFWorkbook workbook = new XSSFWorkbook(new ByteArrayInputStream(bytes))) {
            Sheet sheet = workbook.getSheet("Productos");
            if (sheet == null) {
                throw new BadRequestException("El archivo debe contener una hoja llamada Productos.");
            }
            validateHeaders(sheet);
            rows = readRows(sheet);
        } catch (BadRequestException ex) {
            throw ex;
        } catch (Exception ex) {
            throw new BadRequestException("El archivo Excel está malformado o no puede ser leído.");
        }

        if (rows.size() > maxRows) {
            throw new BadRequestException("El archivo supera el límite de " + maxRows + " filas.");
        }

        Set<String> skuSeen = new HashSet<>();
        int duplicateCount = 0;
        int missingCategoryCount = 0;
        int validCount = 0;

        for (ProductImportRowDto row : rows) {
            boolean duplicateInFile = false;
            if (row.getSku() != null) {
                if (!skuSeen.add(row.getSku())) {
                    row.getErrors().add("SKU duplicado dentro del archivo.");
                    duplicateInFile = true;
                    duplicateCount++;
                }
            }
            if (row.getSku() != null && productRepository.existsBySku(row.getSku()) && !duplicateInFile) {
                row.getErrors().add("El SKU ya existe en PostgreSQL.");
                duplicateCount++;
            }

            if (row.getCategoryName() != null) {
                Optional<Category> category = categoryRepository.findByNameIgnoreCase(row.getCategoryName());
                if (category.isEmpty()) {
                    row.getErrors().add("Categoría inexistente.");
                    missingCategoryCount++;
                } else if (!Boolean.TRUE.equals(category.get().getActive())) {
                    row.getErrors().add("Categoría inactiva.");
                    missingCategoryCount++;
                } else {
                    row.setCategoryId(category.get().getId());
                }
            }
            row.setValid(row.getErrors().isEmpty());
            if (row.isValid()) validCount++;
        }

        cleanupExpired();
        String importId = UUID.randomUUID().toString();
        Instant expiresAt = Instant.now().plusMillis(expirationMillis);
        sessions.put(importId, new ImportSession(username, expiresAt, rows));
        return ProductImportPreviewDto.builder()
                .importId(importId)
                .totalRows(rows.size())
                .validCount(validCount)
                .errorCount(rows.size() - validCount)
                .duplicateCount(duplicateCount)
                .missingCategoryCount(missingCategoryCount)
                .expiresAt(expiresAt)
                .rows(rows)
                .build();
    }

    public ProductImportResultDto confirm(ProductImportConfirmRequestDto request, String username) {
        ImportSession session = sessions.get(request.getImportId());
        if (session == null) {
            throw new ConflictException("La referencia de importación no existe o ya fue utilizada.");
        }
        synchronized (session) {
            if (!session.username.equals(username)) {
                throw new ConflictException("La importación pertenece a otro usuario.");
            }
            if (Instant.now().isAfter(session.expiresAt)) {
                sessions.remove(request.getImportId());
                throw new ConflictException("La importación expiró. Realiza una nueva vista previa.");
            }
            if (session.confirmed) {
                throw new ConflictException("Esta importación ya fue confirmada.");
            }
            session.confirmed = true;

            List<ProductImportRowDto> errors = new ArrayList<>();
            int imported = 0;
            for (ProductImportRowDto row : session.rows) {
                if (!row.isValid()) {
                    errors.add(row);
                    continue;
                }
                if (productRepository.existsBySku(row.getSku())) {
                    row.getErrors().add("El SKU ya existe en PostgreSQL.");
                    row.setValid(false);
                    errors.add(row);
                    continue;
                }
                Optional<Category> category = categoryRepository.findById(row.getCategoryId());
                if (category.isEmpty() || !Boolean.TRUE.equals(category.get().getActive())) {
                    row.getErrors().add("La categoría ya no existe o está inactiva.");
                    row.setValid(false);
                    errors.add(row);
                    continue;
                }
                if (rowPersister.saveIfValid(row, category.get())) {
                    imported++;
                } else {
                    row.getErrors().add("El SKU dejó de estar disponible al confirmar.");
                    row.setValid(false);
                    errors.add(row);
                }
            }
            sessions.remove(request.getImportId());
            int skipped = session.rows.size() - imported;
            return ProductImportResultDto.builder()
                    .importedCount(imported)
                    .skippedCount(skipped)
                    .errorCount(errors.size())
                    .errors(errors)
                    .build();
        }
    }

    private void validateFile(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new BadRequestException("El archivo Excel no puede estar vacío.");
        }
        if (file.getSize() > maxFileSize) {
            throw new BadRequestException("El archivo supera el tamaño máximo permitido.");
        }
        String name = file.getOriginalFilename();
        if (name == null || !name.toLowerCase(Locale.ROOT).endsWith(".xlsx")) {
            throw new BadRequestException("Solo se permiten archivos Excel .xlsx.");
        }
    }

    private void validateHeaders(Sheet sheet) {
        Row header = sheet.getRow(0);
        if (header == null || header.getLastCellNum() < HEADERS.size()) {
            throw new BadRequestException("Las columnas del archivo no coinciden con la plantilla.");
        }
        for (int i = 0; i < HEADERS.size(); i++) {
            if (!HEADERS.get(i).equals(text(header.getCell(i)).trim())) {
                throw new BadRequestException("Las columnas del archivo no coinciden con la plantilla.");
            }
        }
    }

    private List<ProductImportRowDto> readRows(Sheet sheet) {
        List<ProductImportRowDto> rows = new ArrayList<>();
        for (int i = 1; i <= sheet.getLastRowNum(); i++) {
            Row row = sheet.getRow(i);
            if (row == null || isBlank(row)) continue;
            ProductImportRowDto dto = ProductImportRowDto.builder()
                    .rowNumber(i + 1)
                    .errors(new ArrayList<>())
                    .build();
            dto.setSku(normalizeSku(text(row.getCell(0))));
            dto.setName(trimmed(text(row.getCell(1))));
            dto.setCategoryName(trimmed(text(row.getCell(2))));
            dto.setPurchasePrice(readDecimal(row.getCell(3), "Precio de compra", dto));
            dto.setSalePrice(readDecimal(row.getCell(4), "Precio de venta", dto));
            dto.setStockQuantity(readInteger(row.getCell(5), "Stock inicial", dto));
            dto.setMinimumStock(readInteger(row.getCell(6), "Stock mínimo", dto));
            dto.setDescription(trimmed(text(row.getCell(7))));

            if (dto.getSku() == null) dto.getErrors().add("SKU obligatorio.");
            else if (dto.getSku().length() > 50) dto.getErrors().add("SKU excede 50 caracteres.");
            if (dto.getName() == null) dto.getErrors().add("Nombre del producto obligatorio.");
            else if (dto.getName().length() > 200) dto.getErrors().add("Nombre excede 200 caracteres.");
            if (dto.getCategoryName() == null) dto.getErrors().add("Categoría obligatoria.");
            if (dto.getDescription() != null && dto.getDescription().length() > 1000) {
                dto.getErrors().add("Descripción excede 1000 caracteres.");
            }
            rows.add(dto);
        }
        return rows;
    }

    private boolean isBlank(Row row) {
        for (int i = 0; i < 8; i++) {
            if (row.getCell(i) != null && row.getCell(i).getCellType() != CellType.BLANK
                    && !text(row.getCell(i)).isBlank()) return false;
        }
        return true;
    }

    private String text(Cell cell) {
        if (cell == null) return "";
        return switch (cell.getCellType()) {
            case STRING -> cell.getStringCellValue();
            case NUMERIC -> BigDecimal.valueOf(cell.getNumericCellValue()).stripTrailingZeros().toPlainString();
            case BOOLEAN -> Boolean.toString(cell.getBooleanCellValue());
            case FORMULA -> {
                try { yield cell.getCachedFormulaResultType() == CellType.NUMERIC
                        ? BigDecimal.valueOf(cell.getNumericCellValue()).stripTrailingZeros().toPlainString()
                        : cell.getStringCellValue(); }
                catch (Exception ex) { yield ""; }
            }
            default -> "";
        };
    }

    private BigDecimal readDecimal(Cell cell, String label, ProductImportRowDto dto) {
        if (cell == null) {
            dto.getErrors().add(label + " obligatorio.");
            return null;
        }
        try {
            BigDecimal value = switch (cell.getCellType()) {
                case NUMERIC -> BigDecimal.valueOf(cell.getNumericCellValue()).setScale(2, java.math.RoundingMode.HALF_UP);
                case STRING -> new BigDecimal(text(cell).trim());
                default -> null;
            };
            if (value == null) throw new NumberFormatException();
            if (value.signum() < 0) throw new NumberFormatException();
            if (value.scale() > 2) dto.getErrors().add(label + " debe tener como máximo dos decimales.");
            return value;
        } catch (NumberFormatException ex) {
            dto.getErrors().add(label + " debe ser un número válido y no negativo.");
            return null;
        }
    }

    private Integer readInteger(Cell cell, String label, ProductImportRowDto dto) {
        if (cell == null) {
            dto.getErrors().add(label + " obligatorio.");
            return null;
        }
        try {
            double value = switch (cell.getCellType()) {
                case NUMERIC -> cell.getNumericCellValue();
                case STRING -> Double.parseDouble(text(cell).trim());
                default -> Double.NaN;
            };
            if (!Double.isFinite(value) || value < 0 || value % 1 != 0 || value > Integer.MAX_VALUE) {
                throw new NumberFormatException();
            }
            return (int) value;
        } catch (NumberFormatException ex) {
            dto.getErrors().add(label + " debe ser un entero válido y no negativo.");
            return null;
        }
    }

    private String trimmed(String value) {
        if (value == null) return null;
        String result = value.trim();
        return result.isEmpty() ? null : result;
    }

    private String normalizeSku(String value) {
        String trimmed = trimmed(value);
        return trimmed == null ? null : trimmed.toUpperCase(Locale.ROOT);
    }

    private void cleanupExpired() {
        Instant now = Instant.now();
        sessions.forEach((id, session) -> {
            if (now.isAfter(session.expiresAt)) sessions.remove(id);
        });
    }

    @Getter
    private static class ImportSession {
        private final String username;
        private final Instant expiresAt;
        private final List<ProductImportRowDto> rows;
        private volatile boolean confirmed;

        private ImportSession(String username, Instant expiresAt, List<ProductImportRowDto> rows) {
            this.username = username;
            this.expiresAt = expiresAt;
            this.rows = rows;
        }
    }
}
