package com.clinica.citasdermatologicas.service;

import com.clinica.citasdermatologicas.model.Doctor;
import com.clinica.citasdermatologicas.model.Especialidad;
import com.clinica.citasdermatologicas.model.HorarioDoctor;
import com.clinica.citasdermatologicas.model.Servicio;
import com.clinica.citasdermatologicas.repository.DoctorRepository;
import com.clinica.citasdermatologicas.repository.EspecialidadRepository;
import com.clinica.citasdermatologicas.repository.ServicioRepository;
import org.springframework.stereotype.Service;
import com.clinica.citasdermatologicas.repository.HorarioDoctorRepository;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
public class CatalogoService {

    private final EspecialidadRepository especialidadRepository;
    private final DoctorRepository doctorRepository;
    private final ServicioRepository servicioRepository;
    private final HorarioDoctorRepository horarioRepository;


    public CatalogoService(EspecialidadRepository e, DoctorRepository d, ServicioRepository s, HorarioDoctorRepository h) {
        this.especialidadRepository = e;
        this.doctorRepository = d;
        this.servicioRepository = s;
        this.horarioRepository = h;
    }

    // ---------- Especialidades ----------
    public List<Especialidad> especialidades() { return especialidadRepository.findAll(); }
    public Optional<Especialidad> buscarEspecialidad(Long id) { return especialidadRepository.findById(id); }
    public void eliminarEspecialidad(Long id) { especialidadRepository.deleteById(id); }

    public Map<String, String> validarEspecialidad(Especialidad e) {
        Map<String, String> errores = new LinkedHashMap<>();
        String nombre = e.getNombre() == null ? "" : e.getNombre().trim();
        if (nombre.isEmpty()) {
            errores.put("nombre", "El nombre de la especialidad es obligatorio.");
        } else {
            boolean repetido = e.getId() == null
                    ? especialidadRepository.existsByNombreIgnoreCase(nombre)
                    : especialidadRepository.existsByNombreIgnoreCaseAndIdNot(nombre, e.getId());
            if (repetido) errores.put("nombre", "Ya existe una especialidad con ese nombre.");
        }
        return errores;
    }

    public Especialidad guardarEspecialidad(Especialidad e) {
        e.setNombre(e.getNombre().trim());
        return especialidadRepository.save(e);
    }

    // ---------- Doctores ----------
    public List<Doctor> doctores() { return doctorRepository.findAll(); }
    public List<Doctor> doctoresPorEspecialidad(Long id) { return doctorRepository.findByEspecialidadIdOrderByNombre(id); }
    public Optional<Doctor> buscarDoctor(Long id) { return doctorRepository.findById(id); }
    @Transactional
    public void eliminarDoctor(Long id) {
        horarioRepository.deleteByDoctorId(id);
        doctorRepository.deleteById(id);
        doctorRepository.flush();
    }
    
    public Map<String, String> validarDoctor(Doctor d) {
        Map<String, String> errores = new LinkedHashMap<>();
        if (d.getNombre() == null || d.getNombre().isBlank()) {
            errores.put("nombre", "El nombre del doctor es obligatorio.");
        }
        if (d.getEspecialidad() == null || d.getEspecialidad().getId() == null
                || !especialidadRepository.existsById(d.getEspecialidad().getId())) {
            errores.put("especialidad", "Debes seleccionar una especialidad válida.");
        }
        return errores;
    }

    @Transactional
    public Doctor guardarDoctor(Doctor d) {
        d.setNombre(d.getNombre().trim());
        Doctor guardado = doctorRepository.save(d);

        // Un doctor nuevo debe quedar operativo inmediatamente. Los horarios
        // iniciales solo se crean al arrancar la aplicación, por lo que aquí
        // se crean los turnos por defecto para cada doctor nuevo.
        if (guardado.getId() != null && horarioRepository.findByDoctorIdAndDiaSemana(guardado.getId(), 1).isEmpty()) {
            for (int dia = 1; dia <= 5; dia++) {
                crearHorarioPorDefecto(guardado, dia, LocalTime.of(8, 0), LocalTime.of(17, 0));
            }
            crearHorarioPorDefecto(guardado, 6, LocalTime.of(8, 0), LocalTime.of(12, 0));
        }
        return guardado;
    }

    private void crearHorarioPorDefecto(Doctor doctor, int dia, LocalTime inicio, LocalTime fin) {
        HorarioDoctor horario = new HorarioDoctor();
        horario.setDoctor(doctor);
        horario.setDiaSemana(dia);
        horario.setHoraInicio(inicio);
        horario.setHoraFin(fin);
        horarioRepository.save(horario);
    }

    // ---------- Servicios ----------
    public List<Servicio> servicios() { return servicioRepository.findAll(); }
    public Optional<Servicio> buscarServicio(Long id) { return servicioRepository.findById(id); }
    public void eliminarServicio(Long id) { servicioRepository.deleteById(id); }

    public Map<String, String> validarServicio(Servicio s) {
        Map<String, String> errores = new LinkedHashMap<>();
        String nombre = s.getNombre() == null ? "" : s.getNombre().trim();
        if (nombre.isEmpty()) {
            errores.put("nombre", "El nombre del servicio es obligatorio.");
        } else {
            boolean repetido = s.getId() == null
                    ? servicioRepository.existsByNombreIgnoreCase(nombre)
                    : servicioRepository.existsByNombreIgnoreCaseAndIdNot(nombre, s.getId());
            if (repetido) errores.put("nombre", "Ya existe un servicio con ese nombre.");
        }
        if (s.getPrecio() == null || s.getPrecio().compareTo(BigDecimal.ZERO) <= 0) {
            errores.put("precio", "El precio debe ser un número mayor a 0.");
        }
        if (s.getDuracionMinutos() == null || s.getDuracionMinutos() < 10 || s.getDuracionMinutos() > 240) {
            errores.put("duracion", "La duración debe estar entre 10 y 240 minutos.");
        }
        return errores;
    }

    public Servicio guardarServicio(Servicio s) {
        s.setNombre(s.getNombre().trim());
        return servicioRepository.save(s);
    }


    
}
