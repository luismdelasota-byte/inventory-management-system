package com.inventory.modules.products.controller;

import com.inventory.common.response.ApiResponse;
import com.inventory.modules.products.dto.ProductImportConfirmRequestDto;
import com.inventory.modules.products.dto.ProductImportPreviewDto;
import com.inventory.modules.products.dto.ProductImportResultDto;
import com.inventory.modules.products.service.ProductImportService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/products/import")
@RequiredArgsConstructor
@Tag(name = "Product Import", description = "Bulk product import with Excel")
@SecurityRequirement(name = "bearerAuth")
@PreAuthorize("hasRole('ADMIN')")
public class ProductImportController {
    private final ProductImportService importService;

    @GetMapping("/template")
    @Operation(summary = "Download the Excel product import template")
    public ResponseEntity<byte[]> downloadTemplate() {
        byte[] template = importService.generateTemplate();
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"plantilla_importacion_productos.xlsx\"")
                .contentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
                .body(template);
    }

    @PostMapping(value = "/preview", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "Preview an Excel product import")
    public ResponseEntity<ApiResponse<ProductImportPreviewDto>> preview(
            @RequestParam("file") MultipartFile file,
            Authentication authentication) {
        ProductImportPreviewDto preview = importService.preview(file, authentication.getName());
        return ResponseEntity.ok(ApiResponse.success("Vista previa preparada.", preview));
    }

    @PostMapping("/confirm")
    @Operation(summary = "Confirm a previously previewed import")
    public ResponseEntity<ApiResponse<ProductImportResultDto>> confirm(
            @Valid @RequestBody ProductImportConfirmRequestDto request,
            Authentication authentication) {
        ProductImportResultDto result = importService.confirm(request, authentication.getName());
        return ResponseEntity.ok(ApiResponse.success(
                result.getImportedCount() > 0 ? "Importación completada." : "Importación completada con errores.",
                result));
    }
}
