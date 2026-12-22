package com.finantialWeb.FinantialWeb.module_categories.utils.exceptions;

public class ExceptionsCategories {

    private ExceptionsCategories() {
        // Prevent class instantiation
    }
    
    public static final String INVALID_CATEGORY ="Categoría no válida";
    public static final String CATEGORY_NOT_FOUND ="Categoría no encontrada";
    public static final String CATEGORY_ALREADY_EXISTS = "La categoría ya existe";
    public static final String INVALID_TARGET_CATEGORY = "No se puede utilizar Sin categorizar como destino de una regla";
}
