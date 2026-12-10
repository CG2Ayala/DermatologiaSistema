package com.clinica.citasdermatologicas.config;

import com.clinica.citasdermatologicas.model.Doctor;
import com.clinica.citasdermatologicas.model.HorarioDoctor;
import com.clinica.citasdermatologicas.repository.DoctorRepository;
import com.clinica.citasdermatologicas.repository.HorarioDoctorRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.LocalTime;

@Configuration
public class InicializadorHorarios {

    @Bean
    CommandLineRunner crearHorarios(DoctorRepository doctores, HorarioDoctorRepository horarios) {
        return args -> {
            for (Doctor d : doctores.findAll()) {
                // Completa horarios faltantes también para doctores creados
                // después del primer arranque de la aplicación.
                for (int dia = 1; dia <= 5; dia++) {
                    if (!horarios.existsByDoctorIdAndDiaSemana(d.getId(), dia)) {
                        crear(horarios, d, dia, LocalTime.of(8, 0), LocalTime.of(17, 0));
                    }
                }
                if (!horarios.existsByDoctorIdAndDiaSemana(d.getId(), 6)) {
                    crear(horarios, d, 6, LocalTime.of(8, 0), LocalTime.of(12, 0));
                }
            }
        };
    }

    private void crear(HorarioDoctorRepository repo, Doctor d, int dia, LocalTime ini, LocalTime fin) {
        HorarioDoctor h = new HorarioDoctor();
        h.setDoctor(d);
        h.setDiaSemana(dia);
        h.setHoraInicio(ini);
        h.setHoraFin(fin);
        repo.save(h);
    }
}
