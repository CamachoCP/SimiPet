package com.simipet.controllers;

import com.simipet.dto.ServicioForm;
import com.simipet.models.Servicio;
import com.simipet.services.ServicioService;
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

@Controller
@RequestMapping("/servicios")
public class ServicioController {

    private final ServicioService servicioService;

    public ServicioController(ServicioService servicioService) {
        this.servicioService = servicioService;
    }

    @GetMapping
    public String listar(@RequestParam(required = false) String q,
                         @RequestParam(required = false, defaultValue = "todos") String estado,
                         Model model) {
        model.addAttribute("activo", "servicios");
        model.addAttribute("pageTitle", "Servicios");
        model.addAttribute("pageSubtitle", "Catálogo de servicios del hospital");
        model.addAttribute("servicios", servicioService.listar(q, estado));
        model.addAttribute("q", q);
        model.addAttribute("estado", estado);
        return "servicios/lista";
    }

    @GetMapping("/nuevo")
    public String nuevo(Model model) {
        prepararFormulario(model, new ServicioForm());
        return "servicios/formulario";
    }

    @PostMapping
    public String crear(@Valid @ModelAttribute("form") ServicioForm form,
                        BindingResult result, Model model, RedirectAttributes flash) {
        if (result.hasErrors()) {
            prepararFormulario(model, form);
            return "servicios/formulario";
        }
        servicioService.crear(form);
        flash.addFlashAttribute("mensajeExito", "Servicio registrado correctamente.");
        return "redirect:/servicios";
    }

    @GetMapping("/{id}/editar")
    public String editar(@PathVariable Long id, Model model) {
        Servicio servicio = servicioService.buscar(id);
        ServicioForm form = new ServicioForm();
        form.setServicioId(servicio.getServicioId());
        form.setNombre(servicio.getServicioNombre());
        prepararFormulario(model, form);
        model.addAttribute("servicio", servicio);
        return "servicios/formulario";
    }

    @PostMapping("/{id}")
    public String actualizar(@PathVariable Long id, @Valid @ModelAttribute("form") ServicioForm form,
                             BindingResult result, Model model, RedirectAttributes flash) {
        if (result.hasErrors()) {
            prepararFormulario(model, form);
            model.addAttribute("servicio", servicioService.buscar(id));
            return "servicios/formulario";
        }
        servicioService.actualizar(id, form);
        flash.addFlashAttribute("mensajeExito", "Servicio actualizado correctamente.");
        return "redirect:/servicios";
    }

    @PostMapping("/{id}/estado")
    public String cambiarEstado(@PathVariable Long id, @RequestParam boolean activo, RedirectAttributes flash) {
        servicioService.cambiarEstado(id, activo);
        flash.addFlashAttribute("mensajeExito", activo
                ? "Servicio reactivado correctamente."
                : "Servicio desactivado. Solo se desactivaron los detalles de citas pendientes; el historial completado se conserva.");
        return "redirect:/servicios";
    }

    private void prepararFormulario(Model model, ServicioForm form) {
        model.addAttribute("activo", "servicios");
        model.addAttribute("pageTitle", form.getServicioId() == null ? "Nuevo servicio" : "Editar servicio");
        model.addAttribute("pageSubtitle", form.getServicioId() == null
                ? "Registrar un servicio en el catálogo"
                : "Actualizar el nombre del servicio");
        model.addAttribute("form", form);
        model.addAttribute("edicion", form.getServicioId() != null);
    }
}
