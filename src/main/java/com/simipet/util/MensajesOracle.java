package com.simipet.util;

import java.util.regex.Pattern;

/**
 * Normaliza los mensajes que Oracle devuelve en los parámetros OUT de los
 * procedimientos almacenados. El prefijo ORA-XXXXX no aporta nada al usuario.
 */
public final class MensajesOracle {

    private static final Pattern PREFIJO_ORA = Pattern.compile("^ORA-\\d{5}:\\s*");
    private static final Pattern SALTO_LINEA = Pattern.compile("\\s*\\R\\s*");

    private MensajesOracle() {
    }

    public static String limpiar(String mensaje) {
        if (mensaje == null || mensaje.isBlank()) {
            return "";
        }
        String limpio = PREFIJO_ORA.matcher(mensaje.trim()).replaceFirst("");
        limpio = SALTO_LINEA.matcher(limpio).replaceAll(" ");
        return limpio.trim();
    }

    public static String mensajeFriendly(Throwable error) {
        if (error == null) {
            return "Ocurrió un error inesperado.";
        }
        Throwable causa = error;
        while (causa.getCause() != null && causa.getCause() != causa) {
            causa = causa.getCause();
        }
        String texto = causa.getMessage() == null ? "" : causa.getMessage();
        if (texto.contains("ORA-00001")) {
            return "Ya existe un registro con ese correo, teléfono o nombre de servicio. "
                    + "Verifique los datos e intente nuevamente.";
        }
        if (texto.contains("ORA-02291") || texto.contains("ORA-02292")) {
            return "La operación no se pudo completar porque hay información relacionada que lo impide. "
                    + "Verifique los datos relacionados e intente nuevamente.";
        }
        if (texto.contains("ORA-12899") || texto.contains("ORA-01438")) {
            return "Uno de los datos es demasiado largo. Revise la información e intente nuevamente.";
        }
        if (texto.contains("ORA-01017") || texto.contains("ORA-01005") || texto.contains("ORA-12541")
                || texto.contains("ORA-12514") || texto.contains("ORA-12505")
                || texto.contains("Connection refused") || texto.contains("Communications link failure")
                || texto.contains("Network Adapter") || texto.contains("Listener refused")
                || texto.contains("IO Error") || texto.contains("SQLException")) {
            return "No fue posible conectarse con el servicio de información. Intente nuevamente en unos minutos; "
                    + "si el problema continúa, comuníquese con el administrador del sistema.";
        }
        if (texto.contains("ORA-")) {
            return "No se pudo completar la operación solicitada. Verifique los datos e intente nuevamente.";
        }
        return "Ocurrió un error al procesar la información. Intente nuevamente.";
    }
}
