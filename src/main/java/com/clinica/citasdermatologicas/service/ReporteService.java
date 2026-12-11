package com.clinica.citasdermatologicas.service;

import com.clinica.citasdermatologicas.model.Calificacion;
import com.clinica.citasdermatologicas.model.Cita;
import com.clinica.citasdermatologicas.repository.CalificacionRepository;
import com.clinica.citasdermatologicas.repository.CitaRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.TreeMap;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class ReporteService {

    public static class Fila {
        private final String nombre;
        private final long total;
        private final long atendidas;
        private final BigDecimal ingresos;
        private final Double promedio;
        private final long votos;

        public Fila(String nombre, long total, long atendidas, BigDecimal ingresos, Double promedio, long votos) {
            this.nombre = nombre; this.total = total; this.atendidas = atendidas;
            this.ingresos = ingresos; this.promedio = promedio;
            this.votos = votos;
        }
        public String getNombre() { return nombre; }
        public long getTotal() { return total; }
        public long getAtendidas() { return atendidas; }
        public BigDecimal getIngresos() { return ingresos; }
        public Double getPromedio() { return promedio; }
        public long getVotos() { return votos; }
    }

    private final CitaRepository citaRepository;
    private final CalificacionRepository calificacionRepository;

    public ReporteService(CitaRepository citaRepository, CalificacionRepository calificacionRepository) {
        this.citaRepository = citaRepository;
        this.calificacionRepository = calificacionRepository;
    }

    public List<Cita> citasEntre(LocalDate desde, LocalDate hasta) {
        return citaRepository.findByFechaBetween(desde, hasta).stream()
                .sorted((a, b) -> {
                    int c = a.getFecha().compareTo(b.getFecha());
                    return c != 0 ? c : a.getHora().compareTo(b.getHora());
                }).toList();
    }

    public List<Calificacion> calificaciones(LocalDate desde, LocalDate hasta) {
        return calificacionRepository.findByCitaFechaBetween(desde, hasta);
    }

    public Double promedio(List<Calificacion> califs) {
        return califs.isEmpty() ? null
                : califs.stream().mapToInt(Calificacion::getPuntaje).average().orElse(0);
    }

    public List<Calificacion> comentarios(List<Calificacion> califs) {
        return califs.stream()
                .filter(c -> c.getComentario() != null && !c.getComentario().isBlank())
                .sorted(Comparator.comparing(Calificacion::getFecha).reversed())
                .limit(10)
                .toList();
    }

    public long contar(List<Cita> citas, String estado) {
        return citas.stream().filter(c -> estado.equals(c.getEstado())).count();
    }

    public BigDecimal ingresos(List<Cita> citas) {
        return citas.stream()
                .filter(c -> "Atendida".equals(c.getEstado()))
                .map(c -> c.getServicio().getPrecio())
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public List<Fila> porDoctor(List<Cita> citas, List<Calificacion> califs) {
        return agrupar(citas, califs, c -> c.getDoctor().getNombre());
    }

public List<Fila> porCalificacion(List<Cita> citas, List<Calificacion> califs) {
    return porDoctor(citas, califs).stream().sorted(
                Comparator.comparing(Fila::getPromedio,Comparator.nullsLast(Comparator.reverseOrder()))
                    .thenComparing(Fila::getVotos, Comparator.reverseOrder())
                    .thenComparing(Fila::getNombre)).toList();
                }
    


    public List<Fila> porServicio(List<Cita> citas, List<Calificacion> califs) {
        return agrupar(citas, califs, c -> c.getServicio().getNombre());
    }

    private List<Fila> agrupar(List<Cita> citas, List<Calificacion> califs, Function<Cita, String> clave) {
        Map<Long, Integer> puntajes = califs.stream()
                .collect(Collectors.toMap(c -> c.getCita().getId(), Calificacion::getPuntaje, (a, b) -> a));
        Map<String, List<Cita>> grupos = citas.stream()
                .collect(Collectors.groupingBy(clave, TreeMap::new, Collectors.toList()));
        return grupos.entrySet().stream().map(e -> {
            List<Integer> ps = e.getValue().stream()
                    .map(c -> puntajes.get(c.getId()))
                    .filter(Objects::nonNull)
                    .toList();
            Double prom = ps.isEmpty() ? null : ps.stream().mapToInt(Integer::intValue).average().orElse(0);
            return new Fila(e.getKey(), e.getValue().size(), contar(e.getValue(), "Atendida"),
                    ingresos(e.getValue()), prom, ps.size());
        }).toList();
    }
}