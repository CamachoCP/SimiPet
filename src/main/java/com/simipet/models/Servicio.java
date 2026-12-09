package com.simipet.models;

import com.simipet.util.Fechas;

import java.time.LocalDateTime;

public class Servicio {

    private Long servicioId;
    private String servicioNombre;
    private boolean activa;
    private LocalDateTime createdAt;

    public Long getServicioId() {
        return servicioId;
    }

    public void setServicioId(Long servicioId) {
        this.servicioId = servicioId;
    }

    public String getServicioNombre() {
        return servicioNombre;
    }

    public void setServicioNombre(String servicioNombre) {
        this.servicioNombre = servicioNombre;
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

    public String getFechaRegistroTexto() {
        return Fechas.fechaHora(createdAt);
    }
}
