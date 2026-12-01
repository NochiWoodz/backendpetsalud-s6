package com.petsalud.backendpetsalud.entity;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

/** Pruebas de Rol y de las validaciones basicas de Usuario agregadas en la Semana 5. */
class RolYUsuarioS5Test {

    @ParameterizedTest
    @ValueSource(strings = {"CLIENTE", "VETERINARIO", "ADMIN"})
    @DisplayName("esValido_rolesDefinidos_retornaTrue")
    void esValido_rolesDefinidos_retornaTrue(String nombre) {
        assertTrue(Rol.esValido(nombre));
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"cliente", "SUPERUSER", "Proveedor"})
    @DisplayName("esValido_rolesNoDefinidos_retornaFalse")
    void esValido_rolesNoDefinidos_retornaFalse(String nombre) {
        assertFalse(Rol.esValido(nombre));
    }

    @ParameterizedTest
    @CsvSource({
            "a@b.cl, Ana, CLIENTE, true",
            "a@b.cl, Ana, , false",
            "' ', Ana, CLIENTE, false",
            "a@b.cl, ' ', CLIENTE, false"
    })
    @DisplayName("tieneDatosBasicosValidos_segunEmailNombreYRol_retornaEsperado")
    void tieneDatosBasicosValidos_segunEmailNombreYRol_retornaEsperado(String email, String nombre, Rol rol, boolean esperado) {
        Usuario usuario = Usuario.builder().email(email).nombre(nombre).rol(rol).build();
        assertEquals(esperado, usuario.tieneDatosBasicosValidos());
    }

    @Test
    @DisplayName("esVeterinarioYPuedeTenerMascotas_segunRol_distinguenRoles")
    void esVeterinarioYPuedeTenerMascotas_segunRol_distinguenRoles() {
        Usuario vet = Usuario.builder().rol(Rol.VETERINARIO).build();
        Usuario cliente = Usuario.builder().rol(Rol.CLIENTE).build();
        Usuario admin = Usuario.builder().rol(Rol.ADMIN).build();
        Usuario sinRol = new Usuario();

        assertTrue(vet.esVeterinario());
        assertFalse(cliente.esVeterinario());
        assertFalse(sinRol.esVeterinario());
        assertTrue(cliente.puedeTenerMascotas());
        assertFalse(vet.puedeTenerMascotas());
        assertFalse(admin.puedeTenerMascotas());
    }
}
