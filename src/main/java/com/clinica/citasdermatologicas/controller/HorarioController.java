package com.clinica.citasdermatologicas.controller;

import com.clinica.citasdermatologicas.model.HorarioDoctor;
import com.clinica.citasdermatologicas.service.AgendaService;
import com.clinica.citasdermatologicas.service.CatalogoService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;

@Controller
@RequestMapping("/admin/horarios")
public class HorarioController {

    private static final Map<Integer, String> DIAS = new LinkedHashMap<>();
    static {
        DIAS.put(1, "Lunes"); DIAS.put(2, "Martes"); DIAS.put(3, "Miércoles");
        DIAS.put(4, "Jueves"); DIAS.put(5, "Viernes"); DIAS.put(6, "Sábado"); DIAS.put(7, "Domingo");
    }

    private final AgendaService agendaService;
    private final CatalogoService catalogoService;

    public HorarioController(AgendaService agendaService, CatalogoService catalogoService) {
        this.agendaService = agendaService;
        this.catalogoService = catalogoService;
    }

    private String vista(Model model, HorarioDoctor h) {
        // grilla: doctorId -> (díaSemana -> horario), para dibujar la tabla semanal
        Map<Long, Map<Integer, HorarioDoctor>> grilla = new HashMap<>();
        for (HorarioDoctor x : agendaService.horarios()) {
            grilla.computeIfAbsent(x.getDoctor().getId(), k -> new HashMap<>())
                  .put(x.getDiaSemana(), x);
        }
        model.addAttribute("horario", h);
        model.addAttribute("grilla", grilla);
        model.addAttribute("doctores", catalogoService.doctores());
        model.addAttribute("dias", DIAS);
        return "admin/horarios";
    }

    @GetMapping
    public String listar(@RequestParam(required = false) Long editar,
                         @RequestParam(required = false) Long doctorId,
                         @RequestParam(required = false) Integer dia,
                         Model model) {
        HorarioDoctor h;
        if (editar != null) {
            h = agendaService.buscarHorario(editar).orElse(new HorarioDoctor());
        } else {
            h = new HorarioDoctor();
            if (doctorId != null) catalogoService.buscarDoctor(doctorId).ifPresent(h::setDoctor);
            if (dia != null) h.setDiaSemana(dia);
        }
        return vista(model, h);
    }

    @PostMapping("/guardar")
    public String guardar(@ModelAttribute HorarioDoctor horario, BindingResult br, Model model) {
        Map<String, String> errores = agendaService.validarHorario(horario);
        if (!errores.isEmpty()) {
            model.addAttribute("errores", errores);
            return vista(model, horario);
        }
        agendaService.guardarHorario(horario);
        return "redirect:/admin/horarios";
    }

    @PostMapping("/eliminar/{id}")
    public String eliminar(@PathVariable Long id) {
        agendaService.eliminarHorario(id);
        return "redirect:/admin/horarios";
    }
}