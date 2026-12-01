package com.petsalud.backendpetsalud.entity;

public enum Rol {
    CLIENTE,
    VETERINARIO,
    ADMIN;

    /** Indica si un texto corresponde a uno de los roles validos (CLIENTE, VETERINARIO, ADMIN). */
    public static boolean esValido(String nombre) {
        if (nombre == null) {
            return false;
        }
        for (Rol rol : values()) {
            if (rol.name().equals(nombre)) {
                return true;
            }
        }
        return false;
    }
}
