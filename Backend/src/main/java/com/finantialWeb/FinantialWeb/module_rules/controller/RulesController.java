package com.finantialWeb.FinantialWeb.module_rules.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.finantialWeb.FinantialWeb.module_categories.utils.exceptions.ExceptionsCategories;
import com.finantialWeb.FinantialWeb.module_rules.controller.model.RuleEnabledRequestDto;
import com.finantialWeb.FinantialWeb.module_rules.controller.model.RuleOrderRequestDto;
import com.finantialWeb.FinantialWeb.module_rules.controller.model.RuleRequestDto;
import com.finantialWeb.FinantialWeb.module_rules.controller.model.RuleResponseDto;
import com.finantialWeb.FinantialWeb.module_rules.service.RulesService;
import com.finantialWeb.FinantialWeb.module_rules.utils.exceptions.ExceptionsRules;
import com.finantialWeb.FinantialWeb.module_users.utils.exceptions.ExceptionsUsers;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
@Tag(name = "Rules Controller", description = "Microservicio encargado de gestionar las reglas de categorización.")
@RequestMapping("/rules")
public class RulesController {

    private final RulesService rulesService;

    @Operation(
        operationId = "getAllRules",
        description = "Obtener todas las reglas del usuario",
        summary = "Devuelve las reglas del usuario autenticado ordenadas por prioridad."
    )
    @ApiResponses(value = {
        @ApiResponse(
            responseCode = "200",
            description = "Rules retrieved successfully",
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(implementation = RuleResponseDto[].class)
            )
        ),
        @ApiResponse(responseCode = "401", description = ExceptionsUsers.USER_NOT_AUTHENTICATED),
        @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @GetMapping
    public ResponseEntity<List<RuleResponseDto>> getAllRules() {
        return ResponseEntity.ok(rulesService.getAllRules());
    }

    @Operation(
        operationId = "createRule",
        description = "Crear una regla de categorización",
        summary = "Crea una regla y sus condiciones asociadas al usuario autenticado."
    )
    @ApiResponses(value = {
        @ApiResponse(
            responseCode = "201",
            description = "Rule created successfully",
            content = @Content(schema = @Schema(implementation = RuleResponseDto.class))
        ),
        @ApiResponse(
            responseCode = "400",
            description = ExceptionsRules.INVALID_RULE + " / " + ExceptionsCategories.CATEGORY_NOT_FOUND
        ),
        @ApiResponse(responseCode = "401", description = ExceptionsUsers.USER_NOT_AUTHENTICATED),
        @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @PostMapping
    public ResponseEntity<RuleResponseDto> createRule(@Valid @RequestBody RuleRequestDto ruleRequestDto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(rulesService.createRule(ruleRequestDto));
    }

    @Operation(
        operationId = "updateRule",
        description = "Actualizar una regla de categorización",
        summary = "Actualiza una regla del usuario autenticado y sus condiciones."
    )
    @ApiResponses(value = {
        @ApiResponse(
            responseCode = "204",
            description = "Rule updated successfully",
            content = @Content
        ),
        @ApiResponse(
            responseCode = "400",
            description = ExceptionsRules.INVALID_RULE + " / " + ExceptionsRules.RULE_NOT_FOUND + " / " + ExceptionsCategories.CATEGORY_NOT_FOUND
        ),
        @ApiResponse(responseCode = "401", description = ExceptionsUsers.USER_NOT_AUTHENTICATED),
        @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @PutMapping("/{ruleId}")
    public ResponseEntity<Void> updateRule(@PathVariable Long ruleId, @Valid @RequestBody RuleRequestDto ruleRequestDto) {
        rulesService.updateRule(ruleId, ruleRequestDto);

        return ResponseEntity.noContent().build();
    }

    @Operation(
        operationId = "deleteRule",
        description = "Eliminar una regla de categorización",
        summary = "Elimina una regla del usuario autenticado y sus condiciones."
    )
    @ApiResponses(value = {
        @ApiResponse(
            responseCode = "204",
            description = "Rule deleted successfully",
            content = @Content
        ),
        @ApiResponse(responseCode = "400", description = ExceptionsRules.RULE_NOT_FOUND),
        @ApiResponse(responseCode = "401", description = ExceptionsUsers.USER_NOT_AUTHENTICATED),
        @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @DeleteMapping("/{ruleId}")
    public ResponseEntity<Void> deleteRule(@PathVariable Long ruleId) {
        rulesService.deleteRule(ruleId);

        return ResponseEntity.noContent().build();
    }

    @Operation(
        operationId = "reorderRules",
        description = "Reordenar las reglas de categorización",
        summary = "Actualiza las prioridades de las reglas del usuario autenticado."
    )
    @ApiResponses(value = {
        @ApiResponse(
            responseCode = "204",
            description = "Rules reordered successfully",
            content = @Content
        ),
        @ApiResponse(responseCode = "400", description = ExceptionsRules.INVALID_RULE_ORDER),
        @ApiResponse(responseCode = "401", description = ExceptionsUsers.USER_NOT_AUTHENTICATED),
        @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @PutMapping("/order")
    public ResponseEntity<Void> reorderRules(@Valid @RequestBody RuleOrderRequestDto ruleOrderRequestDto) {
        rulesService.reorderRules(ruleOrderRequestDto);

        return ResponseEntity.noContent().build();
    }

    @Operation(
        operationId = "saveEnabledRules",
        description = "Guardar las reglas habilitadas",
        summary = "Actualiza el estado de habilitación de las reglas del usuario autenticado."
    )
    @ApiResponses(value = {
        @ApiResponse(
            responseCode = "204",
            description = "Enabled rules saved successfully",
            content = @Content
        ),
        @ApiResponse(responseCode = "400", description = ExceptionsRules.INVALID_RULE),
        @ApiResponse(responseCode = "401", description = ExceptionsUsers.USER_NOT_AUTHENTICATED),
        @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @PutMapping("/enabled")
    public ResponseEntity<Void> saveEnabledRules(@Valid @RequestBody RuleEnabledRequestDto ruleEnabledRequestDto) {
        rulesService.saveEnabledRules(ruleEnabledRequestDto.getRuleIds());

        return ResponseEntity.noContent().build();
    }
}