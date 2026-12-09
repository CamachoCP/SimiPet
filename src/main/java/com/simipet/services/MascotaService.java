package com.simipet.services;

import com.simipet.dto.MascotaForm;
import com.simipet.dto.MascotaNuevaForm;
import com.simipet.dto.Opcion;
import com.simipet.dto.ResultadoProcedimiento;
import com.simipet.exception.BusinessException;
import com.simipet.models.Cliente;
import com.simipet.models.Mascota;
import com.simipet.repositories.ClienteRepository;
import com.simipet.repositories.MascotaRepository;
import com.simipet.repositories.OracleProcedures;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class MascotaService {

    private final MascotaRepository mascotaRepository;
    private final ClienteRepository clienteRepository;
    private final OracleProcedures procedures;

    public MascotaService(MascotaRepository mascotaRepository, ClienteRepository clienteRepository,
                          OracleProcedures procedures) {
        this.mascotaRepository = mascotaRepository;
        this.clienteRepository = clienteRepository;
        this.procedures = procedures;
    }

    public List<Mascota> listar(String q, Long clienteId, String estado) {
        return mascotaRepository.listar(q, clienteId, estado);
    }

    public List<Mascota> listarPorCliente(Long clienteId) {
        return mascotaRepository.listarPorCliente(clienteId);
    }

    public Mascota buscar(Long id) {
        Mascota mascota = mascotaRepository.buscarPorId(id);
        if (mascota == null) {
            throw new BusinessException("La mascota solicitada no existe.");
        }
        return mascota;
    }

    public void crear(MascotaForm form) {
        validarCliente(form.getClienteId());
        if (mascotaRepository.existeDuplicada(form.getClienteId(), form.getMascotaNombre(),
                form.getMascotaEspecie(), null)) {
            throw new BusinessException("Ese cliente ya tiene una mascota activa con el mismo nombre y especie.");
        }
        mascotaRepository.insertar(form);
    }

    public void actualizar(Long id, MascotaForm form) {
        buscar(id);
        validarCliente(form.getClienteId());
        if (mascotaRepository.existeDuplicada(form.getClienteId(), form.getMascotaNombre(),
                form.getMascotaEspecie(), id)) {
            throw new BusinessException("Ese cliente ya tiene otra mascota activa con el mismo nombre y especie.");
        }
        mascotaRepository.actualizar(id, form);
    }

    public void cambiarEstado(Long id, boolean activo) {
        buscar(id);
        mascotaRepository.cambiarEstado(id, activo);
    }

    public ResultadoProcedimiento registrarConCliente(MascotaNuevaForm form) {
        ResultadoProcedimiento resultado = procedures.registrarClienteMascota(form);
        if (!resultado.isExito()) {
            throw new BusinessException(resultado.getMensaje());
        }
        return resultado;
    }

    public long contarActivas() {
        return mascotaRepository.contarActivas();
    }

    public List<Opcion> opcionesActivas() {
        return mascotaRepository.opcionesActivas();
    }

    private void validarCliente(Long clienteId) {
        Cliente cliente = clienteRepository.buscarPorId(clienteId);
        if (cliente == null) {
            throw new BusinessException("El cliente seleccionado no existe.");
        }
        if (!cliente.isActiva()) {
            throw new BusinessException("El cliente seleccionado esta inactivo. Reactívelo antes de registrar mascotas.");
        }
    }
}
