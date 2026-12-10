package com.clinica.citasdermatologicas.repository;

import com.clinica.citasdermatologicas.model.Calificacion;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface CalificacionRepository extends JpaRepository<Calificacion, Long> {
    Optional<Calificacion> findByCitaId(Long citaId);
    List<Calificacion> findByCitaFechaBetween(LocalDate desde, LocalDate hasta);
}