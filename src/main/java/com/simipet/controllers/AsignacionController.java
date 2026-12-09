package com.simipet.controllers;

import com.simipet.dto.AsignacionForm;
import com.simipet.dto.CitaListadoView;
import com.simipet.dto.Opcion;
import com.simipet.services.AsignacionService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/asignaciones")
public class AsignacionController {

    private final AsignacionService asignacionService;

    public AsignacionController(AsignacionService asignacionService) {
        this.asignacionService = asignacionService;
    }

    @GetMapping
    public String listar(@RequestParam(required = false, defaultValue = "todas") String filtro, Model model) {
        List<CitaListadoView> pendientes = asignacionService.pendientes(filtro);
        Map<Long, List<Opcion>> disponibles = asignacionService.personalDisponiblePorCita(pendientes);
        model.addAttribute("activo", "asignaciones");
        model.addAttribute("pageTitle", "Asignación de personal");
        model.addAttribute("pageSubtitle", "Asignar veterinarios y asistentes a las citas pendientes");
        model.addAttribute("pendientes", pendientes);
        model.addAttribute("disponibles", disponibles);
        model.addAttribute("filtro", filtro);
        model.addAttribute("sinPersonal", asignacionService.pendientesSinPersonal());
        if (!model.containsAttribute("form")) {
            model.addAttribute("form", new AsignacionForm());
        }
        return "asignaciones/lista";
    }

    @PostMapping
    public String asignar(@Valid @ModelAttribute("form") AsignacionForm form,
                          BindingResult result, Model model,
                          @RequestParam(required = false, defaultValue = "todas") String filtro,
                          RedirectAttributes flash) {
        if (result.hasErrors()) {
            List<CitaListadoView> pendientes = asignacionService.pendientes(filtro);
            model.addAttribute("activo", "asignaciones");
            model.addAttribute("pageTitle", "Asignación de personal");
            model.addAttribute("pageSubtitle", "Asignar veterinarios y asistentes a las citas pendientes");
            model.addAttribute("pendientes", pendientes);
            model.addAttribute("disponibles", asignacionService.personalDisponiblePorCita(pendientes));
            model.addAttribute("filtro", filtro);
            model.addAttribute("sinPersonal", asignacionService.pendientesSinPersonal());
            return "asignaciones/lista";
        }
        asignacionService.asignar(form.getCitaId(), form.getPersonalId());
        flash.addFlashAttribute("mensajeExito", "Personal asignado a la cita correctamente.");
        return "redirect:/asignaciones?filtro=" + filtro;
    }
}
