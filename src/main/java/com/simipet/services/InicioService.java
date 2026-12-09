package com.simipet.services;

import com.simipet.dto.CitaListadoView;
import com.simipet.dto.InicioResumen;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class InicioService {

    private final ClienteService clienteService;
    private final MascotaService mascotaService;
    private final PersonalService personalService;
    private final CitaService citaService;
    private final ServicioService servicioService;
    private final DiagnosticoService diagnosticoService;

    public InicioService(ClienteService clienteService, MascotaService mascotaService,
                         PersonalService personalService, CitaService citaService,
                         ServicioService servicioService, DiagnosticoService diagnosticoService) {
        this.clienteService = clienteService;
        this.mascotaService = mascotaService;
        this.personalService = personalService;
        this.citaService = citaService;
        this.servicioService = servicioService;
        this.diagnosticoService = diagnosticoService;
    }

    public InicioResumen resumen() {
        InicioResumen resumen = new InicioResumen();
        resumen.setClientesActivos(clienteService.contarActivos());
        resumen.setMascotasActivas(mascotaService.contarActivas());
        resumen.setPersonalActivo(personalService.contarActivos());
        resumen.setCitasPendientes(citaService.contarPendientes());
        resumen.setCitasCompletadas(citaService.contarCompletadas());
        resumen.setCitasSinPersonal(citaService.contarPendientesSinPersonal());
        resumen.setServiciosActivos(servicioService.contarActivos());
        resumen.setDiagnosticosRegistrados(diagnosticoService.contar());
        return resumen;
    }

    public List<CitaListadoView> proximasCitas() {
        return citaService.proximas(6);
    }
}
