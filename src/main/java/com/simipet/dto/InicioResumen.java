package com.simipet.dto;

/**
 * Contadores que alimentan las tarjetas del modulo Inicio.
 */
public class InicioResumen {

    private long clientesActivos;
    private long mascotasActivas;
    private long personalActivo;
    private long citasPendientes;
    private long citasCompletadas;
    private long citasSinPersonal;
    private long serviciosActivos;
    private long diagnosticosRegistrados;

    public long getClientesActivos() {
        return clientesActivos;
    }

    public void setClientesActivos(long clientesActivos) {
        this.clientesActivos = clientesActivos;
    }

    public long getMascotasActivas() {
        return mascotasActivas;
    }

    public void setMascotasActivas(long mascotasActivas) {
        this.mascotasActivas = mascotasActivas;
    }

    public long getPersonalActivo() {
        return personalActivo;
    }

    public void setPersonalActivo(long personalActivo) {
        this.personalActivo = personalActivo;
    }

    public long getCitasPendientes() {
        return citasPendientes;
    }

    public void setCitasPendientes(long citasPendientes) {
        this.citasPendientes = citasPendientes;
    }

    public long getCitasCompletadas() {
        return citasCompletadas;
    }

    public void setCitasCompletadas(long citasCompletadas) {
        this.citasCompletadas = citasCompletadas;
    }

    public long getCitasSinPersonal() {
        return citasSinPersonal;
    }

    public void setCitasSinPersonal(long citasSinPersonal) {
        this.citasSinPersonal = citasSinPersonal;
    }

    public long getServiciosActivos() {
        return serviciosActivos;
    }

    public void setServiciosActivos(long serviciosActivos) {
        this.serviciosActivos = serviciosActivos;
    }

    public long getDiagnosticosRegistrados() {
        return diagnosticosRegistrados;
    }

    public void setDiagnosticosRegistrados(long diagnosticosRegistrados) {
        this.diagnosticosRegistrados = diagnosticosRegistrados;
    }
}
