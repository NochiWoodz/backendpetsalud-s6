package com.petsalud.backendpetsalud.entity;


import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Entity
@Table(name = "productos")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Producto {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String nombre;

    private String descripcion;

    private BigDecimal precio;

    private Integer stock;

    private String categoria;

    // Reglas de dominio

    public boolean tieneStock() {
        return stock != null && stock > 0;
    }

    public boolean tienePrecioValido() {
        return precio != null && precio.signum() >= 0;
    }

    /** Descuenta una unidad de stock; falla si no hay unidades disponibles. */
    public void descontarStock() {
        if (!tieneStock()) {
            throw new IllegalStateException("El producto " + nombre + " no tiene stock disponible");
        }
        stock = stock - 1;
    }
}
