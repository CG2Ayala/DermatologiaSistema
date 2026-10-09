
package com.clinica.citasdermatologicas.controller;

import com.clinica.citasdermatologicas.model.Cita;
import com.clinica.citasdermatologicas.service.CitaService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/citas")
public class CitaController {

    private final CitaService citaService;

    public CitaController(CitaService citaService) {
        this.citaService = citaService;
    }

    @GetMapping
    public String listarCitas(Model model) {
        model.addAttribute("citas", citaService.listarCitas());
        return "citas/lista";
    }
    @GetMapping("/nueva")
public String mostrarFormulario(Model model) {
    model.addAttribute("cita", new Cita());
    return "citas/formulario";
}

    @PostMapping("/guardar")
    public String guardarCita(@ModelAttribute Cita cita) {
        if (cita.getEstado() == null || cita.getEstado().isBlank()) {
            cita.setEstado("Pendiente");
        }

        citaService.guardarCita(cita);
        return "redirect:/citas";
    }

    
@GetMapping("/editar/{id}")
public String mostrarFormularioEdicion(
        @PathVariable Long id, Model model) {

    Cita cita = citaService.buscarPorId(id).orElse(null);

    if (cita == null) {
        return "redirect:/citas";
    }

    model.addAttribute("cita", cita);
    return "citas/formulario";
}

@PostMapping("/eliminar/{id}")
public String eliminarCita(@PathVariable Long id) {
    citaService.eliminarCita(id);
    return "redirect:/citas";
}
}