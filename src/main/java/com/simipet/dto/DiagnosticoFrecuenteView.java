package com.simipet.dto;

import com.simipet.util.Fechas;

import java.time.LocalDate;

public class DiagnosticoFrecuenteView {

    private String diagnostico;
    private Integer totalCasos;
    private LocalDate primerRegistro;
    private LocalDate ultimoRegistro;

    public String getDiagnostico() {
        return diagnostico;
    }

    public void setDiagnostico(String diagnostico) {
        this.diagnostico = diagnostico;
    }

    public Integer getTotalCasos() {
        return totalCasos;
    }

    public void setTotalCasos(Integer totalCasos) {
        this.totalCasos = totalCasos;
    }

    public LocalDate getPrimerRegistro() {
        return primerRegistro;
    }

    public void setPrimerRegistro(LocalDate primerRegistro) {
        this.primerRegistro = primerRegistro;
    }

    public LocalDate getUltimoRegistro() {
        return ultimoRegistro;
    }

    public void setUltimoRegistro(LocalDate ultimoRegistro) {
        this.ultimoRegistro = ultimoRegistro;
    }

    public String getPrimerRegistroTexto() {
        return Fechas.fecha(primerRegistro);
    }

    public String getUltimoRegistroTexto() {
        return Fechas.fecha(ultimoRegistro);
    }
}
