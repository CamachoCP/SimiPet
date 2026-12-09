package com.simipet.controllers;

import com.simipet.dto.ClienteForm;
import com.simipet.models.Cliente;
import com.simipet.services.ClienteService;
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
@RequestMapping("/clientes")
public class ClienteController {

    private final ClienteService clienteService;

    public ClienteController(ClienteService clienteService) {
        this.clienteService = clienteService;
    }

    @GetMapping
    public String listar(@RequestParam(required = false) String q,
                         @RequestParam(required = false, defaultValue = "todos") String estado,
                         Model model) {
        model.addAttribute("activo", "clientes");
        model.addAttribute("pageTitle", "Clientes");
        model.addAttribute("pageSubtitle", "Registro y administración de clientes");
        model.addAttribute("clientes", clienteService.listar(q, estado));
        model.addAttribute("q", q);
        model.addAttribute("estado", estado);
        return "clientes/lista";
    }

    @GetMapping("/nuevo")
    public String nuevo(Model model) {
        model.addAttribute("activo", "clientes");
        model.addAttribute("pageTitle", "Nuevo cliente");
        model.addAttribute("pageSubtitle", "Registrar un cliente en el sistema");
        model.addAttribute("form", new ClienteForm());
        model.addAttribute("edicion", false);
        return "clientes/formulario";
    }

    @PostMapping
    public String crear(@Valid @ModelAttribute("form") ClienteForm form,
                        BindingResult result, Model model, RedirectAttributes flash) {
        if (result.hasErrors()) {
            model.addAttribute("activo", "clientes");
            model.addAttribute("pageTitle", "Nuevo cliente");
            model.addAttribute("pageSubtitle", "Registrar un cliente en el sistema");
            model.addAttribute("edicion", false);
            return "clientes/formulario";
        }
        clienteService.crear(form);
        flash.addFlashAttribute("mensajeExito", "Cliente registrado correctamente.");
        return "redirect:/clientes";
    }

    @GetMapping("/{id}/editar")
    public String editar(@PathVariable Long id, Model model) {
        Cliente cliente = clienteService.buscar(id);
        model.addAttribute("activo", "clientes");
        model.addAttribute("pageTitle", "Editar cliente");
        model.addAttribute("pageSubtitle", "Actualizar los datos del cliente");
        model.addAttribute("form", aFormulario(cliente));
        model.addAttribute("edicion", true);
        model.addAttribute("cliente", cliente);
        return "clientes/formulario";
    }

    @PostMapping("/{id}")
    public String actualizar(@PathVariable Long id, @Valid @ModelAttribute("form") ClienteForm form,
                             BindingResult result, Model model, RedirectAttributes flash) {
        if (result.hasErrors()) {
            model.addAttribute("activo", "clientes");
            model.addAttribute("pageTitle", "Editar cliente");
            model.addAttribute("pageSubtitle", "Actualizar los datos del cliente");
            model.addAttribute("edicion", true);
            model.addAttribute("cliente", clienteService.buscar(id));
            return "clientes/formulario";
        }
        clienteService.actualizar(id, form);
        flash.addFlashAttribute("mensajeExito", "Cliente actualizado correctamente.");
        return "redirect:/clientes";
    }

    @PostMapping("/{id}/estado")
    public String cambiarEstado(@PathVariable Long id, @RequestParam boolean activo, RedirectAttributes flash) {
        clienteService.cambiarEstado(id, activo);
        flash.addFlashAttribute("mensajeExito",
                activo ? "Cliente reactivado correctamente." : "Cliente desactivado correctamente.");
        return "redirect:/clientes";
    }

    private ClienteForm aFormulario(Cliente cliente) {
        ClienteForm form = new ClienteForm();
        form.setClienteId(cliente.getClienteId());
        form.setNombre(cliente.getClienteNombre());
        form.setApellidoP(cliente.getClienteApellidoP());
        form.setApellidoM(cliente.getClienteApellidoM());
        form.setTelefono(cliente.getClienteTelefono());
        form.setDireccion(cliente.getClienteDireccion());
        form.setCorreo(cliente.getClienteCorreo());
        return form;
    }
}
