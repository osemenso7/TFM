package com.finantialWeb.FinantialWeb.module_dashboard.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.finantialWeb.FinantialWeb.module_dashboard.controller.model.DashboardImportsDto;
import com.finantialWeb.FinantialWeb.module_dashboard.service.DashboardService;
import com.finantialWeb.FinantialWeb.module_dashboard.utils.exceptions.ExceptionsDashboard;
import com.finantialWeb.FinantialWeb.module_imports.utils.exceptions.ExceptionsImports;
import com.finantialWeb.FinantialWeb.module_users.utils.exceptions.ExceptionsUsers;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
@Tag(name = "Dashboard Controller", description = "Gestiona la configuración y los resúmenes financieros del usuario.")
@RequestMapping("/dashboard")
public class DashboardController {

    private final DashboardService dashboardService;

    @Operation(
        operationId = "getSelectedImports",
        description = "Obtener las importaciones seleccionadas",
        summary = "Recupera las importaciones seleccionadas en el resumen global y su orden."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Selected imports retrieved successfully"),
            @ApiResponse(responseCode = "401", description = ExceptionsUsers.USER_NOT_AUTHENTICATED),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @GetMapping("/imports")
    public ResponseEntity<List<Long>> getSelectedImports() {
        List<Long> response = dashboardService.getSelectedImports();

        return ResponseEntity.ok(response);
    }

    @Operation(
        operationId = "saveSelectedImports",
        description = "Guardar las importaciones seleccionadas",
        summary = "Actualiza las importaciones incluidas en el resumen global y su orden."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Selected imports saved successfully"),
            @ApiResponse(responseCode = "400", description = ExceptionsDashboard.INVALID_IMPORT_SELECTION + " / " + ExceptionsImports.IMPORT_NOT_FOUND),
            @ApiResponse(responseCode = "401", description = ExceptionsUsers.USER_NOT_AUTHENTICATED),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @PutMapping("/imports")
    public ResponseEntity<Void> saveSelectedImports(@Valid @RequestBody DashboardImportsDto dashboardImportsDto) {
        dashboardService.saveSelectedImports(dashboardImportsDto.getImportIds());

        return ResponseEntity.noContent().build();
    }
}