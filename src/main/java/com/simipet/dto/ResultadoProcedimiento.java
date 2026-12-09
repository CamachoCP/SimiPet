package com.simipet.dto;

public class ResultadoProcedimiento {

    private final boolean exito;
    private final String mensaje;
    private Long clienteId;
    private Long mascotaId;
    private Long citaId;
    private Long diagnosticoId;

    private ResultadoProcedimiento(boolean exito, String mensaje) {
        this.exito = exito;
        this.mensaje = mensaje;
    }

    public static ResultadoProcedimiento exito(String mensaje) {
        return new ResultadoProcedimiento(true, mensaje);
    }

    public static ResultadoProcedimiento error(String mensaje) {
        return new ResultadoProcedimiento(false, mensaje);
    }

    public boolean isExito() {
        return exito;
    }

    public String getMensaje() {
        return mensaje;
    }

    public Long getClienteId() {
        return clienteId;
    }

    public ResultadoProcedimiento conClienteId(Long clienteId) {
        this.clienteId = clienteId;
        return this;
    }

    public Long getMascotaId() {
        return mascotaId;
    }

    public ResultadoProcedimiento conMascotaId(Long mascotaId) {
        this.mascotaId = mascotaId;
        return this;
    }

    public Long getCitaId() {
        return citaId;
    }

    public ResultadoProcedimiento conCitaId(Long citaId) {
        this.citaId = citaId;
        return this;
    }

    public Long getDiagnosticoId() {
        return diagnosticoId;
    }

    public ResultadoProcedimiento conDiagnosticoId(Long diagnosticoId) {
        this.diagnosticoId = diagnosticoId;
        return this;
    }
}
