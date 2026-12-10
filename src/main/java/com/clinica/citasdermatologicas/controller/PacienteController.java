package com.clinica.citasdermatologicas.controller;

import com.clinica.citasdermatologicas.model.Paciente;
import com.clinica.citasdermatologicas.service.PacienteService;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Map;

@Controller
@RequestMapping("/pacientes")
public class PacienteController {

    private final PacienteService pacienteService;

    public PacienteController(PacienteService pacienteService) {
        this.pacienteService = pacienteService;
    }

    @GetMapping
    public String listar(@RequestParam(required = false) String q, Model model) {
        model.addAttribute("pacientes", pacienteService.buscar(q));
        model.addAttribute("q", q);
        return "pacientes/lista";
    }

    @GetMapping("/nuevo")
    public String nuevo(Model model) {
        model.addAttribute("paciente", new Paciente());
        return "pacientes/formulario";
    }

    @GetMapping("/editar/{id}")
    public String editar(@PathVariable Long id, Model model) {
        return pacienteService.buscarPorId(id)
                .map(p -> { model.addAttribute("paciente", p); return "pacientes/formulario"; })
                .orElse("redirect:/pacientes");
    }

    @PostMapping("/guardar")
    public String guardar(@ModelAttribute Paciente paciente, Model model) {
        Map<String, String> errores = pacienteService.validar(paciente);
        if (!errores.isEmpty()) {
            model.addAttribute("errores", errores);
            return "pacientes/formulario";
        }
        pacienteService.guardar(paciente);
        return "redirect:/pacientes";
    }

    @PostMapping("/eliminar/{id}")
    public String eliminar(@PathVariable Long id, RedirectAttributes ra) {
        try {
            pacienteService.eliminar(id);
        } catch (DataIntegrityViolationException e) {
            ra.addFlashAttribute("error", "No se puede eliminar: el paciente tiene citas registradas.");
        }
        return "redirect:/pacientes";
    }

    
}