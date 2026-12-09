package com.simipet.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public class MascotaForm {

    private Long mascotaId;

    @NotNull(message = "Seleccione un cliente.")
    private Long clienteId;

    @NotBlank(message = "El nombre de la mascota es obligatorio.")
    @Size(max = 50, message = "El nombre no puede superar 50 caracteres.")
    private String mascotaNombre;

    @NotBlank(message = "La especie es obligatoria.")
    @Size(max = 30, message = "La especie no puede superar 30 caracteres.")
    private String mascotaEspecie;

    @NotBlank(message = "Seleccione el sexo.")
    @Pattern(regexp = "M|H", message = "El sexo debe ser M (Macho) o H (Hembra).")
    private String mascotaSexo;

    @NotNull(message = "La edad es obligatoria.")
    @Min(value = 0, message = "La edad no puede ser negativa.")
    @Max(value = 999, message = "La edad excede el máximo permitido.")
    private Integer mascotaEdad;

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
