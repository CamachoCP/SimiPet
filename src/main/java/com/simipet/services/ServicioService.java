package com.simipet.services;

import com.simipet.dto.Opcion;
import com.simipet.dto.ServicioForm;
import com.simipet.exception.BusinessException;
import com.simipet.models.Servicio;
import com.simipet.repositories.ServicioRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ServicioService {

    private final ServicioRepository servicioRepository;

    public ServicioService(ServicioRepository servicioRepository) {
        this.servicioRepository = servicioRepository;
    }

    public List<Servicio> listar(String q, String estado) {
        return servicioRepository.listar(q, estado);
    }

    public Servicio buscar(Long id) {
        Servicio servicio = servicioRepository.buscarPorId(id);
        if (servicio == null) {
            throw new BusinessException("El servicio solicitado no existe.");
        }
        return servicio;
    }

    public void crear(ServicioForm form) {
        if (servicioRepository.existeNombre(form.getNombre(), null)) {
            throw new BusinessException("Ya existe un servicio registrado con ese nombre.");
        }
        servicioRepository.insertar(form);
    }

    public void actualizar(Long id, ServicioForm form) {
        buscar(id);
        if (servicioRepository.existeNombre(form.getNombre(), id)) {
            throw new BusinessException("Ya existe otro servicio registrado con ese nombre.");
        }
        servicioRepository.actualizar(id, form);
    }

    public void cambiarEstado(Long id, boolean activo) {
        buscar(id);
        servicioRepository.cambiarEstado(id, activo);
    }

    public long contarActivos() {
        return servicioRepository.contarActivos();
    }

    public List<Opcion> opcionesActivas() {
        return servicioRepository.opcionesActivas();
    }
}
