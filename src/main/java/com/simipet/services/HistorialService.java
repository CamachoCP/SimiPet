package com.simipet.services;

import com.simipet.dto.HistorialClinicoView;
import com.simipet.dto.Opcion;
import com.simipet.repositories.HistorialRepository;
import com.simipet.repositories.MascotaRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class HistorialService {

    private final HistorialRepository historialRepository;
    private final MascotaRepository mascotaRepository;

    public HistorialService(HistorialRepository historialRepository, MascotaRepository mascotaRepository) {
        this.historialRepository = historialRepository;
        this.mascotaRepository = mascotaRepository;
    }

    public List<HistorialClinicoView> listar(String q, Long mascotaId, String estado) {
        return historialRepository.listar(q, mascotaId, estado);
    }

    public List<Opcion> mascotasDisponibles() {
        return mascotaRepository.opcionesActivas();
    }
}
