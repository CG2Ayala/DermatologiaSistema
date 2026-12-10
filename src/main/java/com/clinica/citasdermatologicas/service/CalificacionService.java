package com.clinica.citasdermatologicas.service;

import com.clinica.citasdermatologicas.model.Calificacion;
import com.clinica.citasdermatologicas.model.Cita;
import com.clinica.citasdermatologicas.repository.CalificacionRepository;
import com.clinica.citasdermatologicas.repository.CitaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.UUID;

@Service
public class CalificacionService {

    private final CalificacionRepository calificacionRepository;
    private final CitaRepository citaRepository;

    public CalificacionService(CalificacionRepository calificacionRepository, CitaRepository citaRepository) {
        this.calificacionRepository = calificacionRepository;
        this.citaRepository = citaRepository;
    }

    public Optional<Cita> buscarCitaPorToken(String token) {
        return citaRepository.findByTokenCalificacion(token);
    }

    public Optional<Calificacion> buscarPorCita(Long citaId) {
        return calificacionRepository.findByCitaId(citaId);
    }

    /** Devuelve el código del enlace de la cita; lo crea la primera vez. */
    @Transactional
    public String tokenDe(Cita cita) {
        Cita c = citaRepository.findById(cita.getId()).orElseThrow();
        if (c.getTokenCalificacion() == null) {
            c.setTokenCalificacion(UUID.randomUUID().toString());
            citaRepository.save(c);
        }
        return c.getTokenCalificacion();
    }

    /** Convierte el texto recibido en un puntaje 1-5, o null si no es válido. */
    public static Integer parsePuntaje(String s) {
        try {
            int p = Integer.parseInt(s.trim());
            return p >= 1 && p <= 5 ? p : null;
        } catch (Exception e) {
            return null;
        }
    }

    /** Devuelve un mensaje de error, o null si los datos son válidos. */
    public String validar(Integer puntaje, String comentario) {
        if (puntaje == null) return "Selecciona un puntaje de 1 a 5 estrellas.";
        if (comentario != null && comentario.trim().length() > 500)
            return "El comentario no puede superar los 500 caracteres.";
        return null;
    }

    @Transactional
    public Calificacion registrar(Cita cita, Integer puntaje, String comentario) {
        Calificacion c = new Calificacion();
        c.setCita(cita);
        c.setPuntaje(puntaje);
        c.setComentario(comentario == null || comentario.isBlank() ? null : comentario.trim());
        return calificacionRepository.save(c);
    }
}