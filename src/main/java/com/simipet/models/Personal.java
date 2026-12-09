package com.simipet.models;

import com.simipet.util.Fechas;

import java.time.LocalDateTime;

public class Personal {

    private Long personalId;
    private String personalNombre;
    private String personalApellidoP;
    private String personalApellidoM;
    private String personalCargo;
    private String personalTelefono;
    private String personalCorreo;
    private boolean activa;
    private LocalDateTime createdAt;

    public Long getPersonalId() {
        return personalId;
    }

    public void setPersonalId(Long personalId) {
        this.personalId = personalId;
    }

    public String getPersonalNombre() {
        return personalNombre;
    }

    public void setPersonalNombre(String personalNombre) {
        this.personalNombre = personalNombre;
    }

    public String getPersonalApellidoP() {
        return personalApellidoP;
    }

    public void setPersonalApellidoP(String personalApellidoP) {
        this.personalApellidoP = personalApellidoP;
    }

    public String getPersonalApellidoM() {
        return personalApellidoM;
    }

    public void setPersonalApellidoM(String personalApellidoM) {
        this.personalApellidoM = personalApellidoM;
    }

    public String getPersonalCargo() {
        return personalCargo;
    }

    public void setPersonalCargo(String personalCargo) {
        this.personalCargo = personalCargo;
    }

    public String getPersonalTelefono() {
        return personalTelefono;
    }

    public void setPersonalTelefono(String personalTelefono) {
        this.personalTelefono = personalTelefono;
    }

    public String getPersonalCorreo() {
        return personalCorreo;
    }

    public void setPersonalCorreo(String personalCorreo) {
        this.personalCorreo = personalCorreo;
    }

    public boolean isActiva() {
        return activa;
    }

    public void setActiva(boolean activa) {
        this.activa = activa;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public String getNombreCompleto() {
        String segundo = personalApellidoM == null || personalApellidoM.isBlank() ? "" : " " + personalApellidoM;
        return personalNombre + " " + personalApellidoP + segundo;
    }

    public String getFechaRegistroTexto() {
        return Fechas.fechaHora(createdAt);
    }
}
