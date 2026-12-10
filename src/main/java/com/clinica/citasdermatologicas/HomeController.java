package com.clinica.citasdermatologicas;

import com.clinica.citasdermatologicas.service.CitaService;
import com.clinica.citasdermatologicas.service.PacienteService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {

    private final CitaService citaService;
    private final PacienteService pacienteService;

    public HomeController(CitaService citaService, PacienteService pacienteService) {
        this.citaService = citaService;
        this.pacienteService = pacienteService;
    }

    @GetMapping("/")
    public String home(Model model) {
        model.addAttribute("citasHoy", citaService.contarHoy());
        model.addAttribute("pendientes", citaService.contarPorEstado("Pendiente"));
        model.addAttribute("confirmadas", citaService.contarPorEstado("Confirmada"));
        model.addAttribute("atendidas", citaService.contarPorEstado("Atendida"));
        model.addAttribute("totalPacientes", pacienteService.listar().size());
        model.addAttribute("proximas", citaService.proximas());
        return "index";
    }
}