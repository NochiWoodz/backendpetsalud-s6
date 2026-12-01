package com.petsalud.backendpetsalud.entity;


import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "expedientes_medicos")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ExpedienteMedico {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private LocalDateTime fecha;

    private String descripcion;

    private String diagnostico;

    private String tratamiento;

    // Relaciones
    @ManyToOne
    @JoinColumn(name = "mascota_id")
    private Mascota mascota;

    @ManyToOne
    @JoinColumn(name = "veterinario_id")
    private Usuario veterinario;

    // Reglas de dominio

    /** Registro completo: descripcion, diagnostico y tratamiento con texto, y mascota y veterinario asociados. */
    public boolean estaCompleto() {
        return tieneTexto(descripcion) && tieneTexto(diagnostico) && tieneTexto(tratamiento)
                && mascota != null && veterinario != null;
    }

    /** El registro fue emitido por un usuario con rol VETERINARIO. */
    public boolean fueRegistradoPorVeterinario() {
        return veterinario != null && veterinario.esVeterinario();
    }

    private static boolean tieneTexto(String valor) {
        return valor != null && !valor.isBlank();
    }
}
