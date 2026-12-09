package com.simipet.services;

import com.simipet.dto.Opcion;
import com.simipet.dto.PersonalForm;
import com.simipet.exception.BusinessException;
import com.simipet.models.Personal;
import com.simipet.repositories.PersonalRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
public class PersonalService {

    private final PersonalRepository personalRepository;

    public PersonalService(PersonalRepository personalRepository) {
        this.personalRepository = personalRepository;
    }

    public List<Personal> listar(String q, String cargo, String estado) {
        return personalRepository.listar(q, cargo, estado);
    }

    public Personal buscar(Long id) {
        Personal personal = personalRepository.buscarPorId(id);
        if (personal == null) {
            throw new BusinessException("El miembro del personal solicitado no existe.");
        }
        return personal;
    }

    public void crear(PersonalForm form) {
        validarDuplicados(form, null);
        personalRepository.insertar(form);
    }

    public void actualizar(Long id, PersonalForm form) {
        buscar(id);
        validarDuplicados(form, id);
        personalRepository.actualizar(id, form);
    }

    public void cambiarEstado(Long id, boolean activo) {
        buscar(id);
        personalRepository.cambiarEstado(id, activo);
    }

    public long contarActivos() {
        return personalRepository.contarActivos();
    }

    public List<Opcion> opcionesActivas() {
        return personalRepository.opcionesActivas();
    }

    public List<Opcion> disponibles(LocalDate fecha, String hora, String cargo, Long excluirCitaId) {
        return personalRepository.disponibles(fecha, hora, cargo, excluirCitaId);
    }

    private void validarDuplicados(PersonalForm form, Long excluirId) {
        if (personalRepository.existeCorreo(form.getCorreo(), excluirId)) {
            throw new BusinessException("Ya existe un miembro del personal con ese correo electronico.");
        }
        if (personalRepository.existeTelefono(form.getTelefono(), excluirId)) {
            throw new BusinessException("Ya existe un miembro del personal con ese telefono.");
        }
    }
}
