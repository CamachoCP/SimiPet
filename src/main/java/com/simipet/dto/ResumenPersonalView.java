package com.simipet.dto;

public class ResumenPersonalView {

    private Long idPersonal;
    private String nombrePersonal;
    private String cargo;
    private String telefono;
    private String correo;
    private Integer totalCitasAsignadas;
    private Integer citasCompletadas;
    private Integer citasPendientes;

    public Long getIdPersonal() {
        return idPersonal;
    }

    public void setIdPersonal(Long idPersonal) {
        this.idPersonal = idPersonal;
    }

    public String getNombrePersonal() {
        return nombrePersonal;
    }

    public void setNombrePersonal(String nombrePersonal) {
        this.nombrePersonal = nombrePersonal;
    }

    public String getCargo() {
        return cargo;
    }

    public void setCargo(String cargo) {
        this.cargo = cargo;
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        this.telefono = telefono;
    }

    public String getCorreo() {
        return correo;
    }

    public void setCorreo(String correo) {
        this.correo = correo;
    }

    public Integer getTotalCitasAsignadas() {
        return totalCitasAsignadas;
    }

    public void setTotalCitasAsignadas(Integer totalCitasAsignadas) {
        this.totalCitasAsignadas = totalCitasAsignadas;
    }

    public Integer getCitasCompletadas() {
        return citasCompletadas;
    }

    public void setCitasCompletadas(Integer citasCompletadas) {
        this.citasCompletadas = citasCompletadas;
    }

    public Integer getCitasPendientes() {
        return citasPendientes;
    }

    public void setCitasPendientes(Integer citasPendientes) {
        this.citasPendientes = citasPendientes;
    }
}
