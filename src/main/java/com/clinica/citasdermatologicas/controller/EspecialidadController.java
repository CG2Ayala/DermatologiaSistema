package com.clinica.citasdermatologicas.controller;

import com.clinica.citasdermatologicas.model.Especialidad;
import com.clinica.citasdermatologicas.service.CatalogoService;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Map;

@Controller
@RequestMapping("/admin/especialidades")
public class EspecialidadController {

    private final CatalogoService servicio;

    public EspecialidadController(CatalogoService servicio) {
        this.servicio = servicio;
    }

    private String vista(Model model, Especialidad e) {
        model.addAttribute("especialidad", e);
        model.addAttribute("lista", servicio.especialidades());
        return "admin/especialidades";
    }

    @GetMapping
    public String listar(@RequestParam(required = false) Long editar, Model model) {
        Especialidad e = editar == null ? new Especialidad()
                : servicio.buscarEspecialidad(editar).orElse(new Especialidad());
        return vista(model, e);
    }

    @PostMapping("/guardar")
    public String guardar(@ModelAttribute Especialidad especialidad, Model model) {
        Map<String, String> errores = servicio.validarEspecialidad(especialidad);
        if (!errores.isEmpty()) {
            model.addAttribute("errores", errores);
            return vista(model, especialidad);
        }
        servicio.guardarEspecialidad(especialidad);
        return "redirect:/admin/especialidades";
    }

    @PostMapping("/eliminar/{id}")
    public String eliminar(@PathVariable Long id, RedirectAttributes ra) {
        try {
            servicio.eliminarEspecialidad(id);
        } catch (DataIntegrityViolationException ex) {
            ra.addFlashAttribute("error", "No se puede eliminar: tiene doctores asociados.");
        }
        return "redirect:/admin/especialidades";
    }
}