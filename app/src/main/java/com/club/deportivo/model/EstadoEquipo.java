package com.club.deportivo.model;

/**
 * Estados posibles de un equipo.
 */
public enum EstadoEquipo {
    ACTIVO,
    INACTIVO,
    SUSPENDIDO;

    public static EstadoEquipo desdeBd(String nombre) {
        if (nombre == null) return ACTIVO;
        try {
            return valueOf(nombre);
        } catch (IllegalArgumentException e) {
            return ACTIVO;
        }
    }
}
