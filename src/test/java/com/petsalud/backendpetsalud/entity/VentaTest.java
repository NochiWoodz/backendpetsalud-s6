package com.petsalud.backendpetsalud.entity;

import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Pruebas de la entidad Venta: calculo del total y validacion de las relaciones
 * Venta-Usuario (ManyToOne / OneToMany) y Venta-Producto (ManyToMany).
 */
class VentaTest {

    private Producto producto(long id, String precio) {
        return Producto.builder().id(id).nombre("Producto " + id).precio(new BigDecimal(precio)).stock(10).build();
    }

    // ---------- Calculo del total ----------

    @Test
    @DisplayName("calcularTotal_conVariosProductos_sumaLosPrecios")
    void calcularTotal_conVariosProductos_sumaLosPrecios() {
        Venta venta = Venta.builder()
                .productos(List.of(producto(1, "1000.50"), producto(2, "2000.25"), producto(3, "500")))
                .build();

        assertThat(venta.calcularTotal()).isEqualByComparingTo("3500.75");
    }

    @Test
    @DisplayName("calcularTotal_sinProductos_retornaCero")
    void calcularTotal_sinProductos_retornaCero() {
        assertAll(
                () -> assertThat(Venta.builder().productos(List.of()).build().calcularTotal()).isEqualByComparingTo("0"),
                () -> assertThat(new Venta().calcularTotal()).isEqualByComparingTo("0")
        );
    }

    @Test
    @DisplayName("agregarProducto_conListaNula_creaListaYActualizaTotal")
    void agregarProducto_conListaNula_creaListaYActualizaTotal() {
        Venta venta = new Venta();

        venta.agregarProducto(producto(1, "1990"));
        venta.agregarProducto(producto(2, "10"));

        assertEquals(2, venta.getProductos().size());
        assertThat(venta.calcularTotal()).isEqualByComparingTo("2000");
    }

    // ---------- Relacion Venta - Usuario ----------

    @Test
    @DisplayName("relacionVentaUsuario_sinCicloDeNavegacion_ambosLadosCoinciden")
    void relacionVentaUsuario_ambosLadosCoinciden() {
        Usuario usuario = Usuario.builder().id(7L).nombre("Ana").build();
        Venta venta = Venta.builder().id(1L).build();

        usuario.agregarVenta(venta);

        assertSame(usuario, venta.getUsuario());
        assertSame(venta, usuario.getVentas().get(0));
        assertEquals(7L, venta.getUsuario().getId());
    }

    @Test
    @DisplayName("mapeoJpa_ventaUsuario_esManyToOneConUsuarioId")
    void mapeoJpa_ventaUsuario_esManyToOneConUsuarioId() throws NoSuchFieldException {
        var campo = Venta.class.getDeclaredField("usuario");

        assertNotNull(campo.getAnnotation(ManyToOne.class));
        assertEquals("usuario_id", campo.getAnnotation(JoinColumn.class).name());
    }

    @Test
    @DisplayName("mapeoJpa_usuarioVentas_esOneToManyMappedByUsuario")
    void mapeoJpa_usuarioVentas_esOneToManyMappedByUsuario() throws NoSuchFieldException {
        var campo = Usuario.class.getDeclaredField("ventas");

        assertEquals("usuario", campo.getAnnotation(OneToMany.class).mappedBy());
    }

    // ---------- Relacion Venta - Producto ----------

    @Test
    @DisplayName("mapeoJpa_ventaProductos_esManyToManyConTablaIntermedia")
    void mapeoJpa_ventaProductos_esManyToManyConTablaIntermedia() throws NoSuchFieldException {
        var campo = Venta.class.getDeclaredField("productos");
        JoinTable tabla = campo.getAnnotation(JoinTable.class);

        assertNotNull(campo.getAnnotation(ManyToMany.class));
        assertAll(
                () -> assertEquals("venta_productos", tabla.name()),
                () -> assertEquals("venta_id", tabla.joinColumns()[0].name()),
                () -> assertEquals("producto_id", tabla.inverseJoinColumns()[0].name())
        );
    }

    @Test
    @DisplayName("relacionVentaProducto_cadaProductoVendidoQuedaAsociadoALaVenta")
    void relacionVentaProducto_cadaProductoVendidoQuedaAsociadoALaVenta() {
        Producto alimento = producto(1, "15000");
        Producto juguete = producto(2, "4500");
        Venta venta = Venta.builder().productos(List.of(alimento, juguete)).build();

        assertEquals(2, venta.getProductos().size());
        assertSame(alimento, venta.getProductos().get(0));
        assertSame(juguete, venta.getProductos().get(1));
    }
}
