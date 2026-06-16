package com.retoback.api.util;

/**
 * Clase con constantes y mensajes comunes de la aplicación.
 */
public final class AppConstants {

    private AppConstants() {
        // Clase de utilidad
    }

    // Mensajes de error generales
    public static final String CLIENT_NOT_FOUND = "Cliente no encontrado";
    public static final String ACCOUNT_NOT_FOUND = "Cuenta no encontrada";
    public static final String MOVEMENT_NOT_FOUND = "Movimiento no encontrado";
    public static final String INVALID_DATE_RANGE = "El rango de fechas es invalido";
    public static final String INSUFFICIENT_BALANCE = "Saldo no disponible";
    public static final String MOVEMENT_MODIFICATION_NOT_ALLOWED = "No se permite modificar movimientos para mantener trazabilidad";

    // Mensajes de validación de unicidad
    public static final String IDENTIFICATION_ALREADY_EXISTS = "El número de cédula %s ya está registrado en el sistema. Por favor, verifique la información e intente con una cédula única.";
    public static final String ACCOUNT_NUMBER_ALREADY_EXISTS = "El numero de cuenta ya existe";

    // Formatos
    public static final String DATE_FORMAT_REPORT = "d/M/yyyy";

    // Descripciones de tipos
    public static final String ACCOUNT_TYPE_CHECKING = "Corriente";
    public static final String ACCOUNT_TYPE_SAVINGS = "Ahorros";
}

