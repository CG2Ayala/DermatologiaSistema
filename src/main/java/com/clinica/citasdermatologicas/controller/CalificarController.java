package com.clinica.citasdermatologicas.controller;

import com.clinica.citasdermatologicas.model.Cita;
import com.clinica.citasdermatologicas.service.CalificacionService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/calificar")
public class CalificarController {

    private final CalificacionService service;

    public CalificarController(CalificacionService service) {
        this.service = service;
    }

    @GetMapping("/{token}")
    public String ver(@PathVariable String token, Model model) {
        Cita cita = service.buscarCitaPorToken(token).orElse(null);
        if (cita == null || !"Atendida".equals(cita.getEstado())) return "calificacion/invalida";
        if (service.buscarPorCita(cita.getId()).isPresent()) return "calificacion/gracias";
        model.addAttribute("cita", cita);
        return "calificacion/formulario";
    }

    @PostMapping("/{token}")
    public String enviar(@PathVariable String token,
                         @RequestParam(required = false) String puntaje,
                         @RequestParam(required = false) String comentario,
                         Model model) {
        Cita cita = service.buscarCitaPorToken(token).orElse(null);
        if (cita == null || !"Atendida".equals(cita.getEstado())) return "calificacion/invalida";
        if (service.buscarPorCita(cita.getId()).isPresent()) return "calificacion/gracias";

        Integer p = CalificacionService.parsePuntaje(puntaje);
        String error = service.validar(p, comentario);
        if (error != null) {
            model.addAttribute("cita", cita);
            model.addAttribute("error", error);
            model.addAttribute("comentario", comentario);
            return "calificacion/formulario";
        }
        service.registrar(cita, p, comentario);
        return "calificacion/gracias";
    }
}