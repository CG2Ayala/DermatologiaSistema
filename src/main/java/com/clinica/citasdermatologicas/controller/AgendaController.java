package com.clinica.citasdermatologicas.controller;

import com.clinica.citasdermatologicas.service.AgendaService;
import com.clinica.citasdermatologicas.service.CatalogoService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

@Controller
@RequestMapping("/agenda")
public class AgendaController {

    private final AgendaService agendaService;
    private final CatalogoService catalogoService;

    public AgendaController(AgendaService agendaService, CatalogoService catalogoService) {
        this.agendaService = agendaService;
        this.catalogoService = catalogoService;
    }

    @GetMapping
    public String ver(@RequestParam(required = false) Long doctorId,
                      @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fecha,
                      Model model) {
        LocalDate dia = fecha == null ? LocalDate.now() : fecha;
        model.addAttribute("doctores", catalogoService.doctores());
        model.addAttribute("doctorSel", doctorId);
        model.addAttribute("fechaSel", dia);
        if (doctorId != null) {
            model.addAttribute("turnos", agendaService.agendaDelDia(doctorId, dia));
        }
        return "agenda/dia";
    }
}