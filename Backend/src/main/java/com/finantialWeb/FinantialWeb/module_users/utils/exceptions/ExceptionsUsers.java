package com.finantialWeb.FinantialWeb.module_users.utils.exceptions;

public class ExceptionsUsers {

    private ExceptionsUsers() {
        // Prevent class instantiation
    }

    //Constants for db entity fields
    public static final String USER_NOT_FOUND = "Usuario no encontrado con ID: ";
    public static final String USER_INVALID_CREDENTIALS = "Credenciales incorrectas";
    public static final String USER_ALREADY_EXISTS = "El nombre de usuario o el correo electrónico ya existen";
    public static final String USER_NOT_AUTHENTICATED = "Usuario no autenticado";
    public static final String INVALID_PASSWORD = "Contraseña no válida";
    public static final String PASSWORDS_DO_NOT_MATCH = "Las contraseñas no coinciden";
    public static final String INVALID_USER = "Datos de usuario no válidos";
}
