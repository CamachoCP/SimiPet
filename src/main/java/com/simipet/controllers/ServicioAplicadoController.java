package com.simipet.controllers;

import com.simipet.dto.DetalleServicioForm;
import com.simipet.dto.ResultadoProcedimiento;
import com.simipet.services.ServicioAplicadoService;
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

@Controller
@RequestMapping("/servicios-aplicados")
public class ServicioAplicadoController {

    private final ServicioAplicadoService servicioAplicadoService;

    public ServicioAplicadoController(ServicioAplicadoService servicioAplicadoService) {
        this.servicioAplicadoService = servicioAplicadoService;
    }

    @GetMapping
    public String listar(@RequestParam(required = false) String q,
                         @RequestParam(required = false) Long diagnosticoId,
                         @RequestParam(required = false) Long servicioId,
                         Model model) {
        model.addAttribute("activo", "servicios-aplicados");
        model.addAttribute("pageTitle", "Servicios aplicados");
        model.addAttribute("pageSubtitle", "Tratamientos y servicios asociados a cada diagnóstico");
        model.addAttribute("detalles", servicioAplicadoService.listar(q, diagnosticoId, servicioId));
        model.addAttribute("diagnosticos", servicioAplicadoService.diagnosticosDisponibles());
        model.addAttribute("servicios", servicioAplicadoService.serviciosDisponibles());
        model.addAttribute("q", q);
        model.addAttribute("diagnosticoId", diagnosticoId);
        model.addAttribute("servicioId", servicioId);
        return "servicios-aplicados/lista";
    }

    @GetMapping("/nuevo")
    public String nuevo(Model model) {
        prepararFormulario(model, new DetalleServicioForm());
        return "servicios-aplicados/formulario";
    }

    @PostMapping
    public String crear(@Valid @ModelAttribute("form") DetalleServicioForm form,
                        BindingResult result, Model model, RedirectAttributes flash) {
        if (result.hasErrors()) {
            prepararFormulario(model, form);
            return "servicios-aplicados/formulario";
        }
        ResultadoProcedimiento resultado = servicioAplicadoService.registrar(form);
        flash.addFlashAttribute("mensajeExito", resultado.getMensaje());
        return "redirect:/servicios-aplicados";
    }

    private void prepararFormulario(Model model, DetalleServicioForm form) {
        model.addAttribute("activo", "servicios-aplicados");
        model.addAttribute("pageTitle", "Nuevo servicio aplicado");
        model.addAttribute("pageSubtitle", "Agregar un servicio al tratamiento de un diagnóstico");
        model.addAttribute("form", form);
        model.addAttribute("diagnosticos", servicioAplicadoService.diagnosticosDisponibles());
        model.addAttribute("servicios", servicioAplicadoService.serviciosDisponibles());
    }
}
