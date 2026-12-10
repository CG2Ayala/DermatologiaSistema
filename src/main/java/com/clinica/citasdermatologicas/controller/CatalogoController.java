package com.clinica.citasdermatologicas.controller;

import com.clinica.citasdermatologicas.service.AgendaService;
import com.clinica.citasdermatologicas.service.CatalogoService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class CatalogoController {

    private final CatalogoService catalogoService;
    private final AgendaService agendaService;

    public CatalogoController(CatalogoService catalogoService, AgendaService agendaService) {
        this.catalogoService = catalogoService;
        this.agendaService = agendaService;
    }

    @GetMapping("/especialidades/{id}/doctores")
    public List<Map<String, Object>> doctores(@PathVariable Long id) {
        return catalogoService.doctoresPorEspecialidad(id).stream()
                .map(d -> Map.<String, Object>of("id", d.getId(), "nombre", d.getNombre()))
                .toList();
    }

    @GetMapping("/doctores/{id}/horas-libres")
    public List<String> horasLibres(
            @PathVariable Long id,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fecha,
            @RequestParam(required = false) Long citaId) {
        return agendaService.horasLibres(id, fecha, citaId).stream()
                .map(LocalTime::toString)
                .toList();
    }
}