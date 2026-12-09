package com.simipet.services;

import com.simipet.dto.DetalleServicioForm;
import com.simipet.dto.DetalleServicioView;
import com.simipet.dto.Opcion;
import com.simipet.dto.ResultadoProcedimiento;
import com.simipet.exception.BusinessException;
import com.simipet.repositories.DetalleServicioRepository;
import com.simipet.repositories.OracleProcedures;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ServicioAplicadoService {

    private final DetalleServicioRepository detalleServicioRepository;
    private final DiagnosticoService diagnosticoService;
    private final ServicioService servicioService;
    private final OracleProcedures procedures;

    public ServicioAplicadoService(DetalleServicioRepository detalleServicioRepository,
                                   DiagnosticoService diagnosticoService,
                                   ServicioService servicioService,
                                   OracleProcedures procedures) {
        this.detalleServicioRepository = detalleServicioRepository;
        this.diagnosticoService = diagnosticoService;
        this.servicioService = servicioService;
        this.procedures = procedures;
    }

    public List<DetalleServicioView> listar(String q, Long diagnosticoId, Long servicioId) {
        return detalleServicioRepository.listar(q, diagnosticoId, servicioId);
    }

    public List<Opcion> diagnosticosDisponibles() {
        return diagnosticoService.opcionesDiagnosticos();
    }

    public List<Opcion> serviciosDisponibles() {
        return servicioService.opcionesActivas();
    }

    public ResultadoProcedimiento registrar(DetalleServicioForm form) {
        ResultadoProcedimiento resultado = procedures.agregarDetalleServicio(form.getDiagnosticoId(),
                form.getServicioId(), form.getIndicacion(), form.getDosis());
        if (!resultado.isExito()) {
            throw new BusinessException(resultado.getMensaje());
        }
        return resultado;
    }
}
