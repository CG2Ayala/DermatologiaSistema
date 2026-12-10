package com.clinica.citasdermatologicas.controller;

import com.clinica.citasdermatologicas.model.Servicio;
import com.clinica.citasdermatologicas.service.CatalogoService;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Map;

@Controller
@RequestMapping("/admin/servicios")
public class ServicioController {

    private final CatalogoService catalogo;

    public ServicioController(CatalogoService catalogo) {
        this.catalogo = catalogo;
    }

    private String vista(Model model, Servicio s) {
        model.addAttribute("servicio", s);
        model.addAttribute("lista", catalogo.servicios());
        return "admin/servicios";
    }

    @GetMapping
    public String listar(@RequestParam(required = false) Long editar, Model model) {
        Servicio s = editar == null ? new Servicio()
                : catalogo.buscarServicio(editar).orElse(new Servicio());
        return vista(model, s);
    }

    // BindingResult evita un error 400 si escriben texto donde va un número
    @PostMapping("/guardar")
    public String guardar(@ModelAttribute Servicio servicio, BindingResult br, Model model) {
        Map<String, String> errores = catalogo.validarServicio(servicio);
        if (!errores.isEmpty()) {
            model.addAttribute("errores", errores);
            return vista(model, servicio);
        }
        catalogo.guardarServicio(servicio);
        return "redirect:/admin/servicios";
    }

    @PostMapping("/eliminar/{id}")
    public String eliminar(@PathVariable Long id, RedirectAttributes ra) {
        try {
            catalogo.eliminarServicio(id);
        } catch (DataIntegrityViolationException ex) {
            ra.addFlashAttribute("error", "No se puede eliminar: el servicio tiene citas registradas.");
        }
        return "redirect:/admin/servicios";
    }
}