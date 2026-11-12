
package com.clinica.citasdermatologicas.service;

import com.clinica.citasdermatologicas.model.Cita;
import com.clinica.citasdermatologicas.repository.CitaRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;


@Service
public class CitaService {

    private final CitaRepository citaRepository;

    public CitaService(CitaRepository citaRepository) {
        this.citaRepository = citaRepository;
    }

    public List<Cita> listarCitas() {
        return citaRepository.findAll();
    }

    public Cita guardarCita(Cita cita) {
        return citaRepository.save(cita);
    }

    public Optional<Cita> buscarPorId(Long id) {
    return citaRepository.findById(id);
}

    public List<String> validarCita(Cita c) {
        List<String> e = new java.util.ArrayList<>();
        if (c.getPaciente() == null || c.getPaciente().getId() == null) e.add("Debes seleccionar un paciente.");
        if (c.getDoctor() == null || c.getDoctor().getId() == null) e.add("Debes seleccionar un doctor.");
        if (c.getFecha() == null || c.getFecha().isBefore(java.time.LocalDate.now())) e.add("La fecha no puede ser anterior a hoy.");
        if (c.getHora() == null) e.add("La hora es obligatoria.");
        return e;
    }

public void eliminarCita(Long id) {
    citaRepository.deleteById(id);
}
}