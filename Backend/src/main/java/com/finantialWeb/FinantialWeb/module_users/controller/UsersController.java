package com.finantialWeb.FinantialWeb.module_users.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.finantialWeb.FinantialWeb.module_users.controller.model.*;
import com.finantialWeb.FinantialWeb.module_users.service.UsersService;
import com.finantialWeb.FinantialWeb.module_users.utils.exceptions.ExceptionsUsers;
import com.finantialWeb.FinantialWeb.security.JwtService;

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
@Tag(name = "Users Controller", description = "Microservicio encargado de gestionar los usuarios.")
@RequestMapping("/users")
public class UsersController {

    private final UsersService userService;
    private final JwtService jwtService;

    @Operation(
        operationId = "registerUser",
        description = "Registrar un nuevo usuario",
        summary = "Se registra un nuevo usuario en el sistema.")
    @ApiResponses(value = {
        @ApiResponse(
                responseCode = "201",
                description = "Usuario registrado correctamente",
                content = @Content(
                        mediaType = "application/json",
                        schema = @Schema(implementation = UserDto.class)
                )
        ),
        @ApiResponse(responseCode = "400", description = ExceptionsUsers.INVALID_USER + " / " + ExceptionsUsers.INVALID_PASSWORD),
        @ApiResponse(responseCode = "409", description = ExceptionsUsers.USER_ALREADY_EXISTS)
    })
    @PostMapping
    public ResponseEntity<UserDto> register(@Valid @RequestBody RegisterUserDto registerUserDto) {
        UserDto createdUser = userService.register(registerUserDto);

        return ResponseEntity.status(HttpStatus.CREATED).body(createdUser);
    }

    @Operation(
        operationId = "loginUser",
        summary = "Login de usuario",
        description = "Autentica a un usuario mediante su nombre de usuario o correo electrónico y contraseña")
    @ApiResponses(value = {
        @ApiResponse(
                responseCode = "200",
                description = "Login correcto",
                content = @Content(
                        mediaType = "application/json",
                        schema = @Schema(implementation = LoginUserResponseDto.class)
                )
        ),
        @ApiResponse(responseCode = "400", description = ExceptionsUsers.USER_INVALID_CREDENTIALS),
        @ApiResponse(responseCode = "401", description = ExceptionsUsers.USER_INVALID_CREDENTIALS)
    })
    @PostMapping("/login")
    public ResponseEntity<LoginUserResponseDto> login(@Valid @RequestBody LoginUserDto loginUserDto) {
        UserDto userDto = userService.login(loginUserDto.getLogin(), loginUserDto.getPassword());
        Long tokenVersion = userService.getTokenVersion(userDto.getId());
        String token = jwtService.generateToken(userDto.getId(), tokenVersion);

        LoginUserResponseDto response = new LoginUserResponseDto(userDto, token);

        return ResponseEntity.ok(response);
    }

    @Operation(
        operationId = "getCurrentUser",
        summary = "Consultar usuario autenticado",
        description = "Obtiene los datos del usuario identificado mediante su token JWT")
    @ApiResponses(value = {
        @ApiResponse(
                responseCode = "200",
                description = "Usuario obtenido correctamente",
                content = @Content(
                mediaType = "application/json",
                schema = @Schema(implementation = UserDto.class)
                )
        ),
        @ApiResponse(responseCode = "401", description = ExceptionsUsers.USER_NOT_AUTHENTICATED),
        @ApiResponse(responseCode = "404", description = ExceptionsUsers.USER_NOT_FOUND)
    })
    @GetMapping("/me")
    public ResponseEntity<UserDto> getCurrentUser() {
        UserDto userDto = UserDto.from(userService.getAuthenticatedUser());

        return ResponseEntity.ok(userDto);
    }

    @Operation(
        operationId = "updateUser",
        summary = "Actualizar usuario",
        description = "Modifica los datos de un usuario")
    @ApiResponses(value = {
        @ApiResponse(
                responseCode = "200",
                description = "Usuario actualizado correctamente",
                content = @Content(
                        mediaType = "application/json",
                        schema = @Schema(implementation = UserDto.class)
                )
        ),
        @ApiResponse(responseCode = "400", description = ExceptionsUsers.INVALID_USER),
        @ApiResponse(responseCode = "401", description = ExceptionsUsers.USER_NOT_AUTHENTICATED),
        @ApiResponse(responseCode = "404", description = ExceptionsUsers.USER_NOT_FOUND),
        @ApiResponse(responseCode = "409", description = ExceptionsUsers.USER_ALREADY_EXISTS)
    })
    @PutMapping("/me")
    public ResponseEntity<UserDto> update(@Valid @RequestBody UpdateUserDto updateUserDto) {
        UserDto updatedUser = userService.update(updateUserDto);

        return ResponseEntity.ok(updatedUser);
    }

    @Operation(
        operationId = "deleteUser",
        summary = "Eliminar usuario",
        description = "Elimina un usuario de la base de datos")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "204", description = "Usuario eliminado correctamente", content = @Content),
        @ApiResponse(responseCode = "401", description = ExceptionsUsers.USER_NOT_AUTHENTICATED),
        @ApiResponse(responseCode = "404", description = ExceptionsUsers.USER_NOT_FOUND)
    })
    @DeleteMapping("/me")
    public ResponseEntity<Void> delete() {
        userService.delete();

        return ResponseEntity.noContent().build();
    }

    @Operation(
        operationId = "changePassword",
        summary = "Cambiar contraseña",
        description = "Modifica la contraseña del usuario autenticado e invalida sus tokens JWT anteriores")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "204", description = "Contraseña modificada correctamente", content = @Content),
        @ApiResponse(responseCode = "400", description = ExceptionsUsers.INVALID_PASSWORD + " / " + ExceptionsUsers.PASSWORDS_DO_NOT_MATCH),
        @ApiResponse(responseCode = "401", description = ExceptionsUsers.USER_NOT_AUTHENTICATED),
        @ApiResponse(responseCode = "404", description = ExceptionsUsers.USER_NOT_FOUND)
    })
    @PatchMapping("/me/pwd")
    public ResponseEntity<Void> patch(@Valid @RequestBody ChangePasswordDto changePwdDto) {
        userService.changePassword(changePwdDto);

        return ResponseEntity.noContent().build();
    }
}
