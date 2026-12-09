package com.simipet.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * Alta de una mascota junto con su cliente en una sola operación. Se apoya en
 * SP_REGISTRAR_CLIENTE_MASCOTA, que reconoce al cliente existente por correo o
 * teléfono. No es un módulo adicional: es una variante del alta de mascotas.
 */
public class MascotaNuevaForm {

    @NotBlank(message = "El nombre del cliente es obligatorio.")
    @Size(max = 50, message = "El nombre no puede superar 50 caracteres.")
    private String clienteNombre;

    @NotBlank(message = "El apellido paterno es obligatorio.")
    @Size(max = 50, message = "El apellido paterno no puede superar 50 caracteres.")
    private String clienteApellidoP;

    @Size(max = 50, message = "El apellido materno no puede superar 50 caracteres.")
    private String clienteApellidoM;

    @NotBlank(message = "El teléfono del cliente es obligatorio.")
    @Pattern(regexp = "^\\d{10,15}$", message = "El teléfono debe contener entre 10 y 15 dígitos.")
    private String clienteTelefono;

    @NotBlank(message = "La dirección del cliente es obligatoria.")
    @Size(max = 120, message = "La dirección no puede superar 120 caracteres.")
    private String clienteDireccion;

    @NotBlank(message = "El correo del cliente es obligatorio.")
    @Email(message = "El correo del cliente no tiene un formato válido.")
    @Size(max = 100, message = "El correo no puede superar 100 caracteres.")
    private String clienteCorreo;

    @NotBlank(message = "El nombre de la mascota es obligatorio.")
    @Size(max = 50, message = "El nombre de la mascota no puede superar 50 caracteres.")
    private String mascotaNombre;

    @NotBlank(message = "La especie es obligatoria.")
    @Size(max = 30, message = "La especie no puede superar 30 caracteres.")
    private String mascotaEspecie;

    @NotBlank(message = "Seleccione el sexo de la mascota.")
    @Pattern(regexp = "M|H", message = "El sexo debe ser M (Macho) o H (Hembra).")
    private String mascotaSexo;

    @NotNull(message = "La edad de la mascota es obligatoria.")
    @Min(value = 0, message = "La edad no puede ser negativa.")
    @Max(value = 999, message = "La edad excede el máximo permitido.")
    private Integer mascotaEdad;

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
}
