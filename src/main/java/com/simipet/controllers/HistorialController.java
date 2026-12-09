package com.simipet.controllers;

import com.simipet.services.HistorialService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequestMapping("/historial")
public class HistorialController {

    private final HistorialService historialService;

    public HistorialController(HistorialService historialService) {
        this.historialService = historialService;
    }

    @GetMapping
    public String listar(@RequestParam(required = false) String q,
                         @RequestParam(required = false) Long mascotaId,
                         @RequestParam(required = false, defaultValue = "todas") String estado,
                         Model model) {
        model.addAttribute("activo", "historial");
        model.addAttribute("pageTitle", "Historial clínico");
        model.addAttribute("pageSubtitle", "Citas, diagnósticos y tratamientos por mascota");
        model.addAttribute("registros", historialService.listar(q, mascotaId, estado));
        model.addAttribute("mascotas", historialService.mascotasDisponibles());
        model.addAttribute("q", q);
        model.addAttribute("mascotaId", mascotaId);
        model.addAttribute("estado", estado);
        return "historial/lista";
    }
}
