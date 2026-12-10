package com.clinica.citasdermatologicas.service;

import com.clinica.citasdermatologicas.model.Cita;
import com.clinica.citasdermatologicas.repository.CitaRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class CitaService {

    public static final List<String> ESTADOS =
            List.of("Pendiente", "Confirmada", "Atendida", "Cancelada");

    private final CitaRepository citaRepository;
    private final AgendaService agendaService;

    public CitaService(CitaRepository citaRepository, AgendaService agendaService) {
        this.citaRepository = citaRepository;
        this.agendaService = agendaService;
    }

    public List<Cita> listarCitas() {
        return citaRepository.findAll();
    }

    public List<Cita> filtrar(String estado, LocalDate fecha) {
        return citaRepository.findAll(Sort.by("fecha", "hora")).stream()
                .filter(c -> estado == null || estado.isBlank() || estado.equals(c.getEstado()))
                .filter(c -> fecha == null || fecha.equals(c.getFecha()))
                .toList();
    }

    public List<Cita> proximas() {
        LocalDate hoy = LocalDate.now();
        return citaRepository.findAll(Sort.by("fecha", "hora")).stream()
                .filter(c -> !c.getFecha().isBefore(hoy))
                .filter(c -> "Pendiente".equals(c.getEstado()) || "Confirmada".equals(c.getEstado()))
                .limit(5)
                .toList();
    }

    public long contarPorEstado(String estado) {
        return citaRepository.countByEstado(estado);
    }

    public long contarHoy() {
        return citaRepository.countByFecha(LocalDate.now());
    }

    // Reglas de negocio validadas en BACK-END
    public List<String> validarCita(Cita c) {
        List<String> e = new ArrayList<>();
        if (c.getPaciente() == null || c.getPaciente().getId() == null) e.add("Debes seleccionar un paciente.");
        if (c.getDoctor() == null || c.getDoctor().getId() == null) e.add("Debes seleccionar un doctor.");
        if (c.getServicio() == null || c.getServicio().getId() == null) e.add("Debes seleccionar un servicio.");
        if (c.getFecha() == null) {
            e.add("La fecha es obligatoria.");
        } else if (c.getFecha().isBefore(LocalDate.now())) {
            e.add("La fecha no puede ser anterior a hoy.");
        }
        if (c.getHora() == null) e.add("La hora es obligatoria.");

        if (e.isEmpty()) {
            Long doctorId = c.getDoctor().getId();
            List<LocalTime> turnos = agendaService.turnosDelDia(doctorId, c.getFecha());

            if (turnos.isEmpty()) {
                e.add("El doctor no atiende ese día de la semana.");
            } else if (!turnos.contains(c.getHora())) {
                e.add("La hora no corresponde a un turno del doctor (turnos de "
                        + AgendaService.TURNO_MIN + " minutos dentro de su horario).");
            } else if (c.getFecha().equals(LocalDate.now()) && !c.getHora().isAfter(LocalTime.now())) {
                e.add("Esa hora ya pasó. Elige una hora posterior.");
            } else {
                boolean choque = c.getId() == null
                        ? citaRepository.existsByDoctorIdAndFechaAndHoraAndEstadoNot(
                                doctorId, c.getFecha(), c.getHora(), "Cancelada")
                        : citaRepository.existsByDoctorIdAndFechaAndHoraAndEstadoNotAndIdNot(
                                doctorId, c.getFecha(), c.getHora(), "Cancelada", c.getId());
                if (choque) e.add("El doctor ya tiene una cita en esa fecha y hora. Elige otro horario.");
            }
        }
        return e;
    }

    public Cita guardarCita(Cita cita) {
        return citaRepository.save(cita);
    }

    public Optional<Cita> buscarPorId(Long id) {
        return citaRepository.findById(id);
    }

    public void cambiarEstado(Long id, String estado) {
        if (!ESTADOS.contains(estado)) return;
        citaRepository.findById(id).ifPresent(c -> {
            c.setEstado(estado);
            citaRepository.save(c);
        });
    }

    public void eliminarCita(Long id) {
        citaRepository.deleteById(id);
    }
}