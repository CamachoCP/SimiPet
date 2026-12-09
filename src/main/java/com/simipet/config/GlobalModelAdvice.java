package com.simipet.config;

import com.simipet.util.Fechas;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

import java.time.LocalDate;

@ControllerAdvice
public class GlobalModelAdvice {

    @ModelAttribute("fechaActual")
    public String fechaActual() {
        return Fechas.fechaLarga(LocalDate.now());
    }

    @ModelAttribute("anioActual")
    public int anioActual() {
        return LocalDate.now().getYear();
    }
}
