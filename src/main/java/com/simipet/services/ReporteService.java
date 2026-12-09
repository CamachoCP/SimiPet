package com.simipet.services;

import com.simipet.dto.CitaPersonalView;
import com.simipet.dto.ClienteMascotaView;
import com.simipet.dto.DiagnosticoFrecuenteView;
import com.simipet.dto.HistorialClinicoView;
import com.simipet.dto.MascotaClienteView;
import com.simipet.dto.ResumenPersonalView;
import com.simipet.dto.TratamientoDiagnosticoView;
import com.simipet.repositories.ReporteRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ReporteService {

    private final ReporteRepository reporteRepository;

    public ReporteService(ReporteRepository reporteRepository) {
        this.reporteRepository = reporteRepository;
    }

    public List<ClienteMascotaView> clientesMascotas(String q) {
        return reporteRepository.clientesMascotas(q);
    }

    public List<MascotaClienteView> mascotasClientes(String q) {
        return reporteRepository.mascotasClientes(q);
    }

    public List<HistorialClinicoView> historialClinico(String q) {
        return reporteRepository.historialClinico(q);
    }

    public List<CitaPersonalView> citasPersonal(String q, String estado) {
        return reporteRepository.citasPersonal(q, estado);
    }

    public List<DiagnosticoFrecuenteView> diagnosticosFrecuentes(String q) {
        return reporteRepository.diagnosticosFrecuentes(q);
    }

    public List<TratamientoDiagnosticoView> tratamientosPorDiagnostico(String q) {
        return reporteRepository.tratamientosPorDiagnostico(q);
    }

    public List<ResumenPersonalView> resumenPersonal(String q) {
        return reporteRepository.resumenPersonal(q);
    }
}
