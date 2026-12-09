package com.simipet.services;

import com.simipet.dto.ClienteForm;
import com.simipet.dto.Opcion;
import com.simipet.exception.BusinessException;
import com.simipet.models.Cliente;
import com.simipet.repositories.ClienteRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ClienteService {

    private final ClienteRepository clienteRepository;

    public ClienteService(ClienteRepository clienteRepository) {
        this.clienteRepository = clienteRepository;
    }

    public List<Cliente> listar(String q, String estado) {
        return clienteRepository.listar(q, estado);
    }

    public List<Cliente> listarActivos() {
        return clienteRepository.listarActivos();
    }

    public Cliente buscar(Long id) {
        Cliente cliente = clienteRepository.buscarPorId(id);
        if (cliente == null) {
            throw new BusinessException("El cliente solicitado no existe.");
        }
        return cliente;
    }

    public void crear(ClienteForm form) {
        validarDuplicados(form, null);
        clienteRepository.insertar(form);
    }

    public void actualizar(Long id, ClienteForm form) {
        buscar(id);
        validarDuplicados(form, id);
        clienteRepository.actualizar(id, form);
    }

    public void cambiarEstado(Long id, boolean activo) {
        buscar(id);
        clienteRepository.cambiarEstado(id, activo);
    }

    public long contarActivos() {
        return clienteRepository.contarActivos();
    }

    public List<Opcion> opcionesActivos() {
        return clienteRepository.opcionesActivos();
    }

    private void validarDuplicados(ClienteForm form, Long excluirId) {
        if (clienteRepository.existeCorreo(form.getCorreo(), excluirId)) {
            throw new BusinessException("Ya existe un cliente registrado con ese correo electronico.");
        }
        if (clienteRepository.existeTelefono(form.getTelefono(), excluirId)) {
            throw new BusinessException("Ya existe un cliente registrado con ese telefono.");
        }
    }
}
