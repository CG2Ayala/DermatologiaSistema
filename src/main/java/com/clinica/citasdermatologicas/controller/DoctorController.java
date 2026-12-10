package com.clinica.citasdermatologicas.controller;

import com.clinica.citasdermatologicas.model.Doctor;
import com.clinica.citasdermatologicas.service.CatalogoService;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Map;

@Controller
@RequestMapping("/admin/doctores")
public class DoctorController {

    private final CatalogoService servicio;

    public DoctorController(CatalogoService servicio) {
        this.servicio = servicio;
    }

    private String vista(Model model, Doctor d) {
        model.addAttribute("doctor", d);
        model.addAttribute("lista", servicio.doctores());
        model.addAttribute("especialidades", servicio.especialidades());
        return "admin/doctores";
    }

    @GetMapping
    public String listar(@RequestParam(required = false) Long editar, Model model) {
        Doctor d = editar == null ? new Doctor()
                : servicio.buscarDoctor(editar).orElse(new Doctor());
        return vista(model, d);
    }

    @PostMapping("/guardar")
    public String guardar(@ModelAttribute Doctor doctor, Model model) {
        Map<String, String> errores = servicio.validarDoctor(doctor);
        if (!errores.isEmpty()) {
            model.addAttribute("errores", errores);
            return vista(model, doctor);
        }
        servicio.guardarDoctor(doctor);
        return "redirect:/admin/doctores";
    }

    @PostMapping("/eliminar/{id}")
    public String eliminar(@PathVariable Long id, RedirectAttributes ra) {
        try {
            servicio.eliminarDoctor(id);
        } catch (DataIntegrityViolationException ex) {
            ra.addFlashAttribute("error", "No se puede eliminar: el doctor tiene citas registradas.");
        }
        return "redirect:/admin/doctores";
    }
}
