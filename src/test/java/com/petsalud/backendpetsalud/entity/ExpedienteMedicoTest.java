package com.petsalud.backendpetsalud.entity;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

/** Pruebas de ExpedienteMedico: registros completos y acceso por veterinarios. */
class ExpedienteMedicoTest {

    private Usuario usuario(Rol rol) {
        return Usuario.builder().id(2L).email("vet@petsalud.cl").nombre("Vet").rol(rol).build();
    }

    private Mascota mascota() {
        return Mascota.builder().id(3L).nombre("Rex").especie("Perro").build();
    }

    private ExpedienteMedico completo() {
        return ExpedienteMedico.builder().fecha(LocalDateTime.now()).descripcion("Control anual")
                .diagnostico("Sano").tratamiento("Vacuna antirrabica")
                .mascota(mascota()).veterinario(usuario(Rol.VETERINARIO)).build();
    }

    @Test
    @DisplayName("estaCompleto_todosLosCampos_retornaTrue")
    void estaCompleto_todosLosCampos_retornaTrue() {
        assertTrue(completo().estaCompleto());
    }

    @ParameterizedTest(name = "descripcion=[{0}] diagnostico=[{1}] tratamiento=[{2}] -> incompleto")
    @CsvSource({
            "' ', Sano, Vacuna",
            "Control, ' ', Vacuna",
            "Control, Sano, ' '"
    })
    @DisplayName("estaCompleto_textoVacio_retornaFalse")
    void estaCompleto_textoVacio_retornaFalse(String descripcion, String diagnostico, String tratamiento) {
        ExpedienteMedico r = completo();
        r.setDescripcion(descripcion);
        r.setDiagnostico(diagnostico);
        r.setTratamiento(tratamiento);
        assertFalse(r.estaCompleto());
    }

    @Test
    @DisplayName("estaCompleto_camposNulos_retornaFalse")
    void estaCompleto_camposNulos_retornaFalse() {
        ExpedienteMedico sinTexto = completo();
        sinTexto.setDiagnostico(null);
        ExpedienteMedico sinMascota = completo();
        sinMascota.setMascota(null);
        ExpedienteMedico sinVeterinario = completo();
        sinVeterinario.setVeterinario(null);

        assertFalse(sinTexto.estaCompleto());
        assertFalse(sinMascota.estaCompleto());
        assertFalse(sinVeterinario.estaCompleto());
        assertFalse(new ExpedienteMedico().estaCompleto());
    }

    @ParameterizedTest
    @CsvSource({"VETERINARIO,true", "ADMIN,false", "CLIENTE,false"})
    @DisplayName("fueRegistradoPorVeterinario_segunRol_retornaEsperado")
    void fueRegistradoPorVeterinario_segunRol_retornaEsperado(Rol rol, boolean esperado) {
        ExpedienteMedico r = completo();
        r.setVeterinario(usuario(rol));
        assertEquals(esperado, r.fueRegistradoPorVeterinario());
    }

    @ParameterizedTest
    @CsvSource({"VETERINARIO,true", "ADMIN,true", "CLIENTE,false"})
    @DisplayName("puedeAccederAExpedientes_segunRol_soloVeterinarioYAdmin")
    void puedeAccederAExpedientes_segunRol_soloVeterinarioYAdmin(Rol rol, boolean esperado) {
        assertEquals(esperado, usuario(rol).puedeAccederAExpedientes());
        assertFalse(new Usuario().puedeAccederAExpedientes());
    }

    @Test
    @DisplayName("agregarExpediente_mascota_mantieneConsistenciaBidireccional")
    void agregarExpediente_mascota_mantieneConsistenciaBidireccional() {
        Mascota m = mascota();
        ExpedienteMedico r = completo();
        m.agregarExpediente(r);

        assertEquals(1, m.getExpedientesMedicos().size());
        assertSame(m, r.getMascota());
        assertDoesNotThrow(m::toString);
        assertDoesNotThrow(r::toString);
    }

    @Test
    @DisplayName("agregarCita_mascota_mantieneConsistenciaBidireccional")
    void agregarCita_mascota_mantieneConsistenciaBidireccional() {
        Mascota m = mascota();
        Cita c = Cita.builder().estado(Cita.ESTADO_AGENDADA).build();
        m.agregarCita(c);
        m.agregarCita(Cita.builder().estado(Cita.ESTADO_AGENDADA).build());

        assertEquals(2, m.getCitas().size());
        assertSame(m, c.getMascota());
    }
}
