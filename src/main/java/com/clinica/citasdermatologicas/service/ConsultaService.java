package com.clinica.citasdermatologicas.service;

import com.clinica.citasdermatologicas.model.Cita;
import com.clinica.citasdermatologicas.model.Consulta;
import com.clinica.citasdermatologicas.repository.CitaRepository;
import com.clinica.citasdermatologicas.repository.ConsultaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
public class ConsultaService {

    private final ConsultaRepository consultaRepository;
    private final CitaRepository citaRepository;

    public ConsultaService(ConsultaRepository consultaRepository, CitaRepository citaRepository) {
        this.consultaRepository = consultaRepository;
        this.citaRepository = citaRepository;
    }

    public Optional<Consulta> buscarPorCita(Long citaId) {
        return consultaRepository.findByCitaId(citaId);
    }

    public List<Consulta> historial(Long pacienteId) {
        return consultaRepository.findByCitaPacienteIdOrderByCitaFechaDescCitaHoraDesc(pacienteId);
    }

    public Map<String, String> validar(Consulta c) {
        Map<String, String> errores = new LinkedHashMap<>();
        if (c.getMotivo() == null || c.getMotivo().isBlank()) {
            errores.put("motivo", "El motivo de consulta es obligatorio.");
        }
        if (c.getDiagnostico() == null || c.getDiagnostico().isBlank()) {
            errores.put("diagnostico", "El diagnóstico es obligatorio.");
        }
        return errores;
    }

    // Guarda la consulta y marca la cita como "Atendida" en una sola transacción
    @Transactional
    public Consulta guardar(Consulta c) {
        Consulta guardada = consultaRepository.save(c);
        Cita cita = c.getCita();
        cita.setEstado("Atendida");
        citaRepository.save(cita);
        return guardada;
    }
}