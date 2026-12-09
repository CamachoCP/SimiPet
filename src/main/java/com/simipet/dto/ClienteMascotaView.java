package com.simipet.dto;

import com.simipet.util.Fechas;

import java.time.LocalDateTime;

public class ClienteMascotaView {

    private Long idCliente;
    private String nombreCompleto;
    private String telefono;
    private String direccion;
    private String correo;
    private LocalDateTime fechaRegistro;
    private Integer totalMascotas;

    public Long getIdCliente() {
        return idCliente;
    }

    public void setIdCliente(Long idCliente) {
        this.idCliente = idCliente;
    }

    public String getNombreCompleto() {
        return nombreCompleto;
    }

    public void setNombreCompleto(String nombreCompleto) {
        this.nombreCompleto = nombreCompleto;
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        this.telefono = telefono;
    }

    public String getDireccion() {
        return direccion;
    }

    public void setDireccion(String direccion) {
        this.direccion = direccion;
    }

    public String getCorreo() {
        return correo;
    }

    public void setCorreo(String correo) {
        this.correo = correo;
    }

    public LocalDateTime getFechaRegistro() {
        return fechaRegistro;
    }

    public void setFechaRegistro(LocalDateTime fechaRegistro) {
        this.fechaRegistro = fechaRegistro;
    }

    public Integer getTotalMascotas() {
        return totalMascotas;
    }

    public void setTotalMascotas(Integer totalMascotas) {
        this.totalMascotas = totalMascotas;
    }

    public String getFechaRegistroTexto() {
        return Fechas.fechaHora(fechaRegistro);
    }
}
