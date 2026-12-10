package com.clinica.citasdermatologicas.repository;

import com.clinica.citasdermatologicas.model.Consulta;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ConsultaRepository extends JpaRepository<Consulta, Long> {
    Optional<Consulta> findByCitaId(Long citaId);
    List<Consulta> findByCitaPacienteIdOrderByCitaFechaDescCitaHoraDesc(Long pacienteId);
}