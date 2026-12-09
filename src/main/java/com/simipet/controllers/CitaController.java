package com.simipet.controllers;

import com.simipet.dto.CitaEdicionForm;
import com.simipet.dto.CitaForm;
import com.simipet.dto.ResultadoProcedimiento;
import com.simipet.models.Cita;
import com.simipet.services.CitaService;
import com.simipet.services.MascotaService;
import com.simipet.services.PersonalService;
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

import java.time.LocalDate;

@Controller
@RequestMapping("/citas")
public class CitaController {

    private final CitaService citaService;
    private final MascotaService mascotaService;
    private final PersonalService personalService;

    public CitaController(CitaService citaService, MascotaService mascotaService, PersonalService personalService) {
        this.citaService = citaService;
        this.mascotaService = mascotaService;
        this.personalService = personalService;
    }

    @GetMapping
    public String listar(@RequestParam(required = false) String estado,
                         @RequestParam(required = false) String fecha,
                         @RequestParam(required = false) String q,
                         @RequestParam(required = false, defaultValue = "false") boolean sinPersonal,
                         Model model) {
        LocalDate fechaFiltro = parsearFecha(fecha);
        model.addAttribute("activo", "citas");
        model.addAttribute("pageTitle", "Citas");
        model.addAttribute("pageSubtitle", "Programación y seguimiento de citas");
        model.addAttribute("citas", citaService.listar(estado, fechaFiltro, q, sinPersonal));
        model.addAttribute("estado", estado == null ? "todas" : estado);
        model.addAttribute("fecha", fecha);
        model.addAttribute("q", q);
        model.addAttribute("sinPersonal", sinPersonal);
        model.addAttribute("totalPendientes", citaService.contarPendientes());
        model.addAttribute("totalCompletadas", citaService.contarCompletadas());
        model.addAttribute("totalCanceladas", citaService.contarCanceladas());
        model.addAttribute("totalSinPersonal", citaService.contarPendientesSinPersonal());
        return "citas/lista";
    }

    @GetMapping("/nueva")
    public String nueva(Model model) {
        prepararFormulario(model, new CitaForm());
        return "citas/formulario";
    }

    @PostMapping
    public String crear(@Valid @ModelAttribute("form") CitaForm form,
                        BindingResult result, Model model, RedirectAttributes flash) {
        if (result.hasErrors()) {
            prepararFormulario(model, form);
            return "citas/formulario";
        }
        ResultadoProcedimiento resultado = citaService.agendar(form);
        String mensaje = resultado.getCitaId() != null
                ? "Cita agendada correctamente."
                : resultado.getMensaje();
        flash.addFlashAttribute("mensajeExito", mensaje);
        return "redirect:/citas";
    }

    @GetMapping("/{id}/editar")
    public String editar(@PathVariable Long id, Model model) {
        Cita cita = citaService.buscar(id);
        if (!"Pendiente".equals(cita.getCitaEstado())) {
            model.addAttribute("activo", "citas");
            model.addAttribute("pageTitle", "Reprogramar cita");
            model.addAttribute("pageSubtitle", "Solo se pueden reprogramar citas pendientes");
            model.addAttribute("mensaje", "La cita seleccionada ya no está pendiente y no puede reprogramarse.");
            return "error/operacion";
        }
        CitaEdicionForm form = new CitaEdicionForm();
        form.setCitaId(cita.getCitaId());
        form.setFecha(cita.getCitaFecha());
        form.setHora(cita.getCitaHora());
        form.setMotivo(cita.getCitaMotivo());
        model.addAttribute("activo", "citas");
        model.addAttribute("pageTitle", "Reprogramar cita");
        model.addAttribute("pageSubtitle", "Actualizar fecha, hora y motivo de la cita");
        model.addAttribute("form", form);
        model.addAttribute("cita", cita);
        return "citas/editar";
    }

    @PostMapping("/{id}")
    public String actualizar(@PathVariable Long id, @Valid @ModelAttribute("form") CitaEdicionForm form,
                             BindingResult result, Model model, RedirectAttributes flash) {
        form.setCitaId(id);
        if (result.hasErrors()) {
            model.addAttribute("activo", "citas");
            model.addAttribute("pageTitle", "Reprogramar cita");
            model.addAttribute("pageSubtitle", "Actualizar fecha, hora y motivo de la cita");
            model.addAttribute("cita", citaService.buscar(id));
            return "citas/editar";
        }
        citaService.editar(form);
        flash.addFlashAttribute("mensajeExito", "Cita reprogramada correctamente.");
        return "redirect:/citas";
    }

    @PostMapping("/{id}/cancelar")
    public String cancelar(@PathVariable Long id, RedirectAttributes flash) {
        citaService.cancelar(id);
        flash.addFlashAttribute("mensajeExito", "Cita cancelada correctamente. El historial se conserva.");
        return "redirect:/citas";
    }

    private void prepararFormulario(Model model, CitaForm form) {
        model.addAttribute("activo", "citas");
        model.addAttribute("pageTitle", "Nueva cita");
        model.addAttribute("pageSubtitle", "Agendar una cita para una mascota");
        model.addAttribute("form", form);
        model.addAttribute("mascotas", mascotaService.opcionesActivas());
        model.addAttribute("personal", personalService.opcionesActivas());
    }

    private LocalDate parsearFecha(String fecha) {
        if (fecha == null || fecha.isBlank()) {
            return null;
        }
        try {
            return LocalDate.parse(fecha);
        } catch (Exception ex) {
            return null;
        }
    }
}
