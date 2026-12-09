package com.simipet.controllers;

import com.simipet.dto.PersonalForm;
import com.simipet.models.Personal;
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

@Controller
@RequestMapping("/personal")
public class PersonalController {

    private final PersonalService personalService;

    public PersonalController(PersonalService personalService) {
        this.personalService = personalService;
    }

    @GetMapping
    public String listar(@RequestParam(required = false) String q,
                         @RequestParam(required = false, defaultValue = "todos") String cargo,
                         @RequestParam(required = false, defaultValue = "todos") String estado,
                         Model model) {
        model.addAttribute("activo", "personal");
        model.addAttribute("pageTitle", "Personal");
        model.addAttribute("pageSubtitle", "Veterinarios y asistentes del hospital");
        model.addAttribute("personal", personalService.listar(q, cargo, estado));
        model.addAttribute("q", q);
        model.addAttribute("cargo", cargo);
        model.addAttribute("estado", estado);
        return "personal/lista";
    }

    @GetMapping("/nuevo")
    public String nuevo(Model model) {
        prepararFormulario(model, new PersonalForm());
        return "personal/formulario";
    }

    @PostMapping
    public String crear(@Valid @ModelAttribute("form") PersonalForm form,
                        BindingResult result, Model model, RedirectAttributes flash) {
        if (result.hasErrors()) {
            prepararFormulario(model, form);
            return "personal/formulario";
        }
        personalService.crear(form);
        flash.addFlashAttribute("mensajeExito", "Miembro del personal registrado correctamente.");
        return "redirect:/personal";
    }

    @GetMapping("/{id}/editar")
    public String editar(@PathVariable Long id, Model model) {
        Personal personal = personalService.buscar(id);
        PersonalForm form = new PersonalForm();
        form.setPersonalId(personal.getPersonalId());
        form.setNombre(personal.getPersonalNombre());
        form.setApellidoP(personal.getPersonalApellidoP());
        form.setApellidoM(personal.getPersonalApellidoM());
        form.setCargo(personal.getPersonalCargo());
        form.setTelefono(personal.getPersonalTelefono());
        form.setCorreo(personal.getPersonalCorreo());
        prepararFormulario(model, form);
        model.addAttribute("personal", personal);
        return "personal/formulario";
    }

    @PostMapping("/{id}")
    public String actualizar(@PathVariable Long id, @Valid @ModelAttribute("form") PersonalForm form,
                             BindingResult result, Model model, RedirectAttributes flash) {
        if (result.hasErrors()) {
            prepararFormulario(model, form);
            model.addAttribute("personal", personalService.buscar(id));
            return "personal/formulario";
        }
        personalService.actualizar(id, form);
        flash.addFlashAttribute("mensajeExito", "Miembro del personal actualizado correctamente.");
        return "redirect:/personal";
    }

    @PostMapping("/{id}/estado")
    public String cambiarEstado(@PathVariable Long id, @RequestParam boolean activo, RedirectAttributes flash) {
        personalService.cambiarEstado(id, activo);
        flash.addFlashAttribute("mensajeExito", activo
                ? "Miembro del personal reactivado correctamente."
                : "Miembro del personal desactivado. Las citas pendientes se reasignaron automáticamente cuando fue posible.");
        return "redirect:/personal";
    }

    private void prepararFormulario(Model model, PersonalForm form) {
        model.addAttribute("activo", "personal");
        model.addAttribute("pageTitle", form.getPersonalId() == null ? "Nuevo personal" : "Editar personal");
        model.addAttribute("pageSubtitle", form.getPersonalId() == null
                ? "Registrar un veterinario o asistente"
                : "Actualizar los datos del miembro del personal");
        model.addAttribute("form", form);
        model.addAttribute("edicion", form.getPersonalId() != null);
    }
}
