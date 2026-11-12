package com.clinica.citasdermatologicas.repository;

import com.clinica.citasdermatologicas.model.Paciente;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PacienteRepository extends JpaRepository<Paciente, Long> {
    boolean existsByCedula(String cedula);
    boolean existsByCedulaAndIdNot(String cedula, Long id);
}