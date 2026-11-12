package com.clinica.citasdermatologicas.controller;

import com.clinica.citasdermatologicas.service.CatalogoService;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class CatalogoController {

    private final CatalogoService catalogoService;

    public CatalogoController(CatalogoService catalogoService) {
        this.catalogoService = catalogoService;
    }

    @GetMapping("/especialidades/{id}/doctores")
    public List<Map<String, Object>> doctores(@PathVariable Long id) {
        return catalogoService.doctoresPorEspecialidad(id).stream()
                .map(d -> Map.<String, Object>of("id", d.getId(), "nombre", d.getNombre()))
                .toList();
    }
}