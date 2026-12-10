package com.clinica.citasdermatologicas.repository;

import com.clinica.citasdermatologicas.model.HorarioDoctor;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface HorarioDoctorRepository extends JpaRepository<HorarioDoctor, Long> {
    Optional<HorarioDoctor> findByDoctorIdAndDiaSemana(Long doctorId, Integer diaSemana);
    boolean existsByDoctorIdAndDiaSemana(Long doctorId, Integer diaSemana);
    boolean existsByDoctorIdAndDiaSemanaAndIdNot(Long doctorId, Integer diaSemana, Long id);
    List<HorarioDoctor> findAllByOrderByDoctorNombreAscDiaSemanaAsc();
    void deleteByDoctorId(Long doctorId);
}