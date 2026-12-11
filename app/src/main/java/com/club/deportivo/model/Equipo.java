package com.club.deportivo.model;

/**
 * Representa un equipo deportivo del club.
 */
public class Equipo {
    public long idEquipo;
    /** DNI de la persona elegida como delegado del equipo. */
    public String dniDelegado;
    public String nombre;
    public String logotipoUrl;
    public EstadoEquipo estado = EstadoEquipo.ACTIVO;

    /** Datos auxiliares (se llenan con JOIN). */
    public String delegadoNombre;
}
