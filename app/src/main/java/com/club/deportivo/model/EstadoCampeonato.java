package com.club.deportivo.model;

/**
 * Estados posibles de un campeonato.
 */
public enum EstadoCampeonato {
    PLANIFICADO,
    EN_CURSO,
    FINALIZADO,
    CANCELADO;

    public static EstadoCampeonato desdeBd(String nombre) {
        if (nombre == null) return PLANIFICADO;
        try {
            return valueOf(nombre);
        } catch (IllegalArgumentException e) {
            return PLANIFICADO;
        }
    }
}
