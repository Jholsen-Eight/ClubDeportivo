package com.club.deportivo.model;

/**
 * Inscripción de un equipo en un campeonato.
 * Clave primaria compuesta: (idCampeonato, idEquipo).
 */
public class InscripcionEquipo {
    public long idCampeonato;
    public long idEquipo;
    public String fechaInscripcion;
    public long registradoPor; // ID de usuario

    /** Datos auxiliares para vistas (se llenan con JOIN). */
    public String equipoNombre;
    public String equipoLogotipo;
    public String campeonatoDenominacion;
    public String registradoPorEmail;
}
