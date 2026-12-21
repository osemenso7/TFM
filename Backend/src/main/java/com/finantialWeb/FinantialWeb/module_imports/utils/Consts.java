package com.finantialWeb.FinantialWeb.module_imports.utils;

import java.math.BigDecimal;

public class Consts {

    private Consts() {
        // Prevent class instantiation.
    }

    //Constants for db entity fields
    public static final String FILENAME = "filename";
    public static final String BANK = "bank";
    public static final String USERID = "user_id";
    public static final String IMPORTEDAT = "imported_at";
    public static final String CONCEPT = "concept";
    public static final String DATE = "date";
    public static final String AMOUNT = "amount";
    public static final String IMPORTID = "import_id";
    public static final String CATEGORYID = "category_id";
    public static final String CLASSIFICATION_SOURCE = "classification_source";

    public static final String TRANSACTIONID = "transaction_id";
    public static final String PREVIOUS_CATEGORY_ID = "previous_category_id";
    public static final String PREVIOUS_CLASSIFICATION_SOURCE = "previous_classification_source";

    public static final String UNCATEGORIZED = "Sin categorizar";
    public static final int MAX_TRANSACTIONS = 10000;
    public static final int MAX_STRING_LENGTH = 255;
    public static final BigDecimal MAX_AMOUNT = new BigDecimal("9999999999.99");

    public static final String CLASSIFICATION_WARNING = "No se ha podido realizar la clasificación mediante Machine Learning. Los movimientos se han importado correctamente y se han conservado las categorías asignadas mediante reglas personalizadas.";
}
