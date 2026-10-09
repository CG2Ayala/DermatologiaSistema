package com.clinica.citasdermatologicas.repository;

import com.clinica.citasdermatologicas.model.Cita;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CitaRepository extends JpaRepository<Cita, Long> {
}