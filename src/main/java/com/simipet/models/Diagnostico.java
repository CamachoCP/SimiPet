package com.simipet.models;

import com.simipet.util.Fechas;

import java.time.LocalDate;

public class Diagnostico {

    private Long diagnosticoId;
    private Long citaId;
    private LocalDate diagnosticoFecha;
    private String diagnosticoDescripcion;
    private String mascotaNombre;
    private String clienteNombre;
    private String estadoCita;
    private boolean activa;

    public Long getDiagnosticoId() {
        return diagnosticoId;
    }

    public void setDiagnosticoId(Long diagnosticoId) {
        this.diagnosticoId = diagnosticoId;
    }

    public Long getCitaId() {
        return citaId;
    }

    public void setCitaId(Long citaId) {
        this.citaId = citaId;
    }

    public LocalDate getDiagnosticoFecha() {
        return diagnosticoFecha;
    }

    public void setDiagnosticoFecha(LocalDate diagnosticoFecha) {
        this.diagnosticoFecha = diagnosticoFecha;
    }

    public String getDiagnosticoDescripcion() {
        return diagnosticoDescripcion;
    }

    public void setDiagnosticoDescripcion(String diagnosticoDescripcion) {
        this.diagnosticoDescripcion = diagnosticoDescripcion;
    }

    public String getMascotaNombre() {
        return mascotaNombre;
    }

    public void setMascotaNombre(String mascotaNombre) {
        this.mascotaNombre = mascotaNombre;
    }

    public String getClienteNombre() {
        return clienteNombre;
    }

    public void setClienteNombre(String clienteNombre) {
        this.clienteNombre = clienteNombre;
    }

    public String getEstadoCita() {
        return estadoCita;
    }

    public void setEstadoCita(String estadoCita) {
        this.estadoCita = estadoCita;
    }

    public boolean isActiva() {
        return activa;
    }

    public void setActiva(boolean activa) {
        this.activa = activa;
    }

    public String getFechaTexto() {
        return Fechas.fecha(diagnosticoFecha);
    }
}
