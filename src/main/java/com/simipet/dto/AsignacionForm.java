package com.simipet.dto;

import jakarta.validation.constraints.NotNull;

public class AsignacionForm {

    @NotNull(message = "La cita es obligatoria.")
    private Long citaId;

    @NotNull(message = "Seleccione un miembro del personal.")
    private Long personalId;

    public Long getCitaId() {
        return citaId;
    }

    public void setCitaId(Long citaId) {
        this.citaId = citaId;
    }

    public Long getPersonalId() {
        return personalId;
    }

    public void setPersonalId(Long personalId) {
        this.personalId = personalId;
    }
}
