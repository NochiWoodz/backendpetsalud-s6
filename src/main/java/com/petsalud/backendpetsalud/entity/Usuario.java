package com.petsalud.backendpetsalud.entity;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;

@Entity
@Table(name = "usuarios")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Usuario {

    /** Roles autorizados para registrar ventas segun el caso (ADMIN o CLIENTE). */
    private static final Set<Rol> ROLES_AUTORIZADOS_PARA_VENTA = EnumSet.of(Rol.ADMIN, Rol.CLIENTE);

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String email;

    @Column(nullable = false)
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY) // se acepta al registrar, nunca se devuelve en respuestas
    @ToString.Exclude                                       // ni aparece en logs
    private String password;

    private String nombre;

    private String apellido;

    private String telefono;

    private String direccion;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Rol rol;

    // Relaciones
    @OneToMany(mappedBy = "propietario", cascade = CascadeType.ALL)
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private List<Mascota> mascotas;

    @OneToMany(mappedBy = "usuario", cascade = CascadeType.ALL)
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private List<Venta> ventas;

    @OneToMany(mappedBy = "usuario", cascade = CascadeType.ALL)
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private List<Recompensa> recompensas;

    @OneToMany(mappedBy = "usuario", cascade = CascadeType.ALL)
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private List<Notificacion> notificaciones;

    // Reglas de dominio

    /** Un usuario esta completo si tiene nombre, apellido, email y direccion (no nulos ni en blanco). */
    public boolean tieneDatosCompletos() {
        return tieneTexto(nombre) && tieneTexto(apellido) && tieneTexto(email) && tieneTexto(direccion);
    }

    /** Solo los roles ADMIN y CLIENTE pueden realizar ventas. */
    public boolean puedeRealizarVentas() {
        return rol != null && ROLES_AUTORIZADOS_PARA_VENTA.contains(rol);
    }

    /** Asocia una venta al usuario manteniendo consistentes ambos lados de la relacion. */
    public void agregarVenta(Venta venta) {
        if (ventas == null) {
            ventas = new ArrayList<>();
        }
        ventas.add(venta);
        venta.setUsuario(this);
    }

    /** Datos minimos de un usuario: email, nombre y rol no nulos ni vacios. */
    public boolean tieneDatosBasicosValidos() {
        return tieneTexto(email) && tieneTexto(nombre) && rol != null;
    }

    /** Pueden consultar expedientes medicos solo los veterinarios y administradores. */
    public boolean puedeAccederAExpedientes() {
        return rol == Rol.VETERINARIO || rol == Rol.ADMIN;
    }

    public boolean esVeterinario() {
        return rol == Rol.VETERINARIO;
    }

    /** Solo un usuario con rol CLIENTE puede ser propietario de mascotas. */
    public boolean puedeTenerMascotas() {
        return rol == Rol.CLIENTE;
    }

    /** Asocia una mascota al propietario manteniendo consistentes ambos lados de la relacion. */
    public void agregarMascota(Mascota mascota) {
        if (!puedeTenerMascotas()) {
            throw new IllegalStateException("Solo un usuario con rol CLIENTE puede tener mascotas");
        }
        if (!mascota.tieneDatosValidos()) {
            throw new IllegalArgumentException("La mascota debe tener nombre y especie validos");
        }
        if (mascotas == null) {
            mascotas = new ArrayList<>();
        }
        mascotas.add(mascota);
        mascota.setPropietario(this);
    }

    private static boolean tieneTexto(String valor) {
        return valor != null && !valor.isBlank();
    }
}
