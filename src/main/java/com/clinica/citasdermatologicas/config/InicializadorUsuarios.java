package com.clinica.citasdermatologicas.config;

import com.clinica.citasdermatologicas.model.Usuario;
import com.clinica.citasdermatologicas.repository.UsuarioRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class InicializadorUsuarios {

    @Bean
    CommandLineRunner crearUsuario(
            UsuarioRepository repository,
            PasswordEncoder encoder) {

        return args -> {
            if (repository.findByUsername("admin").isEmpty()) {
                Usuario usuario = new Usuario();
                usuario.setUsername("admin");
                usuario.setPassword(encoder.encode("Clinica2026!"));
                usuario.setRol("ADMIN");
                repository.save(usuario);
            }
        };
    }
}