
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

public void eliminarCita(Long id) {
    citaRepository.deleteById(id);
}
}