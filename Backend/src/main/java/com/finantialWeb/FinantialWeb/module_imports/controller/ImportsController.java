package com.finantialWeb.FinantialWeb.module_imports.controller;

import java.io.IOException;
import java.util.List;

import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import com.finantialWeb.FinantialWeb.module_imports.controller.model.ImportResponseDto;
import com.finantialWeb.FinantialWeb.module_imports.controller.model.ImportSummaryDto;
import com.finantialWeb.FinantialWeb.module_imports.controller.model.UpdateTransactionCategoryDto;
import com.finantialWeb.FinantialWeb.module_imports.service.ImportsService;
import com.finantialWeb.FinantialWeb.module_imports.utils.exceptions.ExceptionsImports;
import com.finantialWeb.FinantialWeb.module_users.utils.exceptions.ExceptionsUsers;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
@Tag(name = "Imports Controller", description = "Microservicio encargado de gestionar los archivos importados.")
@RequestMapping("/imports")
public class ImportsController {

    private final ImportsService importsService;

    @Operation(
        operationId = "getAllImports",
        description = "Obtener las importaciones del usuario",
        summary = "Recupera el listado de importaciones del usuario autenticado."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200",
                    description = "Imports retrieved successfully",
                    content = @Content(
                            mediaType = "application/json",
                            array = @ArraySchema(
                                    schema = @Schema(implementation = ImportSummaryDto.class)))),
            @ApiResponse(responseCode = "401",
                    description = ExceptionsUsers.USER_NOT_AUTHENTICATED),
            @ApiResponse(responseCode = "500",
                    description = "Internal server error")
    })
    @GetMapping()
    public ResponseEntity<List<ImportSummaryDto>> getAllImports() {
        List<ImportSummaryDto> response = importsService.getAllImports();

        return ResponseEntity.ok(response);
    }

    @Operation(
        operationId = "getLatestImport",
        description = "Obtener la última importación del usuario",
        summary = "Recupera la última importación y sus transacciones."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200",
                    description = "Import retrieved successfully",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ImportResponseDto.class))),
            @ApiResponse(responseCode = "204",
                    description = "No imports found",
                    content = @Content),
            @ApiResponse(responseCode = "401",
                    description = ExceptionsUsers.USER_NOT_AUTHENTICATED),
            @ApiResponse(responseCode = "500",
                    description = "Internal server error")
    })
    @GetMapping("/latest")
    public ResponseEntity<ImportResponseDto> getLatestImport() {

        ImportResponseDto response = importsService.getLatestImport();

        if (response == null) {
            return ResponseEntity.noContent().build();
        }

        return ResponseEntity.ok(response);
    }

    @Operation(
        operationId = "getImport",
        description = "Obtener una importación del usuario",
        summary = "Recupera una importación concreta y sus transacciones."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200",
                    description = "Import retrieved successfully",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ImportResponseDto.class))),
            @ApiResponse(responseCode = "400",
                    description = ExceptionsImports.IMPORT_NOT_FOUND),
            @ApiResponse(responseCode = "401",
                    description = ExceptionsUsers.USER_NOT_AUTHENTICATED),
            @ApiResponse(responseCode = "500",
                    description = "Internal server error")
    })
    @GetMapping("/{importId}")
    public ResponseEntity<ImportResponseDto> getImport(@PathVariable Long importId) {
        ImportResponseDto response = importsService.getImport(importId);

        return ResponseEntity.ok(response);
    }

    @Operation(
        operationId = "importCsv",
        description = "Importar movimientos bancarios",
        summary = "Recibe un archivo CSV de CaixaBank y procesa sus movimientos.")
    @ApiResponses(value = {
        @ApiResponse(
            responseCode = "200",
            description = "File processed successfully",
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(implementation = ImportResponseDto.class)
            )
        ),
        @ApiResponse(responseCode = "400", description = ExceptionsImports.INVALID_FILE),
        @ApiResponse(responseCode = "401", description = ExceptionsUsers.USER_NOT_AUTHENTICATED),
        @ApiResponse(responseCode = "500",description = "Internal server error")
    })
    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ImportResponseDto> importCsv(@RequestParam("file") MultipartFile file) throws IOException {
        ImportResponseDto response = importsService.importCsv(file);

        return ResponseEntity.ok(response);
    }

    @Operation(
        operationId = "updateTransactionCategory",
        description = "Actualizar la categoría de una transacción",
        summary = "Modifica la categoría de una transacción del usuario autenticado."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Transaction category updated successfully", content = @Content),
            @ApiResponse(responseCode = "400", description = ExceptionsImports.TRANSACTION_NOT_FOUND),
            @ApiResponse(responseCode = "401", description = ExceptionsUsers.USER_NOT_AUTHENTICATED),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @PatchMapping("/transactions/{transactionId}/category")
    public ResponseEntity<Void> updateTransactionCategory(@PathVariable Long transactionId, @Valid @RequestBody UpdateTransactionCategoryDto updateTransactionCategoryDto) {
        importsService.updateTransactionCategory(transactionId, updateTransactionCategoryDto.getCategoryId());

        return ResponseEntity.noContent().build();
    }

    @Operation(
        operationId = "applyManualRules",
        description = "Aplicar reglas de categorización",
        summary = "Aplica las reglas activas del usuario sobre los movimientos financieros de una importación."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200",
                    description = "Rules applied successfully",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ImportResponseDto.class))),
            @ApiResponse(responseCode = "400",
                    description = ExceptionsImports.IMPORT_NOT_FOUND),
            @ApiResponse(responseCode = "401",
                    description = ExceptionsUsers.USER_NOT_AUTHENTICATED),
            @ApiResponse(responseCode = "500",
                    description = "Internal server error")
    })
    @PostMapping("/{importId}/rules/apply")
    public ResponseEntity<ImportResponseDto> applyManualRules(@PathVariable Long importId) {
        ImportResponseDto response = importsService.applyManualRules(importId);

        return ResponseEntity.ok(response);
    }

    @Operation(
        operationId = "undoManualRules",
        description = "Revertir la aplicación de reglas de categorización",
        summary = "Revierte los cambios producidos por la última aplicación manual de reglas sobre una importación."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200",
                    description = "Rule changes reverted successfully",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ImportResponseDto.class))),
            @ApiResponse(responseCode = "400",
                    description = ExceptionsImports.IMPORT_NOT_FOUND + " / " + ExceptionsImports.NO_RULE_CHANGES),
            @ApiResponse(responseCode = "401",
                    description = ExceptionsUsers.USER_NOT_AUTHENTICATED),
            @ApiResponse(responseCode = "500",
                    description = "Internal server error")
    })
    @PostMapping("/{importId}/rules/undo")
    public ResponseEntity<ImportResponseDto> undoManualRules(@PathVariable Long importId) {
        ImportResponseDto response = importsService.undoManualRules(importId);

        return ResponseEntity.ok(response);
    }

    @Operation(
        operationId = "deleteImport",
        description = "Eliminar una importación",
        summary = "Elimina una importación del usuario autenticado y sus transacciones."
        )
        @ApiResponses(value = {
                @ApiResponse(responseCode = "204",
                        description = "Import deleted successfully",
                        content = @Content),
                @ApiResponse(responseCode = "400",
                        description = ExceptionsImports.IMPORT_NOT_FOUND),
                @ApiResponse(responseCode = "401",
                        description = ExceptionsUsers.USER_NOT_AUTHENTICATED),
                @ApiResponse(responseCode = "500",
                        description = "Internal server error")
        })
        @DeleteMapping("/{importId}")
        public ResponseEntity<Void> deleteImport(@PathVariable Long importId) {
        importsService.deleteImport(importId);

        return ResponseEntity.noContent().build();
        }
}
