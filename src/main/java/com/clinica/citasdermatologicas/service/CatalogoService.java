package com.clinica.citasdermatologicas.service;

import com.clinica.citasdermatologicas.model.Doctor;
import com.clinica.citasdermatologicas.model.Especialidad;
import com.clinica.citasdermatologicas.repository.DoctorRepository;
import com.clinica.citasdermatologicas.repository.EspecialidadRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class CatalogoService {
    private final EspecialidadRepository especialidadRepository;
    private final DoctorRepository doctorRepository;

    public CatalogoService(EspecialidadRepository e, DoctorRepository d) {
        this.especialidadRepository = e;
        this.doctorRepository = d;
    }

    public List<Especialidad> especialidades() { return especialidadRepository.findAll(); }
    public List<Doctor> doctoresPorEspecialidad(Long id) { return doctorRepository.findByEspecialidadIdOrderByNombre(id); }
    public Optional<Doctor> buscarDoctor(Long id) { return doctorRepository.findById(id); }
}