package com.simipet.services;

import com.simipet.dto.DetalleServicioView;
import com.simipet.dto.DiagnosticoForm;
import com.simipet.dto.DiagnosticoListadoView;
import com.simipet.dto.Opcion;
import com.simipet.dto.ResultadoProcedimiento;
import com.simipet.exception.BusinessException;
import com.simipet.models.Diagnostico;
import com.simipet.repositories.DetalleServicioRepository;
import com.simipet.repositories.DiagnosticoRepository;
import com.simipet.repositories.OracleProcedures;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class DiagnosticoService {

    private final DiagnosticoRepository diagnosticoRepository;
    private final DetalleServicioRepository detalleServicioRepository;
    private final CitaService citaService;
    private final OracleProcedures procedures;

    public DiagnosticoService(DiagnosticoRepository diagnosticoRepository,
                              DetalleServicioRepository detalleServicioRepository,
                              CitaService citaService,
                              OracleProcedures procedures) {
        this.diagnosticoRepository = diagnosticoRepository;
        this.detalleServicioRepository = detalleServicioRepository;
        this.citaService = citaService;
        this.procedures = procedures;
    }

    public List<DiagnosticoListadoView> listar(String q, String estado, Long mascotaId) {
        return diagnosticoRepository.listar(q, estado, mascotaId);
    }

    public Diagnostico buscar(Long id) {
        Diagnostico diagnostico = diagnosticoRepository.buscarPorId(id);
        if (diagnostico == null) {
            throw new BusinessException("El diagnostico solicitado no existe.");
        }
        return diagnostico;
    }

    public List<Diagnostico> listarPorCita(Long citaId) {
        return diagnosticoRepository.listarPorCita(citaId);
    }

    public ResultadoProcedimiento registrar(DiagnosticoForm form) {
        ResultadoProcedimiento resultado = procedures.registrarDiagnostico(form.getCitaId(), form.getDescripcion());
        if (!resultado.isExito()) {
            throw new BusinessException(resultado.getMensaje());
        }
        return resultado;
    }

    public List<Opcion> citasPendientes() {
        return citaService.opcionesPendientes();
    }

    public List<Opcion> opcionesDiagnosticos() {
        return diagnosticoRepository.opcionesRecientes();
    }

    public long contar() {
        return diagnosticoRepository.contar();
    }

    public List<DetalleServicioView> tratamientos(Long diagnosticoId) {
        return detalleServicioRepository.listarPorDiagnostico(diagnosticoId);
    }
}
