package com.petsalud.backendpetsalud.entity;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

/** Pruebas unitarias de las reglas de estado de Cita. */
class CitaTest {

    private Cita citaConEstado(String estado) {
        return Cita.builder().id(1L).estado(estado).motivo("Control").build();
    }

    @ParameterizedTest
    @ValueSource(strings = {"Agendada", "Cancelada", "Completada"})
    @DisplayName("esEstadoValido_estadosConocidos_retornaTrue")
    void esEstadoValido_estadosConocidos_retornaTrue(String estado) {
        assertTrue(Cita.esEstadoValido(estado));
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(strings = {"", "agendada", "Pendiente", "Otro"})
    @DisplayName("esEstadoValido_estadosInvalidos_retornaFalse")
    void esEstadoValido_estadosInvalidos_retornaFalse(String estado) {
        assertFalse(Cita.esEstadoValido(estado));
    }

    @Test
    @DisplayName("cancelar_citaAgendada_cambiaEstadoACancelada")
    void cancelar_citaAgendada_cambiaEstadoACancelada() {
        Cita cita = citaConEstado(Cita.ESTADO_AGENDADA);
        cita.cancelar();
        assertEquals(Cita.ESTADO_CANCELADA, cita.getEstado());
    }

    @Test
    @DisplayName("completar_citaAgendada_cambiaEstadoACompletada")
    void completar_citaAgendada_cambiaEstadoACompletada() {
        Cita cita = citaConEstado(Cita.ESTADO_AGENDADA);
        cita.completar();
        assertEquals(Cita.ESTADO_COMPLETADA, cita.getEstado());
    }

    @ParameterizedTest
    @ValueSource(strings = {"Cancelada", "Completada"})
    @DisplayName("cancelar_citaNoAgendada_lanzaIllegalStateException")
    void cancelar_citaNoAgendada_lanzaIllegalStateException(String estado) {
        Cita cita = citaConEstado(estado);
        IllegalStateException ex = assertThrows(IllegalStateException.class, cita::cancelar);
        assertTrue(ex.getMessage().contains("cancelar"));
        assertEquals(estado, cita.getEstado());
    }

    @ParameterizedTest
    @ValueSource(strings = {"Cancelada", "Completada"})
    @DisplayName("completar_citaNoAgendada_lanzaIllegalStateException")
    void completar_citaNoAgendada_lanzaIllegalStateException(String estado) {
        Cita cita = citaConEstado(estado);
        assertThrows(IllegalStateException.class, cita::completar);
        assertEquals(estado, cita.getEstado());
    }

    @Test
    @DisplayName("estaAgendada_estadoNulo_retornaFalse")
    void estaAgendada_estadoNulo_retornaFalse() {
        assertFalse(citaConEstado(null).estaAgendada());
        assertTrue(citaConEstado(Cita.ESTADO_AGENDADA).estaAgendada());
    }
}
