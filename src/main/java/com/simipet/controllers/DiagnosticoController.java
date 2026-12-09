package com.simipet.controllers;

import com.simipet.dto.DetalleServicioView;
import com.simipet.dto.DiagnosticoForm;
import com.simipet.dto.ResultadoProcedimiento;
import com.simipet.services.DiagnosticoService;
import com.simipet.services.MascotaService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/diagnosticos")
public class DiagnosticoController {

    private final DiagnosticoService diagnosticoService;
    private final MascotaService mascotaService;

    public DiagnosticoController(DiagnosticoService diagnosticoService, MascotaService mascotaService) {
        this.diagnosticoService = diagnosticoService;
        this.mascotaService = mascotaService;
    }

    @GetMapping
    public String listar(@RequestParam(required = false) String q,
                         @RequestParam(required = false, defaultValue = "todas") String estado,
                         @RequestParam(required = false) Long mascotaId,
                         Model model) {
        model.addAttribute("activo", "diagnosticos");
        model.addAttribute("pageTitle", "Diagnósticos");
        model.addAttribute("pageSubtitle", "Registro de diagnósticos y tratamientos");
        model.addAttribute("diagnosticos", diagnosticoService.listar(q, estado, mascotaId));
        model.addAttribute("mascotas", mascotaService.opcionesActivas());
        model.addAttribute("q", q);
        model.addAttribute("estado", estado);
        model.addAttribute("mascotaId", mascotaId);
        return "diagnosticos/lista";
    }

    @GetMapping("/nuevo")
    public String nuevo(Model model) {
        prepararFormulario(model, new DiagnosticoForm());
        return "diagnosticos/formulario";
    }

    @PostMapping
    public String crear(@Valid @ModelAttribute("form") DiagnosticoForm form,
                        BindingResult result, Model model, RedirectAttributes flash) {
        if (result.hasErrors()) {
            prepararFormulario(model, form);
            return "diagnosticos/formulario";
        }
        ResultadoProcedimiento resultado = diagnosticoService.registrar(form);
        String mensaje = resultado.getDiagnosticoId() != null
                ? "Diagnóstico registrado. La cita quedó marcada como Completada."
                : resultado.getMensaje();
        flash.addFlashAttribute("mensajeExito", mensaje);
        return "redirect:/diagnosticos";
    }

    @GetMapping("/{id}/tratamientos")
    public String tratamientos(@PathVariable Long id, Model model) {
        model.addAttribute("activo", "diagnosticos");
        model.addAttribute("pageTitle", "Tratamientos del diagnóstico");
        model.addAttribute("pageSubtitle", "Servicios aplicados para este diagnóstico");
        model.addAttribute("diagnostico", diagnosticoService.buscar(id));
        List<DetalleServicioView> tratamientos = diagnosticoService.tratamientos(id);
        model.addAttribute("tratamientos", tratamientos);
        return "diagnosticos/tratamientos";
    }

    private void prepararFormulario(Model model, DiagnosticoForm form) {
        model.addAttribute("activo", "diagnosticos");
        model.addAttribute("pageTitle", "Nuevo diagnóstico");
        model.addAttribute("pageSubtitle", "Registrar el diagnóstico de una cita pendiente");
        model.addAttribute("form", form);
        model.addAttribute("citas", diagnosticoService.citasPendientes());
    }
}
