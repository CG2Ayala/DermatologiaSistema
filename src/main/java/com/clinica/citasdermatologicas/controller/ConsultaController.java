package com.clinica.citasdermatologicas.controller;

import com.clinica.citasdermatologicas.model.Cita;
import com.clinica.citasdermatologicas.model.Consulta;
import com.clinica.citasdermatologicas.model.Paciente;
import com.clinica.citasdermatologicas.service.CitaService;
import com.clinica.citasdermatologicas.service.ConsultaService;
import com.clinica.citasdermatologicas.service.PacienteService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@Controller
public class ConsultaController {

    private final ConsultaService consultaService;
    private final CitaService citaService;
    private final PacienteService pacienteService;

    public ConsultaController(ConsultaService consultaService, CitaService citaService,
                              PacienteService pacienteService) {
        this.consultaService = consultaService;
        this.citaService = citaService;
        this.pacienteService = pacienteService;
    }

    private String vista(Model model, Cita cita, Consulta consulta) {
        model.addAttribute("cita", cita);
        model.addAttribute("consulta", consulta);
        return "consultas/formulario";
    }

    private static String limpio(String s) {
        return s == null || s.isBlank() ? null : s.trim();
    }

    @GetMapping("/consultas/cita/{citaId}")
    public String formulario(@PathVariable Long citaId, Model model) {
        Cita cita = citaService.buscarPorId(citaId).orElse(null);
        if (cita == null || "Cancelada".equals(cita.getEstado())) return "redirect:/citas";
        Consulta c = consultaService.buscarPorCita(citaId).orElseGet(Consulta::new);
        return vista(model, cita, c);
    }

    @PostMapping("/consultas/guardar")
    public String guardar(@RequestParam Long citaId,
                          @ModelAttribute("consulta") Consulta form, Model model) {
        Cita cita = citaService.buscarPorId(citaId).orElse(null);
        if (cita == null || "Cancelada".equals(cita.getEstado())) return "redirect:/citas";

        Map<String, String> errores = consultaService.validar(form);
        if (!errores.isEmpty()) {
            model.addAttribute("errores", errores);
            return vista(model, cita, form);
        }

        Consulta c = consultaService.buscarPorCita(citaId).orElseGet(Consulta::new);
        c.setCita(cita);
        c.setMotivo(form.getMotivo().trim());
        c.setDiagnostico(form.getDiagnostico().trim());
        c.setTratamiento(limpio(form.getTratamiento()));
        c.setReceta(limpio(form.getReceta()));
        consultaService.guardar(c);
        return "redirect:/historial/" + cita.getPaciente().getId();
    }

    @GetMapping("/historial/{pacienteId}")
    public String historial(@PathVariable Long pacienteId, Model model) {
        Paciente p = pacienteService.buscarPorId(pacienteId).orElse(null);
        if (p == null) return "redirect:/pacientes";
        model.addAttribute("paciente", p);
        model.addAttribute("consultas", consultaService.historial(pacienteId));
        return "consultas/historial";
    }
}