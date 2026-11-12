package com.clinica.citasdermatologicas.repository;

import com.clinica.citasdermatologicas.model.Doctor;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface DoctorRepository extends JpaRepository<Doctor, Long> {
    List<Doctor> findByEspecialidadIdOrderByNombre(Long especialidadId);
}