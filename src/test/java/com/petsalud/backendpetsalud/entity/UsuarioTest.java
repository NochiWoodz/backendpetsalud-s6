package com.petsalud.backendpetsalud.entity;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.ArrayList;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Pruebas unitarias de la entidad Usuario (Semana 4): creacion, datos obligatorios,
 * roles autorizados para vender y relacion con Venta. No requieren Spring ni base de datos.
 */
class UsuarioTest {

    private Usuario usuarioCompleto() {
        return Usuario.builder()
                .id(1L)
                .email("juan.perez@example.com")
                .password("password123")
                .nombre("Juan")
                .apellido("Perez")
                .telefono("1234567890")
                .direccion("Calle Falsa 123")
                .rol(Rol.CLIENTE)
                .build();
    }

    static Stream<Arguments> usuariosIncompletos() {
        return Stream.of(
                Arguments.of("nombre nulo", Usuario.builder().email("a@b.cl").apellido("Perez").direccion("Calle 1").rol(Rol.CLIENTE).build()),
                Arguments.of("apellido vacio", Usuario.builder().email("a@b.cl").nombre("Juan").apellido("").direccion("Calle 1").rol(Rol.CLIENTE).build()),
                Arguments.of("email nulo", Usuario.builder().nombre("Juan").apellido("Perez").direccion("Calle 1").rol(Rol.CLIENTE).build()),
                Arguments.of("direccion en blanco", Usuario.builder().email("a@b.cl").nombre("Juan").apellido("Perez").direccion("   ").rol(Rol.CLIENTE).build())
        );
    }

    @Test
    @DisplayName("crearUsuario_conBuilder_asignaTodasLasPropiedades")
    void crearUsuario_conBuilder_asignaTodasLasPropiedades() {
        // Arrange + Act
        Usuario usuario = usuarioCompleto();

        // Assert
        assertNotNull(usuario);
        assertAll(
                () -> assertEquals("juan.perez@example.com", usuario.getEmail()),
                () -> assertEquals("password123", usuario.getPassword()),
                () -> assertEquals("Juan", usuario.getNombre()),
                () -> assertEquals("Perez", usuario.getApellido()),
                () -> assertEquals("1234567890", usuario.getTelefono()),
                () -> assertEquals("Calle Falsa 123", usuario.getDireccion()),
                () -> assertEquals(Rol.CLIENTE, usuario.getRol())
        );
    }

    @Test
    @DisplayName("tieneDatosCompletos_conTodosLosCampos_retornaTrue")
    void tieneDatosCompletos_conTodosLosCampos_retornaTrue() {
        assertTrue(usuarioCompleto().tieneDatosCompletos());
    }

    @ParameterizedTest(name = "tieneDatosCompletos con {0} retorna false")
    @MethodSource("usuariosIncompletos")
    void tieneDatosCompletos_conCampoFaltante_retornaFalse(String caso, Usuario usuario) {
        assertFalse(usuario.tieneDatosCompletos(), "Debe ser incompleto: " + caso);
    }

    @ParameterizedTest(name = "rol {0} puede realizar ventas = {1}")
    @CsvSource({"ADMIN,true", "CLIENTE,true", "VETERINARIO,false"})
    void puedeRealizarVentas_segunRol(Rol rol, boolean esperado) {
        Usuario usuario = usuarioCompleto();
        usuario.setRol(rol);

        assertEquals(esperado, usuario.puedeRealizarVentas());
    }

    @Test
    @DisplayName("puedeRealizarVentas_sinRol_retornaFalse")
    void puedeRealizarVentas_sinRol_retornaFalse() {
        Usuario usuario = usuarioCompleto();
        usuario.setRol(null);

        assertFalse(usuario.puedeRealizarVentas());
    }

    @Test
    @DisplayName("agregarVenta_conListaNula_creaListaYAsociaAmbosLados")
    void agregarVenta_conListaNula_creaListaYAsociaAmbosLados() {
        Usuario usuario = usuarioCompleto();
        Venta venta = new Venta();

        usuario.agregarVenta(venta);

        assertEquals(1, usuario.getVentas().size());
        // assertSame evita comparar con equals() recorriendo la relacion bidireccional
        assertSame(venta, usuario.getVentas().get(0));
        assertSame(usuario, venta.getUsuario());
    }

    @Test
    @DisplayName("agregarVenta_conListaExistente_agregaSinReemplazar")
    void agregarVenta_conListaExistente_agregaSinReemplazar() {
        Usuario usuario = usuarioCompleto();
        usuario.setVentas(new ArrayList<>());
        Venta primera = new Venta();
        Venta segunda = new Venta();

        usuario.agregarVenta(primera);
        usuario.agregarVenta(segunda);

        assertEquals(2, usuario.getVentas().size());
        assertSame(segunda, usuario.getVentas().get(1));
    }

    @Test
    @DisplayName("toString_conRelacionBidireccional_noDesbordaLaPila")
    void toString_conRelacionBidireccional_noDesbordaLaPila() {
        Usuario usuario = usuarioCompleto();
        usuario.agregarVenta(new Venta());

        // Sin @ToString.Exclude en Usuario.ventas esta llamada producia StackOverflowError
        assertDoesNotThrow(usuario::toString);
        assertDoesNotThrow(usuario::hashCode);
    }
}
