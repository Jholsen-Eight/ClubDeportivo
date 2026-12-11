package com.club.deportivo.data;

/**
 * Nombres de tablas y columnas, y sentencias SQL de creación.
 * Centralizarlos aquí evita errores de tipeo en las consultas.
 */
public final class DbContract {

    public static final String DB_NOMBRE = "club.db";
    /** Subir este número cuando cambie el esquema (ver DbHelper.onUpgrade). */
    public static final int DB_VERSION = 3;

    private DbContract() { }

    public static final class PersonaT {
        public static final String TABLA = "persona";
        public static final String ID = "id";
        public static final String DNI = "dni";
        public static final String NOMBRE = "nombre";
        public static final String APELLIDOS = "apellidos";
        public static final String FECHA_NACIMIENTO = "fecha_nacimiento";
        public static final String ACTIVO = "activo";
        public static final String ES_JUGADOR = "es_jugador";
        public static final String ES_DELEGADO = "es_delegado";
        public static final String POSICION = "posicion";
        public static final String FOTO = "foto";
        public static final String TELEFONO = "telefono";
        public static final String CORREO = "correo";
        public static final String CONSENTIMIENTO = "consentimiento_adulto";
        public static final String FECHA_REGISTRO = "fecha_registro";

        private PersonaT() { }
    }

    public static final class UsuarioT {
        public static final String TABLA = "usuario";
        public static final String ID = "id";
        public static final String EMAIL = "email";
        public static final String PASSWORD_HASH = "password_hash";
        public static final String PASSWORD_SALT = "password_salt";
        public static final String ROL = "rol";
        public static final String ACTIVO = "activo";
        public static final String DEBE_CAMBIAR_CLAVE = "debe_cambiar_clave";
        public static final String PERSONA_ID = "persona_id";
        public static final String FECHA_REGISTRO = "fecha_registro";

        private UsuarioT() { }
    }

    public static final class EquipoT {
        public static final String TABLA = "equipo";
        public static final String ID = "id_equipo";
        public static final String DNI_DELEGADO = "dni_delegado";
        public static final String NOMBRE = "nombre";
        public static final String LOGOTIPO_URL = "logotipo_url";
        public static final String ESTADO = "estado";

        private EquipoT() { }
    }

    public static final class CampeonatoT {
        public static final String TABLA = "campeonato";
        public static final String ID = "id_campeonato";
        public static final String DENOMINACION = "denominacion";
        public static final String TEMPORADA = "temporada";
        public static final String ANIO = "anio";
        public static final String FECHA_INICIO = "fecha_inicio";
        public static final String FECHA_FIN = "fecha_fin";
        public static final String PUNTOS_VICTORIA = "puntos_victoria";
        public static final String PUNTOS_EMPATE = "puntos_empate";
        public static final String ESTADO = "estado";

        private CampeonatoT() { }
    }

    public static final class InscripcionEquipoT {
        public static final String TABLA = "inscripcion_equipo";
        public static final String ID_CAMPEONATO = "id_campeonato";
        public static final String ID_EQUIPO = "id_equipo";
        public static final String FECHA_INSCRIPCION = "fecha_inscripcion";
        public static final String REGISTRADO_POR = "registrado_por";

        private InscripcionEquipoT() { }
    }

    public static final class PartidoT {
        public static final String TABLA = "partido";
        public static final String ID = "id_partido";
        public static final String ID_CAMPEONATO = "id_campeonato";
        public static final String ID_EQUIPO_LOCAL = "id_equipo_local";
        public static final String ID_EQUIPO_VISITA = "id_equipo_visita";
        public static final String FECHA = "fecha";
        public static final String HORA = "hora";
        public static final String CAMPO = "campo";
        public static final String GOLES_LOCAL = "goles_local";
        public static final String GOLES_VISITA = "goles_visita";
        public static final String ESTADO = "estado";

        private PartidoT() { }
    }

    // =====================================================================
    // TODO Guía 1 (paso 4): escriba la sentencia CREATE TABLE de la tabla persona.
    // Use la tabla de columnas de la guía. Recuerde:
    //  - id INTEGER PRIMARY KEY AUTOINCREMENT
    //  - dni TEXT NOT NULL UNIQUE con CHECK (length(dni) = 8)
    //  - los booleanos son INTEGER con DEFAULT y CHECK (... IN (0,1))
    //  - posicion solo admite 'PORTERO','DEFENSA','MEDIOCAMPISTA','DELANTERO'
    //  - fecha_registro TEXT NOT NULL DEFAULT (datetime('now','localtime'))
    //  - al final: CHECK (es_jugador = 1 OR es_delegado = 1)
    // Escriba cada línea como un texto unido con +, por ejemplo:
    //   "CREATE TABLE persona (" +
    //   " id INTEGER PRIMARY KEY AUTOINCREMENT," +
    //   ...
    //   ")";
    // =====================================================================
    static final String SQL_CREAR_PERSONA =
            "CREATE TABLE persona (" +
            "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
            "dni TEXT NOT NULL UNIQUE CHECK (length(dni) = 8), " +
            "nombre TEXT NOT NULL, " +
            "apellidos TEXT NOT NULL, " +
            "fecha_nacimiento TEXT NOT NULL, " +
            "activo INTEGER NOT NULL DEFAULT 1 CHECK (activo IN (0, 1)), " +
            "es_jugador INTEGER NOT NULL DEFAULT 0 CHECK (es_jugador IN (0, 1)), " +
            "es_delegado INTEGER NOT NULL DEFAULT 0 CHECK (es_delegado IN (0, 1)), " +
            "posicion TEXT CHECK (posicion IS NULL OR posicion IN ('PORTERO', 'DEFENSA', 'MEDIOCAMPISTA', 'DELANTERO')), " +
            "foto TEXT, " +
            "telefono TEXT, " +
            "correo TEXT, " +
            "consentimiento_adulto INTEGER NOT NULL DEFAULT 0 CHECK (consentimiento_adulto IN (0, 1)), " +
            "fecha_registro TEXT NOT NULL DEFAULT (datetime('now', 'localtime')), " +
            "CHECK (es_jugador = 1 OR es_delegado = 1)" +
            ");";

    // =====================================================================
    // TODO Guía 1 (paso 5): escriba la sentencia CREATE TABLE de la tabla usuario.
    //  - email TEXT NOT NULL UNIQUE COLLATE NOCASE
    //  - rol solo admite 'ADMIN','DELEGADO','JUGADOR'
    //  - persona_id INTEGER UNIQUE REFERENCES persona(id) ON DELETE SET NULL
    // =====================================================================
    static final String SQL_CREAR_USUARIO =
            "CREATE TABLE usuario (" +
            "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
            "email TEXT NOT NULL UNIQUE COLLATE NOCASE, " +
            "password_hash TEXT NOT NULL, " +
            "password_salt TEXT NOT NULL, " +
            "rol TEXT NOT NULL CHECK (rol IN ('ADMIN', 'DELEGADO', 'JUGADOR')), " +
            "activo INTEGER NOT NULL DEFAULT 1 CHECK (activo IN (0, 1)), " +
            "debe_cambiar_clave INTEGER NOT NULL DEFAULT 0 CHECK (debe_cambiar_clave IN (0, 1)), " +
            "persona_id INTEGER UNIQUE REFERENCES persona(id) ON DELETE SET NULL, " +
            "fecha_registro TEXT NOT NULL DEFAULT (datetime('now', 'localtime'))" +
            ");";

    static final String SQL_INDICE_PERSONA_NOMBRE =
            "CREATE INDEX idx_persona_apellidos ON persona (apellidos, nombre)";

    static final String SQL_CREAR_EQUIPO =
            "CREATE TABLE equipo (" +
            "id_equipo INTEGER PRIMARY KEY AUTOINCREMENT, " +
            "dni_delegado TEXT UNIQUE REFERENCES persona(dni) ON DELETE SET NULL, " +
            "nombre TEXT NOT NULL, " +
            "logotipo_url TEXT, " +
            "estado TEXT NOT NULL DEFAULT 'ACTIVO' CHECK (estado IN ('ACTIVO', 'INACTIVO', 'SUSPENDIDO'))" +
            ");";

    static final String SQL_CREAR_CAMPEONATO =
            "CREATE TABLE campeonato (" +
            "id_campeonato INTEGER PRIMARY KEY AUTOINCREMENT, " +
            "denominacion TEXT NOT NULL, " +
            "temporada TEXT NOT NULL, " +
            "anio INTEGER NOT NULL, " +
            "fecha_inicio TEXT NOT NULL, " +
            "fecha_fin TEXT NOT NULL, " +
            "puntos_victoria INTEGER NOT NULL DEFAULT 3, " +
            "puntos_empate INTEGER NOT NULL DEFAULT 1, " +
            "estado TEXT NOT NULL DEFAULT 'PLANIFICADO' CHECK (estado IN ('PLANIFICADO', 'EN_CURSO', 'FINALIZADO', 'CANCELADO'))" +
            ");";

    static final String SQL_CREAR_INSCRIPCION_EQUIPO =
            "CREATE TABLE inscripcion_equipo (" +
            "id_campeonato INTEGER NOT NULL REFERENCES campeonato(id_campeonato) ON DELETE CASCADE, " +
            "id_equipo INTEGER NOT NULL REFERENCES equipo(id_equipo) ON DELETE CASCADE, " +
            "fecha_inscripcion TEXT NOT NULL DEFAULT (datetime('now', 'localtime')), " +
            "registrado_por INTEGER NOT NULL REFERENCES usuario(id), " +
            "PRIMARY KEY (id_campeonato, id_equipo)" +
            ");";

    static final String SQL_CREAR_PARTIDO =
            "CREATE TABLE partido (" +
            "id_partido INTEGER PRIMARY KEY AUTOINCREMENT, " +
            "id_campeonato INTEGER NOT NULL REFERENCES campeonato(id_campeonato) ON DELETE CASCADE, " +
            "id_equipo_local INTEGER NOT NULL REFERENCES equipo(id_equipo) ON DELETE CASCADE, " +
            "id_equipo_visita INTEGER NOT NULL REFERENCES equipo(id_equipo) ON DELETE CASCADE, " +
            "fecha TEXT NOT NULL, " +
            "hora TEXT NOT NULL, " +
            "campo TEXT NOT NULL, " +
            "goles_local INTEGER NOT NULL DEFAULT 0, " +
            "goles_visita INTEGER NOT NULL DEFAULT 0, " +
            "estado TEXT NOT NULL DEFAULT 'PROGRAMADO' CHECK (estado IN ('PROGRAMADO', 'FINALIZADO'))" +
            ");";
}
