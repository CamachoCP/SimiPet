package com.simipet.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class DetalleServicioForm {

    @NotNull(message = "Seleccione un diagnóstico.")
    private Long diagnosticoId;

    @NotNull(message = "Seleccione un servicio.")
    private Long servicioId;

    @NotBlank(message = "La indicación es obligatoria.")
    @Size(max = 200, message = "La indicación no puede superar 200 caracteres.")
    private String indicacion;

    @NotBlank(message = "La dosis es obligatoria.")
    @Size(max = 100, message = "La dosis no puede superar 100 caracteres.")
    private String dosis;

    public Long getDiagnosticoId() {
        return diagnosticoId;
    }

    public void setDiagnosticoId(Long diagnosticoId) {
        this.diagnosticoId = diagnosticoId;
    }

    public Long getServicioId() {
        return servicioId;
    }

    public void setServicioId(Long servicioId) {
        this.servicioId = servicioId;
    }

    public String getIndicacion() {
        return indicacion;
    }

    public void setIndicacion(String indicacion) {
        this.indicacion = indicacion;
    }

    public String getDosis() {
        return dosis;
    }

    public void setDosis(String dosis) {
        this.dosis = dosis;
    }
}
