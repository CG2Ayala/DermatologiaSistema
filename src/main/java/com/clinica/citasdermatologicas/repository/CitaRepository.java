package com.clinica.citasdermatologicas.repository;

import java.util.List;
import com.clinica.citasdermatologicas.model.Cita;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Optional;

public interface CitaRepository extends JpaRepository<Cita, Long> {

    boolean existsByDoctorIdAndFechaAndHoraAndEstadoNot(
            Long doctorId, LocalDate fecha, LocalTime hora, String estado);

    boolean existsByDoctorIdAndFechaAndHoraAndEstadoNotAndIdNot(
            Long doctorId, LocalDate fecha, LocalTime hora, String estado, Long id);

    long countByEstado(String estado);

    long countByFecha(LocalDate fecha);
    
    List<Cita> findByDoctorIdAndFechaAndEstadoNot(Long doctorId, LocalDate fecha, String estado);
    Optional<Cita> findByTokenCalificacion(String token);
    List<Cita> findByFechaBetween(LocalDate desde, LocalDate hasta);
}