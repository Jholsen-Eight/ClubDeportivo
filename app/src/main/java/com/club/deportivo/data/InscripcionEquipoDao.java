package com.club.deportivo.data;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;

import com.club.deportivo.data.DbContract.InscripcionEquipoT;
import com.club.deportivo.model.Equipo;
import com.club.deportivo.model.EstadoEquipo;
import com.club.deportivo.model.InscripcionEquipo;

import java.util.ArrayList;
import java.util.List;

public class InscripcionEquipoDao {

    private final DbHelper helper;

    public InscripcionEquipoDao(Context context) {
        this.helper = DbHelper.get(context);
    }

    public boolean estaInscrito(long idCampeonato, long idEquipo) {
        String sql = "SELECT 1 FROM inscripcion_equipo WHERE id_campeonato = ? AND id_equipo = ? LIMIT 1";
        try (Cursor c = helper.getReadableDatabase().rawQuery(sql, new String[]{String.valueOf(idCampeonato), String.valueOf(idEquipo)})) {
            return c.moveToFirst();
        }
    }

    public void inscribir(long idCampeonato, long idEquipo, long usuarioId) {
        ContentValues v = new ContentValues();
        v.put(InscripcionEquipoT.ID_CAMPEONATO, idCampeonato);
        v.put(InscripcionEquipoT.ID_EQUIPO, idEquipo);
        v.put(InscripcionEquipoT.REGISTRADO_POR, usuarioId);
        helper.getWritableDatabase().insertOrThrow(InscripcionEquipoT.TABLA, null, v);
    }

    public void cancelarInscripcion(long idCampeonato, long idEquipo) {
        helper.getWritableDatabase().delete(InscripcionEquipoT.TABLA,
                "id_campeonato = ? AND id_equipo = ?",
                new String[]{String.valueOf(idCampeonato), String.valueOf(idEquipo)});
    }

    public List<InscripcionEquipo> listarInscritosPorCampeonato(long idCampeonato) {
        String sql = "SELECT ie.*, e.nombre AS equipo_nombre, e.logotipo_url AS equipo_logotipo, " +
                "c.denominacion AS campeonato_denominacion, u.email AS registrado_por_email " +
                "FROM inscripcion_equipo ie " +
                "JOIN equipo e ON e.id_equipo = ie.id_equipo " +
                "JOIN campeonato c ON c.id_campeonato = ie.id_campeonato " +
                "JOIN usuario u ON u.id = ie.registrado_por " +
                "WHERE ie.id_campeonato = ? " +
                "ORDER BY e.nombre COLLATE NOCASE";

        List<InscripcionEquipo> lista = new ArrayList<>();
        try (Cursor cursor = helper.getReadableDatabase().rawQuery(sql, new String[]{String.valueOf(idCampeonato)})) {
            int iCamp = cursor.getColumnIndexOrThrow("id_campeonato");
            int iEq = cursor.getColumnIndexOrThrow("id_equipo");
            int iFec = cursor.getColumnIndexOrThrow("fecha_inscripcion");
            int iReg = cursor.getColumnIndexOrThrow("registrado_por");
            int iEqNom = cursor.getColumnIndexOrThrow("equipo_nombre");
            int iEqLogo = cursor.getColumnIndexOrThrow("equipo_logotipo");
            int iCampDenom = cursor.getColumnIndexOrThrow("campeonato_denominacion");
            int iRegEmail = cursor.getColumnIndexOrThrow("registrado_por_email");

            while (cursor.moveToNext()) {
                InscripcionEquipo ie = new InscripcionEquipo();
                ie.idCampeonato = cursor.getLong(iCamp);
                ie.idEquipo = cursor.getLong(iEq);
                ie.fechaInscripcion = cursor.getString(iFec);
                ie.registradoPor = cursor.getLong(iReg);
                ie.equipoNombre = cursor.getString(iEqNom);
                ie.equipoLogotipo = cursor.getString(iEqLogo);
                ie.campeonatoDenominacion = cursor.getString(iCampDenom);
                ie.registradoPorEmail = cursor.getString(iRegEmail);
                lista.add(ie);
            }
        }
        return lista;
    }

    public List<Equipo> listarEquiposDisponiblesParaCampeonato(long idCampeonato) {
        String sql = "SELECT e.*, (p.nombre || ' ' || p.apellidos) AS delegado_nombre " +
                "FROM equipo e LEFT JOIN persona p ON p.dni = e.dni_delegado " +
                "WHERE e.estado = 'ACTIVO' AND e.id_equipo NOT IN (" +
                "  SELECT ie.id_equipo FROM inscripcion_equipo ie WHERE ie.id_campeonato = ?" +
                ") ORDER BY e.nombre COLLATE NOCASE";

        List<Equipo> lista = new ArrayList<>();
        try (Cursor c = helper.getReadableDatabase().rawQuery(sql, new String[]{String.valueOf(idCampeonato)})) {
            int iId = c.getColumnIndexOrThrow("id_equipo");
            int iDni = c.getColumnIndexOrThrow("dni_delegado");
            int iNom = c.getColumnIndexOrThrow("nombre");
            int iLogo = c.getColumnIndexOrThrow("logotipo_url");
            int iEst = c.getColumnIndexOrThrow("estado");
            int iDelNom = c.getColumnIndexOrThrow("delegado_nombre");

            while (c.moveToNext()) {
                Equipo e = new Equipo();
                e.idEquipo = c.getLong(iId);
                e.dniDelegado = c.getString(iDni);
                e.nombre = c.getString(iNom);
                e.logotipoUrl = c.getString(iLogo);
                e.estado = EstadoEquipo.desdeBd(c.getString(iEst));
                e.delegadoNombre = c.getString(iDelNom);
                lista.add(e);
            }
        }
        return lista;
    }
}
