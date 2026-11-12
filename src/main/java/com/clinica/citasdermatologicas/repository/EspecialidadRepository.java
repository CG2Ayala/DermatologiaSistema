package com.clinica.citasdermatologicas.repository;

import com.clinica.citasdermatologicas.model.Especialidad;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EspecialidadRepository extends JpaRepository<Especialidad, Long> {
}