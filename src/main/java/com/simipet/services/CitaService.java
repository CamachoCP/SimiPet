package com.simipet.services;

import com.simipet.dto.CitaEdicionForm;
import com.simipet.dto.CitaForm;
import com.simipet.dto.CitaListadoView;
import com.simipet.dto.Opcion;
import com.simipet.dto.ResultadoProcedimiento;
import com.simipet.exception.BusinessException;
import com.simipet.models.Cita;
import com.simipet.models.Personal;
import com.simipet.repositories.CitaRepository;
import com.simipet.repositories.OracleProcedures;
import com.simipet.repositories.PersonalRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
public class CitaService {

    private final CitaRepository citaRepository;
    private final PersonalRepository personalRepository;
    private final OracleProcedures procedures;

    public CitaService(CitaRepository citaRepository, PersonalRepository personalRepository,
                       OracleProcedures procedures) {
        this.citaRepository = citaRepository;
        this.personalRepository = personalRepository;
        this.procedures = procedures;
    }

    public List<CitaListadoView> listar(String estado, LocalDate fecha, String q, boolean soloSinPersonal) {
        return citaRepository.listar(estado, fecha, q, soloSinPersonal);
    }

    public List<CitaListadoView> listarPendientes(String filtro) {
        return citaRepository.listarPendientes(filtro);
    }

    public List<CitaListadoView> listarPorMascota(Long mascotaId) {
        return citaRepository.listarPorMascota(mascotaId);
    }

    public Cita buscar(Long id) {
        Cita cita = citaRepository.buscarPorId(id);
        if (cita == null) {
            throw new BusinessException("La cita solicitada no existe.");
        }
        return cita;
    }

    public ResultadoProcedimiento agendar(CitaForm form) {
        if (form.getFecha().isBefore(LocalDate.now())) {
            throw new BusinessException("La fecha de la cita no puede ser anterior a hoy.");
        }
        ResultadoProcedimiento resultado = procedures.agendarCita(form.getMascotaId(), form.getPersonalId(),
                form.getFecha(), form.getHora(), form.getMotivo());
        if (!resultado.isExito()) {
            throw new BusinessException(resultado.getMensaje());
        }
        return resultado;
    }

    public void editar(CitaEdicionForm form) {
        Cita cita = buscar(form.getCitaId());
        if (!"Pendiente".equals(cita.getCitaEstado())) {
            throw new BusinessException("Solo se pueden reprogramar citas en estado Pendiente.");
        }
        if (form.getFecha().isBefore(LocalDate.now())) {
            throw new BusinessException("La nueva fecha de la cita no puede ser anterior a hoy.");
        }
        if (citaRepository.existeDuplicada(cita.getMascotaId(), form.getFecha(), form.getHora(), cita.getCitaId())) {
            throw new BusinessException("La mascota ya tiene otra cita activa en esa fecha y hora.");
        }
        for (Long personalId : citaRepository.personalIdsDeCita(cita.getCitaId())) {
            if (citaRepository.personalOcupado(personalId, form.getFecha(), form.getHora(), cita.getCitaId())) {
                Personal personal = personalRepository.buscarPorId(personalId);
                String nombre = personal == null ? "El personal asignado" : personal.getNombreCompleto();
                throw new BusinessException(nombre + " ya tiene otra cita pendiente en ese horario.");
            }
        }
        citaRepository.actualizarProgramacion(cita.getCitaId(), form.getFecha(), form.getHora(), form.getMotivo());
    }

    public void cancelar(Long id) {
        buscar(id);
        ResultadoProcedimiento resultado = procedures.cancelarCita(id);
        if (!resultado.isExito()) {
            throw new BusinessException(resultado.getMensaje());
        }
    }

    public List<CitaListadoView> proximas(int limite) {
        return citaRepository.proximas(limite);
    }

    public long contarPendientes() {
        return citaRepository.contarPendientes();
    }

    public long contarCompletadas() {
        return citaRepository.contarCompletadas();
    }

    public long contarPendientesSinPersonal() {
        return citaRepository.contarPendientesSinPersonal();
    }

    public long contarTotal() {
        return citaRepository.contarTotal();
    }

    public long contarCanceladas() {
        return citaRepository.contarCanceladas();
    }

    public List<Opcion> opcionesPendientes() {
        return citaRepository.opcionesPendientes();
    }
}
