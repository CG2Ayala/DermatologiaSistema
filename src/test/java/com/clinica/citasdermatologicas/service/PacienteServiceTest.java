package com.clinica.citasdermatologicas.service;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PacienteServiceTest {

    @Test
    void aceptaCedulasValidas() {
        assertTrue(PacienteService.cedulaEcuatorianaValida("1710034065"));
        assertTrue(PacienteService.cedulaEcuatorianaValida("1751097294"));
    }

    @Test
    void rechazaDigitoVerificadorIncorrecto() {
        assertFalse(PacienteService.cedulaEcuatorianaValida("1710034066"));
        assertFalse(PacienteService.cedulaEcuatorianaValida("1751097296"));
    }

    @Test
    void rechazaFormatoInvalido() {
        assertFalse(PacienteService.cedulaEcuatorianaValida(null));
        assertFalse(PacienteService.cedulaEcuatorianaValida(""));
        assertFalse(PacienteService.cedulaEcuatorianaValida("12345"));
        assertFalse(PacienteService.cedulaEcuatorianaValida("abcdefghij"));
        assertFalse(PacienteService.cedulaEcuatorianaValida("17100340651"));
    }

    @Test
    void rechazaProvinciaYTercerDigitoInvalidos() {
        assertFalse(PacienteService.cedulaEcuatorianaValida("9910034065"));
        assertFalse(PacienteService.cedulaEcuatorianaValida("1760034065"));
    }
}