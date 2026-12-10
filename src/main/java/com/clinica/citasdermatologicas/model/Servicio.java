package com.clinica.citasdermatologicas.model;

import jakarta.persistence.*;
import java.math.BigDecimal;


@Entity 
@Table(name = "servicios")
public class Servicio {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column (nullable = false, unique = true)
    private String nombre;

    @Column (nullable = false, precision = 8, scale = 2)
    private BigDecimal precio;

    @Column (nullable = false)
    private Integer duracionMinutos;

    public Servicio() {
    }

    public Long getId() {
        return id;    
    }
    
    public void setId(Long id) {
        this.id = id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public BigDecimal getPrecio() {
        return precio;
    }

    public void setPrecio(BigDecimal precio) {
        this.precio = precio;
    }

    public Integer getDuracionMinutos() {
        return duracionMinutos;
    }

    public void setDuracionMinutos(Integer duracionMinutos) {
        this.duracionMinutos = duracionMinutos;
    }
}
