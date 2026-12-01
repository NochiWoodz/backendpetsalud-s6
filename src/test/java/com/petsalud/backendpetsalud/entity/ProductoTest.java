package com.petsalud.backendpetsalud.entity;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class ProductoTest {

    private Producto producto(Integer stock, BigDecimal precio) {
        return Producto.builder().id(1L).nombre("Alimento perro 10kg").precio(precio).stock(stock).categoria("Alimentos").build();
    }

    @ParameterizedTest(name = "stock {0} -> tieneStock = {1}")
    @CsvSource({"5,true", "1,true", "0,false", "-3,false"})
    void tieneStock_segunUnidadesDisponibles(int stock, boolean esperado) {
        assertEquals(esperado, producto(stock, BigDecimal.TEN).tieneStock());
    }

    @Test
    @DisplayName("tieneStock_conStockNulo_retornaFalse")
    void tieneStock_conStockNulo_retornaFalse() {
        assertFalse(producto(null, BigDecimal.TEN).tieneStock());
    }

    @Test
    @DisplayName("tienePrecioValido_conPrecioNuloONegativo_retornaFalse")
    void tienePrecioValido_conPrecioNuloONegativo_retornaFalse() {
        assertAll(
                () -> assertTrue(producto(1, new BigDecimal("1500")).tienePrecioValido()),
                () -> assertTrue(producto(1, BigDecimal.ZERO).tienePrecioValido()),
                () -> assertFalse(producto(1, new BigDecimal("-1")).tienePrecioValido()),
                () -> assertFalse(producto(1, null).tienePrecioValido())
        );
    }

    @Test
    @DisplayName("descontarStock_conStock_restaUnaUnidad")
    void descontarStock_conStock_restaUnaUnidad() {
        Producto producto = producto(3, BigDecimal.TEN);

        producto.descontarStock();

        assertEquals(2, producto.getStock());
    }

    @Test
    @DisplayName("descontarStock_sinStock_lanzaExcepcionYNoModificaStock")
    void descontarStock_sinStock_lanzaExcepcionYNoModificaStock() {
        Producto producto = producto(0, BigDecimal.TEN);

        IllegalStateException ex = assertThrows(IllegalStateException.class, producto::descontarStock);

        assertTrue(ex.getMessage().contains("Alimento perro 10kg"));
        assertEquals(0, producto.getStock());
    }
}
