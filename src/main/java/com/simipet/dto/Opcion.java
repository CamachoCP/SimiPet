package com.simipet.dto;

public class Opcion {

    private Long id;
    private String texto;
    private String detalle;
    private String grupo;

    public Opcion() {
    }

    public Opcion(Long id, String texto) {
        this.id = id;
        this.texto = texto;
    }

    public Opcion(Long id, String texto, String detalle) {
        this.id = id;
        this.texto = texto;
        this.detalle = detalle;
    }

    public Opcion(Long id, String texto, String detalle, String grupo) {
        this.id = id;
        this.texto = texto;
        this.detalle = detalle;
        this.grupo = grupo;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTexto() {
        return texto;
    }

    public void setTexto(String texto) {
        this.texto = texto;
    }

    public String getDetalle() {
        return detalle;
    }

    public void setDetalle(String detalle) {
        this.detalle = detalle;
    }

    public String getGrupo() {
        return grupo;
    }

    public void setGrupo(String grupo) {
        this.grupo = grupo;
    }
}
