package com.petsalud.backendpetsalud.entity;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.*;

/** Pruebas unitarias de las reglas de dominio de Mascota y de la relacion Usuario-Mascota. */
class MascotaTest {

    private Usuario cliente() {
        return Usuario.builder().id(1L).email("ana@petsalud.cl").nombre("Ana").rol(Rol.CLIENTE).build();
    }

    @ParameterizedTest
    @CsvSource({
            "Firulais, Perro, true",
            "Michi, Gato, true",
            "' ', Perro, false",
            "Firulais, ' ', false"
    })
    @DisplayName("tieneDatosValidos_segunNombreYEspecie_retornaEsperado")
    void tieneDatosValidos_segunNombreYEspecie_retornaEsperado(String nombre, String especie, boolean esperado) {
        Mascota mascota = Mascota.builder().nombre(nombre).especie(especie).build();
        assertEquals(esperado, mascota.tieneDatosValidos());
    }

    @Test
    @DisplayName("tieneDatosValidos_camposNulos_retornaFalse")
    void tieneDatosValidos_camposNulos_retornaFalse() {
        assertFalse(new Mascota().tieneDatosValidos());
    }

    @Test
    @DisplayName("tienePropietario_propietarioPersistido_retornaTrue")
    void tienePropietario_propietarioPersistido_retornaTrue() {
        Mascota mascota = Mascota.builder().nombre("Rex").especie("Perro").propietario(cliente()).build();
        assertTrue(mascota.tienePropietario());
    }

    @Test
    @DisplayName("tienePropietario_sinPropietarioOSinId_retornaFalse")
    void tienePropietario_sinPropietarioOSinId_retornaFalse() {
        Mascota sinPropietario = Mascota.builder().nombre("Rex").especie("Perro").build();
        Mascota propietarioSinId = Mascota.builder().nombre("Rex").especie("Perro")
                .propietario(Usuario.builder().email("x@y.cl").build()).build();
        assertFalse(sinPropietario.tienePropietario());
        assertFalse(propietarioSinId.tienePropietario());
    }

    @Test
    @DisplayName("agregarMascota_clienteYMascotaValida_asociaAmbosLados")
    void agregarMascota_clienteYMascotaValida_asociaAmbosLados() {
        Usuario usuario = cliente();
        Mascota mascota = Mascota.builder().nombre("Rex").especie("Perro").build();

        usuario.agregarMascota(mascota);

        assertEquals(1, usuario.getMascotas().size());
        assertSame(mascota, usuario.getMascotas().get(0));
        assertSame(usuario, mascota.getPropietario());
    }

    @Test
    @DisplayName("agregarMascota_usuarioNoCliente_lanzaIllegalStateException")
    void agregarMascota_usuarioNoCliente_lanzaIllegalStateException() {
        Usuario veterinario = Usuario.builder().id(2L).email("vet@petsalud.cl").nombre("Vet").rol(Rol.VETERINARIO).build();
        Mascota mascota = Mascota.builder().nombre("Rex").especie("Perro").build();

        assertThrows(IllegalStateException.class, () -> veterinario.agregarMascota(mascota));
        assertNull(mascota.getPropietario());
    }

    @Test
    @DisplayName("agregarMascota_mascotaInvalida_lanzaIllegalArgumentException")
    void agregarMascota_mascotaInvalida_lanzaIllegalArgumentException() {
        Usuario usuario = cliente();
        Mascota invalida = Mascota.builder().nombre("").especie("Perro").build();

        assertThrows(IllegalArgumentException.class, () -> usuario.agregarMascota(invalida));
        assertTrue(usuario.getMascotas() == null || usuario.getMascotas().isEmpty());
    }

    @Test
    @DisplayName("toString_relacionBidireccional_noProvocaStackOverflow")
    void toString_relacionBidireccional_noProvocaStackOverflow() {
        Usuario usuario = cliente();
        Mascota mascota = Mascota.builder().nombre("Rex").especie("Perro").build();
        usuario.agregarMascota(mascota);

        assertDoesNotThrow(usuario::toString);
        assertDoesNotThrow(mascota::toString);
        assertDoesNotThrow(mascota::hashCode);
    }
}
