package com.clinica.citasdermatologicas.service;

import com.clinica.citasdermatologicas.model.Usuario;
import com.clinica.citasdermatologicas.repository.UsuarioRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;

@Service
public class UsuarioGestionService {

    public static final List<String> ROLES = List.of("ADMIN", "DOCTOR", "RECEPCIONISTA");
    private static final Pattern USERNAME = Pattern.compile("^[A-Za-z0-9._-]{4,30}$");

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder encoder;

    public UsuarioGestionService(UsuarioRepository usuarioRepository, PasswordEncoder encoder) {
        this.usuarioRepository = usuarioRepository;
        this.encoder = encoder;
    }

    public List<Usuario> listar() {
        return usuarioRepository.findAll();
    }

    /** Devuelve el mensaje de error, o null si la contraseña cumple la política. */
    public static String errorPassword(String pw) {
        if (pw == null || pw.length() < 8) return "La contraseña debe tener al menos 8 caracteres.";
        if (!pw.matches(".*[A-Za-z].*") || !pw.matches(".*\\d.*"))
            return "La contraseña debe incluir letras y números.";
        return null;
    }

    public Map<String, String> validarNuevo(String username, String password, String rol) {
        Map<String, String> errores = new LinkedHashMap<>();
        if (username == null || !USERNAME.matcher(username.trim()).matches()) {
            errores.put("username", "El usuario debe tener de 4 a 30 caracteres (letras, números, punto, guion).");
        } else if (usuarioRepository.existsByUsername(username.trim())) {
            errores.put("username", "Ya existe un usuario con ese nombre.");
        }
        String errPw = errorPassword(password);
        if (errPw != null) errores.put("password", errPw);
        if (rol == null || !ROLES.contains(rol)) errores.put("rol", "Selecciona un rol válido.");
        return errores;
    }

    public void crear(String username, String password, String rol) {
        Usuario u = new Usuario();
        u.setUsername(username);
        u.setPassword(encoder.encode(password));
        u.setRol(rol);
        usuarioRepository.save(u);
    }

    /** Devuelve un mensaje de error o null si se eliminó. */
    public String eliminar(Long id, String usernameActual) {
        Usuario u = usuarioRepository.findById(id).orElse(null);
        if (u == null) return "El usuario no existe.";
        if (u.getUsername().equals(usernameActual)) return "No puedes eliminar tu propio usuario.";
        usuarioRepository.delete(u);
        return null;
    }

    /** Devuelve un mensaje de error o null si se cambió. */
    public String cambiarPassword(String username, String actual, String nueva) {
        Usuario u = usuarioRepository.findByUsername(username).orElse(null);
        if (u == null) return "Usuario no encontrado.";
        if (!encoder.matches(actual, u.getPassword())) return "La contraseña actual es incorrecta.";
        String err = errorPassword(nueva);
        if (err != null) return err;
        if (encoder.matches(nueva, u.getPassword())) return "La nueva contraseña debe ser distinta de la actual.";
        u.setPassword(encoder.encode(nueva));
        usuarioRepository.save(u);
        return null;
    }
}