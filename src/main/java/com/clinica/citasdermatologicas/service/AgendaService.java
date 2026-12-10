package com.clinica.citasdermatologicas.service;

import com.clinica.citasdermatologicas.model.Cita;
import com.clinica.citasdermatologicas.model.HorarioDoctor;
import com.clinica.citasdermatologicas.repository.CitaRepository;
import com.clinica.citasdermatologicas.repository.DoctorRepository;
import com.clinica.citasdermatologicas.repository.HorarioDoctorRepository;
import org.springframework.stereotype.Service;
import java.util.stream.Collectors;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.*;

@Service
public class AgendaService {

    public static final int TURNO_MIN = 30;

    private final HorarioDoctorRepository horarioRepository;
    private final CitaRepository citaRepository;
    private final DoctorRepository doctorRepository;

    public AgendaService(HorarioDoctorRepository h, CitaRepository c, DoctorRepository d) {
        this.horarioRepository = h;
        this.citaRepository = c;
        this.doctorRepository = d;
    }

    // ---------- Horarios (CRUD) ----------
    public List<HorarioDoctor> horarios() { return horarioRepository.findAllByOrderByDoctorNombreAscDiaSemanaAsc(); }
    public Optional<HorarioDoctor> buscarHorario(Long id) { return horarioRepository.findById(id); }
    public void eliminarHorario(Long id) { horarioRepository.deleteById(id); }
    public HorarioDoctor guardarHorario(HorarioDoctor h) { return horarioRepository.save(h); }

    public Map<String, String> validarHorario(HorarioDoctor h) {
        Map<String, String> errores = new LinkedHashMap<>();
        boolean doctorOk = h.getDoctor() != null && h.getDoctor().getId() != null
                && doctorRepository.existsById(h.getDoctor().getId());
        if (!doctorOk) errores.put("doctor", "Debes seleccionar un doctor.");

        boolean diaOk = h.getDiaSemana() != null && h.getDiaSemana() >= 1 && h.getDiaSemana() <= 7;
        if (!diaOk) errores.put("dia", "Debes seleccionar un día de la semana.");

        if (h.getHoraInicio() == null || h.getHoraFin() == null) {
            errores.put("hora", "La hora de inicio y la de fin son obligatorias.");
        } else if (!h.getHoraInicio().isBefore(h.getHoraFin())) {
            errores.put("hora", "La hora de inicio debe ser anterior a la hora de fin.");
        } else if (h.getHoraFin().toSecondOfDay() / 60 - h.getHoraInicio().toSecondOfDay() / 60 < TURNO_MIN) {
            errores.put("hora", "El horario debe durar al menos " + TURNO_MIN + " minutos.");
        }

        if (doctorOk && diaOk) {
            Long doctorId = h.getDoctor().getId();
            boolean repetido = h.getId() == null
                    ? horarioRepository.existsByDoctorIdAndDiaSemana(doctorId, h.getDiaSemana())
                    : horarioRepository.existsByDoctorIdAndDiaSemanaAndIdNot(doctorId, h.getDiaSemana(), h.getId());
            if (repetido) errores.put("duplicado", "Ese doctor ya tiene un horario definido para ese día. Edítalo en la lista.");
        }
        return errores;
    }

    // ---------- Agenda ----------
    /** Todos los turnos de 30 min que el doctor atiende ese día (según su horario). */
    public List<LocalTime> turnosDelDia(Long doctorId, LocalDate fecha) {
        return horarioRepository.findByDoctorIdAndDiaSemana(doctorId, fecha.getDayOfWeek().getValue())
                .map(h -> {
                    List<LocalTime> turnos = new ArrayList<>();
                    int fin = h.getHoraFin().toSecondOfDay() / 60;
                    for (int m = h.getHoraInicio().toSecondOfDay() / 60; m + TURNO_MIN <= fin; m += TURNO_MIN) {
                        turnos.add(LocalTime.ofSecondOfDay(m * 60L));
                    }
                    return turnos;
                })
                .orElse(List.of());
    }

    /** Turnos libres: los del horario, menos los ocupados por citas no canceladas. */
    public List<LocalTime> horasLibres(Long doctorId, LocalDate fecha, Long citaIdAIgnorar) {
        Set<LocalTime> ocupadas = citaRepository
                .findByDoctorIdAndFechaAndEstadoNot(doctorId, fecha, "Cancelada").stream()
                .filter(c -> citaIdAIgnorar == null || !c.getId().equals(citaIdAIgnorar))
                .map(Cita::getHora)
                .collect(Collectors.toSet());
        LocalTime ahora = LocalTime.now();
        boolean esHoy = fecha.equals(LocalDate.now());
        return turnosDelDia(doctorId, fecha).stream()
                .filter(t -> !ocupadas.contains(t))
                .filter(t -> !esHoy || t.isAfter(ahora))
                .toList();
    }

        public static class Turno {
        private final LocalTime hora;
        private final Cita cita;
        public Turno(LocalTime hora, Cita cita) { this.hora = hora; this.cita = cita; }
        public LocalTime getHora() { return hora; }
        public Cita getCita() { return cita; }
    }

    /** Todos los turnos del día; cada uno trae su cita o null si está libre. */
    public List<Turno> agendaDelDia(Long doctorId, LocalDate fecha) {
        Map<LocalTime, Cita> porHora = citaRepository
                .findByDoctorIdAndFechaAndEstadoNot(doctorId, fecha, "Cancelada").stream()
                .collect(Collectors.toMap(Cita::getHora, c -> c, (a, b) -> a));
        return turnosDelDia(doctorId, fecha).stream()
                .map(t -> new Turno(t, porHora.get(t)))
                .toList();
    }
}