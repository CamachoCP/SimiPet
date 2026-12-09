package com.simipet.config;

import com.simipet.exception.BusinessException;
import com.simipet.util.Fechas;
import com.simipet.util.MensajesOracle;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataAccessException;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

import java.time.LocalDate;

@ControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(DataAccessException.class)
    public String manejarDataAccess(DataAccessException ex, Model model, HttpServletRequest request) {
        log.error("Error de base de datos en {} {}", request.getMethod(), request.getRequestURI(), ex);
        model.addAttribute("pageTitle", "Servicio no disponible");
        model.addAttribute("pageSubtitle", "No fue posible obtener la información en este momento");
        model.addAttribute("mensaje", MensajesOracle.mensajeFriendly(ex));
        agregarDatosComunes(model);
        return "error/base-datos";
    }

    @ExceptionHandler(BusinessException.class)
    public String manejarNegocio(BusinessException ex, Model model, HttpServletRequest request) {
        log.warn("Operación rechazada en {} {}: {}", request.getMethod(), request.getRequestURI(), ex.getMessage());
        model.addAttribute("pageTitle", "Operación no completada");
        model.addAttribute("pageSubtitle", "No se pudo completar la operación solicitada");
        model.addAttribute("mensaje", ex.getMessage());
        agregarDatosComunes(model);
        return "error/operacion";
    }

    @ExceptionHandler(Exception.class)
    public String manejarGeneral(Exception ex, Model model, HttpServletRequest request) {
        log.error("Error inesperado en {} {}", request.getMethod(), request.getRequestURI(), ex);
        model.addAttribute("pageTitle", "Error inesperado");
        model.addAttribute("pageSubtitle", "La aplicación no pudo completar la solicitud");
        model.addAttribute("mensaje", MensajesOracle.mensajeFriendly(ex));
        agregarDatosComunes(model);
        return "error/general";
    }

    /**
     * Las vistas devueltas desde un @ExceptionHandler no reciben los @ModelAttribute
     * del GlobalModelAdvice, por lo que la barra superior y el pie quedarían vacíos.
     */
    private void agregarDatosComunes(Model model) {
        LocalDate hoy = LocalDate.now();
        model.addAttribute("fechaActual", Fechas.fechaLarga(hoy));
        model.addAttribute("anioActual", hoy.getYear());
    }
}
