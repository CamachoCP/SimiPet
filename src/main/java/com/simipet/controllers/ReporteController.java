package com.simipet.controllers;

import com.simipet.services.ReporteService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequestMapping("/reportes")
public class ReporteController {

    private final ReporteService reporteService;

    public ReporteController(ReporteService reporteService) {
        this.reporteService = reporteService;
    }

    @GetMapping
    public String reportes(@RequestParam(required = false, defaultValue = "clientes") String tipo,
                           @RequestParam(required = false) String q,
                           @RequestParam(required = false, defaultValue = "todas") String estado,
                           Model model) {
        model.addAttribute("activo", "reportes");
        model.addAttribute("pageTitle", "Reportes");
        model.addAttribute("pageSubtitle", "Consultas y resúmenes del hospital veterinario");
        model.addAttribute("tipo", tipo);
        model.addAttribute("q", q);
        model.addAttribute("estado", estado);

        switch (tipo) {
            case "mascotas" -> model.addAttribute("mascotas", reporteService.mascotasClientes(q));
            case "historial" -> model.addAttribute("historial", reporteService.historialClinico(q));
            case "citas" -> model.addAttribute("citas", reporteService.citasPersonal(q, estado));
            case "diagnosticos" -> model.addAttribute("diagnosticos", reporteService.diagnosticosFrecuentes(q));
            case "tratamientos" -> model.addAttribute("tratamientos", reporteService.tratamientosPorDiagnostico(q));
            case "personal" -> model.addAttribute("personal", reporteService.resumenPersonal(q));
            default -> {
                model.addAttribute("tipo", "clientes");
                model.addAttribute("clientes", reporteService.clientesMascotas(q));
            }
        }
        return "reportes/lista";
    }
}
