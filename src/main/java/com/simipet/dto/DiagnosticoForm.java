package com.simipet.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class DiagnosticoForm {

    @NotNull(message = "Seleccione una cita.")
    private Long citaId;

    @NotBlank(message = "La descripción del diagnóstico es obligatoria.")
    @Size(max = 250, message = "La descripción no puede superar 250 caracteres.")
    private String descripcion;

    public Long getCitaId() {
        return citaId;
    }

    public void setCitaId(Long citaId) {
        this.citaId = citaId;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }
}
