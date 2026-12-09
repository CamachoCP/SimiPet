package com.simipet.controllers;

import com.simipet.services.InicioService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class InicioController {

    private final InicioService inicioService;

    public InicioController(InicioService inicioService) {
        this.inicioService = inicioService;
    }

    @GetMapping("/")
    public String inicio(Model model) {
        model.addAttribute("activo", "inicio");
        model.addAttribute("pageTitle", "Inicio");
        model.addAttribute("pageSubtitle", "Resumen general del hospital veterinario");
        model.addAttribute("resumen", inicioService.resumen());
        model.addAttribute("proximasCitas", inicioService.proximasCitas());
        return "inicio";
    }
}
