package com.clinica.citasdermatologicas.service;

import com.clinica.citasdermatologicas.model.Paciente;
import com.clinica.citasdermatologicas.repository.PacienteRepository;
import org.springframework.stereotype.Service;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.regex.Pattern;

@Service
public class PacienteService {

    private static final Pattern CORREO = Pattern.compile("^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+$");
    private static final Pattern TELEFONO = Pattern.compile("^\\d{7,10}$");

    private final PacienteRepository pacienteRepository;

    public PacienteService(PacienteRepository pacienteRepository) {
        this.pacienteRepository = pacienteRepository;
    }

    public List<Paciente> listar() { return pacienteRepository.findAll(); }
    public Optional<Paciente> buscarPorId(Long id) { return pacienteRepository.findById(id); }
    public void eliminar(Long id) { pacienteRepository.deleteById(id); }

    // Validación en BACK-END (la cédula es el dato sensible)
    public Map<String, String> validar(Paciente p) {
        Map<String, String> errores = new LinkedHashMap<>();

        if (p.getNombre() == null || p.getNombre().isBlank()) {
            errores.put("nombre", "El nombre es obligatorio.");
        }

        String cedula = p.getCedula() == null ? "" : p.getCedula().trim();
        if (!cedulaEcuatorianaValida(cedula)) {
            errores.put("cedula", "La cédula no es válida (cédula ecuatoriana de 10 dígitos).");
        } else {
            boolean duplicada = p.getId() == null
                    ? pacienteRepository.existsByCedula(cedula)
                    : pacienteRepository.existsByCedulaAndIdNot(cedula, p.getId());
            if (duplicada) {
                errores.put("cedula", "Ya existe un paciente registrado con esa cédula.");
            }
        }

        if (p.getTelefono() == null || !TELEFONO.matcher(p.getTelefono().trim()).matches()) {
            errores.put("telefono", "El teléfono debe tener entre 7 y 10 dígitos.");
        }
        if (p.getCorreo() == null || !CORREO.matcher(p.getCorreo().trim()).matches()) {
            errores.put("correo", "El correo electrónico no es válido.");
        }
        return errores;
    }

    public Paciente guardar(Paciente p) {
        p.setNombre(p.getNombre().trim());
        p.setCedula(p.getCedula().trim());
        p.setTelefono(p.getTelefono().trim());
        p.setCorreo(p.getCorreo().trim().toLowerCase());
        return pacienteRepository.save(p);
    }

    // Algoritmo oficial módulo 10 de la cédula ecuatoriana
    static boolean cedulaEcuatorianaValida(String cedula) {
        if (cedula == null || !cedula.matches("\\d{10}")) return false;
        int provincia = Integer.parseInt(cedula.substring(0, 2));
        if (!((provincia >= 1 && provincia <= 24) || provincia == 30)) return false;
        if (cedula.charAt(2) - '0' >= 6) return false;
        int suma = 0;
        for (int i = 0; i < 9; i++) {
            int d = (cedula.charAt(i) - '0') * (i % 2 == 0 ? 2 : 1);
            if (d > 9) d -= 9;
            suma += d;
        }
        return (10 - (suma % 10)) % 10 == cedula.charAt(9) - '0';
    }

        public List<Paciente> buscar(String q) {
        if (q == null || q.isBlank()) return listar();
        String t = q.trim().toLowerCase();
        return pacienteRepository.findAll().stream()
                .filter(p -> p.getNombre().toLowerCase().contains(t) || p.getCedula().contains(t))
                .toList();
    }
}