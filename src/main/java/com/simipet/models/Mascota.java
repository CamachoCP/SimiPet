package com.simipet.models;

import com.simipet.util.Fechas;

import java.time.LocalDateTime;

public class Mascota {

    private Long mascotaId;
    private Long clienteId;
    private String clienteNombre;
    private String mascotaNombre;
    private String mascotaEspecie;
    private String mascotaSexo;
    private Integer mascotaEdad;
    private boolean activa;
    private LocalDateTime createdAt;

    public Long getMascotaId() {
        return mascotaId;
    }

    public void setMascotaId(Long mascotaId) {
        this.mascotaId = mascotaId;
    }

    public Long getClienteId() {
        return clienteId;
    }

    public void setClienteId(Long clienteId) {
        this.clienteId = clienteId;
    }

    public String getClienteNombre() {
        return clienteNombre;
    }

    public void setClienteNombre(String clienteNombre) {
        this.clienteNombre = clienteNombre;
    }

    public String getMascotaNombre() {
        return mascotaNombre;
    }

    public void setMascotaNombre(String mascotaNombre) {
        this.mascotaNombre = mascotaNombre;
    }

    public String getMascotaEspecie() {
        return mascotaEspecie;
    }

    public void setMascotaEspecie(String mascotaEspecie) {
        this.mascotaEspecie = mascotaEspecie;
    }

    public String getMascotaSexo() {
        return mascotaSexo;
    }

    public void setMascotaSexo(String mascotaSexo) {
        this.mascotaSexo = mascotaSexo;
    }

    public Integer getMascotaEdad() {
        return mascotaEdad;
    }

    public void setMascotaEdad(Integer mascotaEdad) {
        this.mascotaEdad = mascotaEdad;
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

    public String getSexoDescripcion() {
        return "M".equalsIgnoreCase(mascotaSexo) ? "Macho" : "Hembra";
    }

    public String getFechaRegistroTexto() {
        return Fechas.fechaHora(createdAt);
    }
}
