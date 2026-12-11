package com.club.deportivo.model;

/**
 * Representa un partido o encuentro programado en el campo deportivo.
 */
public class Partido {
    public long idPartido;
    public long idCampeonato;
    public long idEquipoLocal;
    public long idEquipoVisita;
    public String fecha; // Formato YYYY-MM-DD
    public String hora;  // Formato HH:MM
    public String campo; // Ej. "Cancha Principal"
    public int golesLocal = 0;
    public int golesVisita = 0;
    public String estado = "PROGRAMADO"; // PROGRAMADO, FINALIZADO

    /** Datos auxiliares (se llenan con JOIN). */
    public String equipoLocalNombre;
    public String equipoVisitaNombre;
    public String campeonatoDenominacion;
}
