package com.simipet.services;

import com.simipet.dto.CitaListadoView;
import com.simipet.dto.Opcion;
import com.simipet.dto.ResultadoProcedimiento;
import com.simipet.exception.BusinessException;
import com.simipet.repositories.OracleProcedures;
import com.simipet.repositories.PersonalRepository;
import org.springframework.stereotype.Service;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class AsignacionService {

    private final CitaService citaService;
    private final PersonalRepository personalRepository;
    private final OracleProcedures procedures;

    public AsignacionService(CitaService citaService, PersonalRepository personalRepository,
                             OracleProcedures procedures) {
        this.citaService = citaService;
        this.personalRepository = personalRepository;
        this.procedures = procedures;
    }

    public List<CitaListadoView> pendientes(String filtro) {
        return citaService.listarPendientes(filtro);
    }

    public long pendientesSinPersonal() {
        return citaService.contarPendientesSinPersonal();
    }

    /**
     * Para cada cita pendiente calcula el personal activo que esta libre en su
     * fecha y hora y que aun no esta asignado a esa misma cita.
     */
    public Map<Long, List<Opcion>> personalDisponiblePorCita(List<CitaListadoView> citas) {
        Map<Long, List<Opcion>> resultado = new LinkedHashMap<>();
        for (CitaListadoView cita : citas) {
            resultado.put(cita.getCitaId(), personalRepository.disponibles(
                    cita.getFecha(), cita.getHora(), null, cita.getCitaId()));
        }
        return resultado;
    }

    public void asignar(Long citaId, Long personalId) {
        if (citaId == null) {
            throw new BusinessException("Debe seleccionar una cita.");
        }
        if (personalId == null) {
            throw new BusinessException("Debe seleccionar un miembro del personal.");
        }
        ResultadoProcedimiento resultado = procedures.asignarPersonalCita(citaId, personalId);
        if (!resultado.isExito()) {
            throw new BusinessException(resultado.getMensaje());
        }
    }
}
