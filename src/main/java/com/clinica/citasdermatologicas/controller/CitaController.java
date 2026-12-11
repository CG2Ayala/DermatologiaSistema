package com.clinica.citasdermatologicas.controller;

import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDate;
import com.clinica.citasdermatologicas.model.Cita;
import com.clinica.citasdermatologicas.service.CatalogoService;
import com.clinica.citasdermatologicas.service.CitaService;
import com.clinica.citasdermatologicas.service.PacienteService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
@RequestMapping("/citas")
public class CitaController {

    private final CitaService citaService;
    private final PacienteService pacienteService;
    private final CatalogoService catalogoService;

    public CitaController(CitaService citaService, PacienteService pacienteService,
                          CatalogoService catalogoService) {
        this.citaService = citaService;
        this.pacienteService = pacienteService;
        this.catalogoService = catalogoService;
    }

    private void cargarCombos(Model model, Cita cita) {
        model.addAttribute("servicios", catalogoService.servicios());
        model.addAttribute("pacientes", pacienteService.listar());
        model.addAttribute("especialidades", catalogoService.especialidades());
        if (cita.getDoctor() != null && cita.getDoctor().getId() != null) {
            catalogoService.buscarDoctor(cita.getDoctor().getId()).ifPresent(d -> {
                model.addAttribute("especialidadSel", d.getEspecialidad().getId());
                model.addAttribute("doctores",
                        catalogoService.doctoresPorEspecialidad(d.getEspecialidad().getId()));
            });
        }
    }

    @GetMapping
    public String listarCitas(
            @RequestParam(required = false) String estado,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fecha,
            Model model) {
        model.addAttribute("citas", citaService.filtrar(estado, fecha));
        model.addAttribute("estados", CitaService.ESTADOS);
        model.addAttribute("estadoSel", estado);
        model.addAttribute("fechaSel", fecha);
        return "citas/lista";
    }

    @PostMapping("/estado/{id}")
    public String cambiarEstado(@PathVariable Long id, @RequestParam String estado) {
        citaService.cambiarEstado(id, estado);
        return "redirect:/citas";
    }

    @GetMapping("/nueva")
    public String mostrarFormulario(Model model) {
        Cita cita = new Cita();
        model.addAttribute("cita", cita);
        cargarCombos(model, cita);
        return "citas/formulario";
    }

    @PostMapping("/guardar")
    public String guardarCita(@ModelAttribute Cita cita, Model model) {
        List<String> errores = citaService.validarCita(cita);
        if (!errores.isEmpty()) {
            model.addAttribute("errores", errores);
            cargarCombos(model, cita);
            return "citas/formulario";
        }
        if (cita.getEstado() == null || cita.getEstado().isBlank()) {
            cita.setEstado("Pendiente");
        }

        if (cita.getTokenCalificacion() != null
        && cita.getTokenCalificacion().isBlank()) {
    cita.setTokenCalificacion(null);
}
        citaService.guardarCita(cita);
        return "redirect:/citas";
    }

    @GetMapping("/editar/{id}")
    public String mostrarFormularioEdicion(@PathVariable Long id, Model model) {
        Cita cita = citaService.buscarPorId(id).orElse(null);
        if (cita == null) {
            return "redirect:/citas";
        }
        model.addAttribute("cita", cita);
        cargarCombos(model, cita);
        return "citas/formulario";
    }

    @PostMapping("/eliminar/{id}")
    public String eliminarCita(@PathVariable Long id) {
        citaService.eliminarCita(id);
        return "redirect:/citas";
    }
}