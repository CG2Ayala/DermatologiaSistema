package com.clinica.citasdermatologicas.config;
import com.clinica.citasdermatologicas.model.Doctor;
import com.clinica.citasdermatologicas.model.Especialidad;
import com.clinica.citasdermatologicas.model.Servicio;
import com.clinica.citasdermatologicas.repository.DoctorRepository;
import com.clinica.citasdermatologicas.repository.EspecialidadRepository;
import com.clinica.citasdermatologicas.repository.ServicioRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.math.BigDecimal;

@Configuration
public class InicializadorCatalogos {

    @Bean
    CommandLineRunner crearCatalogos(EspecialidadRepository esp, DoctorRepository doc, ServicioRepository srv) {
        return args -> {
            if (esp.count() == 0) {
                Especialidad clinica = esp.save(new Especialidad("Dermatología clínica"));
                Especialidad estetica = esp.save(new Especialidad("Dermatología estética"));
                Especialidad pediatrica = esp.save(new Especialidad("Dermatología pediátrica"));

                doc.save(new Doctor("Dra. María Torres", clinica));
                doc.save(new Doctor("Dr. Luis Paredes", clinica));
                doc.save(new Doctor("Dra. Andrea Vélez", estetica));
                doc.save(new Doctor("Dr. Carlos Mena", estetica));
                doc.save(new Doctor("Dra. Sofía Ruiz", pediatrica));
            }
            if (srv.count() == 0) {
                crear(srv, "Consulta dermatológica", "30.00", 30);
                crear(srv, "Limpieza facial", "45.00", 60);
                crear(srv, "Limpieza profunda", "65.00", 90);
            }
        };
    }

    private void crear(ServicioRepository srv, String nombre, String precio, int minutos) {
        Servicio s = new Servicio();
        s.setNombre(nombre);
        s.setPrecio(new BigDecimal(precio));
        s.setDuracionMinutos(minutos);
        srv.save(s);
    }
}