package com.simipet.controllers;

import com.simipet.dto.MascotaForm;
import com.simipet.dto.MascotaNuevaForm;
import com.simipet.dto.ResultadoProcedimiento;
import com.simipet.models.Mascota;
import com.simipet.services.ClienteService;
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

@Controller
@RequestMapping("/mascotas")
public class MascotaController {

    private final MascotaService mascotaService;
    private final ClienteService clienteService;

    public MascotaController(MascotaService mascotaService, ClienteService clienteService) {
        this.mascotaService = mascotaService;
        this.clienteService = clienteService;
    }

    @GetMapping
    public String listar(@RequestParam(required = false) String q,
                         @RequestParam(required = false) Long clienteId,
                         @RequestParam(required = false, defaultValue = "todos") String estado,
                         Model model) {
        model.addAttribute("activo", "mascotas");
        model.addAttribute("pageTitle", "Mascotas");
        model.addAttribute("pageSubtitle", "Registro y administración de mascotas");
        model.addAttribute("mascotas", mascotaService.listar(q, clienteId, estado));
        model.addAttribute("clientes", clienteService.opcionesActivos());
        model.addAttribute("q", q);
        model.addAttribute("clienteId", clienteId);
        model.addAttribute("estado", estado);
        return "mascotas/lista";
    }

    @GetMapping("/nuevo")
    public String nuevo(Model model) {
        prepararFormulario(model, new MascotaForm());
        return "mascotas/formulario";
    }

    @PostMapping
    public String crear(@Valid @ModelAttribute("form") MascotaForm form,
                        BindingResult result, Model model, RedirectAttributes flash) {
        if (result.hasErrors()) {
            prepararFormulario(model, form);
            return "mascotas/formulario";
        }
        mascotaService.crear(form);
        flash.addFlashAttribute("mensajeExito", "Mascota registrada correctamente.");
        return "redirect:/mascotas";
    }

    @GetMapping("/nuevo-cliente")
    public String nuevoConCliente(Model model) {
        model.addAttribute("activo", "mascotas");
        model.addAttribute("pageTitle", "Mascota con nuevo cliente");
        model.addAttribute("pageSubtitle", "Registrar un cliente y su primera mascota en una sola operación");
        model.addAttribute("form", new MascotaNuevaForm());
        return "mascotas/formulario-nueva";
    }

    @PostMapping("/nuevo-cliente")
    public String crearConCliente(@Valid @ModelAttribute("form") MascotaNuevaForm form,
                                  BindingResult result, Model model, RedirectAttributes flash) {
        if (result.hasErrors()) {
            model.addAttribute("activo", "mascotas");
            model.addAttribute("pageTitle", "Mascota con nuevo cliente");
            model.addAttribute("pageSubtitle", "Registrar un cliente y su primera mascota en una sola operación");
            return "mascotas/formulario-nueva";
        }
        ResultadoProcedimiento resultado = mascotaService.registrarConCliente(form);
        // El procedimiento distingue entre cliente nuevo y cliente ya registrado; se muestra su mensaje real.
        flash.addFlashAttribute("mensajeExito", resultado.getMensaje());
        return "redirect:/mascotas";
    }

    @GetMapping("/{id}/editar")
    public String editar(@PathVariable Long id, Model model) {
        Mascota mascota = mascotaService.buscar(id);
        MascotaForm form = new MascotaForm();
        form.setMascotaId(mascota.getMascotaId());
        form.setClienteId(mascota.getClienteId());
        form.setMascotaNombre(mascota.getMascotaNombre());
        form.setMascotaEspecie(mascota.getMascotaEspecie());
        form.setMascotaSexo(mascota.getMascotaSexo());
        form.setMascotaEdad(mascota.getMascotaEdad());
        prepararFormulario(model, form);
        model.addAttribute("edicion", true);
        model.addAttribute("mascota", mascota);
        return "mascotas/formulario";
    }

    @PostMapping("/{id}")
    public String actualizar(@PathVariable Long id, @Valid @ModelAttribute("form") MascotaForm form,
                             BindingResult result, Model model, RedirectAttributes flash) {
        if (result.hasErrors()) {
            prepararFormulario(model, form);
            model.addAttribute("edicion", true);
            model.addAttribute("mascota", mascotaService.buscar(id));
            return "mascotas/formulario";
        }
        mascotaService.actualizar(id, form);
        flash.addFlashAttribute("mensajeExito", "Mascota actualizada correctamente.");
        return "redirect:/mascotas";
    }

    @PostMapping("/{id}/estado")
    public String cambiarEstado(@PathVariable Long id, @RequestParam boolean activo, RedirectAttributes flash) {
        mascotaService.cambiarEstado(id, activo);
        flash.addFlashAttribute("mensajeExito",
                activo ? "Mascota reactivada correctamente." : "Mascota desactivada correctamente.");
        return "redirect:/mascotas";
    }

    private void prepararFormulario(Model model, MascotaForm form) {
        model.addAttribute("activo", "mascotas");
        model.addAttribute("pageTitle", form.getMascotaId() == null ? "Nueva mascota" : "Editar mascota");
        model.addAttribute("pageSubtitle", form.getMascotaId() == null
                ? "Registrar una mascota para un cliente existente"
                : "Actualizar los datos de la mascota");
        model.addAttribute("form", form);
        model.addAttribute("clientes", clienteService.opcionesActivos());
        model.addAttribute("edicion", form.getMascotaId() != null);
    }
}
