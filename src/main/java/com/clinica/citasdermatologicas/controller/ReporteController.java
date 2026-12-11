package com.clinica.citasdermatologicas.controller;

import com.clinica.citasdermatologicas.model.Cita;
import com.clinica.citasdermatologicas.service.ReporteService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import com.clinica.citasdermatologicas.model.Calificacion;

import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.List;

@Controller
@RequestMapping("/reportes")
public class ReporteController {

    private final ReporteService reporteService;

    public ReporteController(ReporteService reporteService) {
        this.reporteService = reporteService;
    }

    private static LocalDate[] rango(LocalDate desde, LocalDate hasta) {
        LocalDate hoy = LocalDate.now();
        if (desde == null) desde = hoy.withDayOfMonth(1);
        if (hasta == null) hasta = hoy.withDayOfMonth(hoy.lengthOfMonth());
        if (hasta.isBefore(desde)) { LocalDate t = desde; desde = hasta; hasta = t; }
        return new LocalDate[]{desde, hasta};
    }

    @GetMapping
    public String ver(@RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
                      @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta,
                      Model model) {
        LocalDate[] r = rango(desde, hasta);
        List<Cita> citas = reporteService.citasEntre(r[0], r[1]);
        List<Calificacion> califs = reporteService.calificaciones(r[0], r[1]);
        model.addAttribute("desde", r[0]);
        model.addAttribute("hasta", r[1]);
        model.addAttribute("total", citas.size());
        model.addAttribute("atendidas", reporteService.contar(citas, "Atendida"));
        model.addAttribute("canceladas", reporteService.contar(citas, "Cancelada"));
        model.addAttribute("ingresos", reporteService.ingresos(citas));
        model.addAttribute("porDoctor", reporteService.porDoctor(citas, califs));
        model.addAttribute("porCalificacion", reporteService.porCalificacion(citas, califs));
        model.addAttribute("porServicio", reporteService.porServicio(citas, califs));
        model.addAttribute("promedio", reporteService.promedio(califs));
        model.addAttribute("votos", califs.size());
        model.addAttribute("comentarios", reporteService.comentarios(califs));
        return "reportes/index";
    }

    @GetMapping("/csv")
    public ResponseEntity<byte[]> csv(@RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
                                      @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta) {
        LocalDate[] r = rango(desde, hasta);
        StringBuilder sb = new StringBuilder("\uFEFFid,fecha,hora,paciente,cedula,doctor,servicio,precio,estado\n");
        for (Cita c : reporteService.citasEntre(r[0], r[1])) {
            sb.append(c.getId()).append(',')
              .append(c.getFecha()).append(',')
              .append(c.getHora()).append(',')
              .append(esc(c.getPaciente().getNombre())).append(',')
              .append(esc(c.getPaciente().getCedula())).append(',')
              .append(esc(c.getDoctor().getNombre())).append(',')
              .append(esc(c.getServicio().getNombre())).append(',')
              .append(c.getServicio().getPrecio()).append(',')
              .append(esc(c.getEstado())).append('\n');
        }
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=\"citas_" + r[0] + "_a_" + r[1] + ".csv\"")
                .contentType(new MediaType("text", "csv", StandardCharsets.UTF_8))
                .body(sb.toString().getBytes(StandardCharsets.UTF_8));
    }

    // Escapa comillas y neutraliza fórmulas (=, +, -, @) para evitar inyección en Excel
    private static String esc(String s) {
        if (s == null) return "";
        String v = s;
        if (!v.isEmpty() && "=+-@".indexOf(v.charAt(0)) >= 0) v = "'" + v;
        return "\"" + v.replace("\"", "\"\"") + "\"";
    }
}