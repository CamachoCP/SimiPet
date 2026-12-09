package com.simipet.models;

import com.simipet.util.Fechas;

import java.time.LocalDateTime;

public class Cliente {

    private Long clienteId;
    private String clienteNombre;
    private String clienteApellidoP;
    private String clienteApellidoM;
    private String clienteTelefono;
    private String clienteDireccion;
    private String clienteCorreo;
    private boolean activa;
    private LocalDateTime createdAt;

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

    public String getClienteApellidoP() {
        return clienteApellidoP;
    }

    public void setClienteApellidoP(String clienteApellidoP) {
        this.clienteApellidoP = clienteApellidoP;
    }

    public String getClienteApellidoM() {
        return clienteApellidoM;
    }

    public void setClienteApellidoM(String clienteApellidoM) {
        this.clienteApellidoM = clienteApellidoM;
    }

    public String getClienteTelefono() {
        return clienteTelefono;
    }

    public void setClienteTelefono(String clienteTelefono) {
        this.clienteTelefono = clienteTelefono;
    }

    public String getClienteDireccion() {
        return clienteDireccion;
    }

    public void setClienteDireccion(String clienteDireccion) {
        this.clienteDireccion = clienteDireccion;
    }

    public String getClienteCorreo() {
        return clienteCorreo;
    }

    public void setClienteCorreo(String clienteCorreo) {
        this.clienteCorreo = clienteCorreo;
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
        String segundo = clienteApellidoM == null || clienteApellidoM.isBlank() ? "" : " " + clienteApellidoM;
        return clienteNombre + " " + clienteApellidoP + segundo;
    }

    public String getFechaRegistroTexto() {
        return Fechas.fechaHora(createdAt);
    }
}
