package com.simipet.util;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

public final class Fechas {

    public static final DateTimeFormatter FORMATO_FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    public static final DateTimeFormatter FORMATO_FECHA_HORA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
    public static final DateTimeFormatter FORMATO_FECHA_LARGA = DateTimeFormatter
            .ofPattern("EEEE d 'de' MMMM 'de' yyyy", new Locale("es", "ES"));

    private Fechas() {
    }

    public static String fecha(LocalDate valor) {
        return valor == null ? "—" : valor.format(FORMATO_FECHA);
    }

    public static String fechaHora(LocalDateTime valor) {
        return valor == null ? "—" : valor.format(FORMATO_FECHA_HORA);
    }

    public static String fechaLarga(LocalDate valor) {
        if (valor == null) {
            return "—";
        }
        String texto = valor.format(FORMATO_FECHA_LARGA);
        return Character.toUpperCase(texto.charAt(0)) + texto.substring(1);
    }
}
