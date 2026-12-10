package com.clinica.citasdermatologicas.controller;

import com.clinica.citasdermatologicas.model.Cita;
import com.clinica.citasdermatologicas.service.CalificacionService;
import com.clinica.citasdermatologicas.service.CitaService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

@Controller
@RequestMapping("/calificaciones")
public class CalificacionEnlaceController {

    private final CalificacionService service;
    private final CitaService citaService;

    public CalificacionEnlaceController(CalificacionService service, CitaService citaService) {
        this.service = service;
        this.citaService = citaService;
    }

    @GetMapping("/enlace/{citaId}")
    public String enlace(@PathVariable Long citaId, Model model) {
        Cita cita = citaService.buscarPorId(citaId).orElse(null);
        if (cita == null || !"Atendida".equals(cita.getEstado())) return "redirect:/citas";

        String token = service.tokenDe(cita);
        String url = ServletUriComponentsBuilder.fromCurrentContextPath()
                .path("/calificar/{t}").buildAndExpand(token).toUriString();

        model.addAttribute("cita", cita);
        model.addAttribute("url", url);
        model.addAttribute("calificacion", service.buscarPorCita(citaId).orElse(null));
        return "calificacion/enlace";
    }
}