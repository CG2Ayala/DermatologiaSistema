
package com.clinica.citasdermatologicas.model;

import jakarta.persistence.*;

@Entity //Representa una tabla en PostgreSQL
@Table(name = "pacientes")
public class Paciente {

    @Id //PK
    @GeneratedValue(strategy = GenerationType.IDENTITY) //Se genera automaticamente
    private Long id;

    @Column(nullable = false) //No permite guardar valores nulos
    private String nombre;

    @Column(nullable = false, unique = true, length = 10) //UNIQUE
    private String cedula;

    @Column(nullable = false)
    private String telefono;

    @Column(nullable = false)
    private String correo;

    public Paciente() {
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

    public String getCedula() {
        return cedula;
    }

    public void setCedula(String cedula) {
        this.cedula = cedula;
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        this.telefono = telefono;
    }

    public String getCorreo() {
        return correo;
    }

    public void setCorreo(String correo) {
        this.correo = correo;
    }
}
