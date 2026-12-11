package com.club.deportivo.data;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;

import androidx.annotation.Nullable;

import com.club.deportivo.data.DbContract.PartidoT;
import com.club.deportivo.model.Partido;

import java.util.ArrayList;
import java.util.List;

public class PartidoDao {

    private static final String SELECT_BASE =
            "SELECT p.*, " +
            "el.nombre AS equipo_local_nombre, " +
            "ev.nombre AS equipo_visita_nombre, " +
            "c.denominacion AS campeonato_denominacion " +
            "FROM partido p " +
            "JOIN equipo el ON el.id_equipo = p.id_equipo_local " +
            "JOIN equipo ev ON ev.id_equipo = p.id_equipo_visita " +
            "JOIN campeonato c ON c.id_campeonato = p.id_campeonato ";

    private final DbHelper helper;

    public PartidoDao(Context context) {
        this.helper = DbHelper.get(context);
    }

    public List<Partido> listar() {
        String sql = SELECT_BASE + "ORDER BY p.fecha DESC, p.hora DESC";
        return leerLista(helper.getReadableDatabase().rawQuery(sql, null));
    }

    @Nullable
    public Partido obtener(long idPartido) {
        String sql = SELECT_BASE + "WHERE p.id_partido = ?";
        List<Partido> list = leerLista(helper.getReadableDatabase().rawQuery(sql, new String[]{String.valueOf(idPartido)}));
        return list.isEmpty() ? null : list.get(0);
    }

    public long insertar(Partido pt) {
        return helper.getWritableDatabase().insertOrThrow(PartidoT.TABLA, null, aValores(pt));
    }

    public void actualizar(Partido pt) {
        helper.getWritableDatabase().update(PartidoT.TABLA, aValores(pt),
                PartidoT.ID + " = ?", new String[]{String.valueOf(pt.idPartido)});
    }

    public void eliminar(long idPartido) {
        helper.getWritableDatabase().delete(PartidoT.TABLA,
                PartidoT.ID + " = ?", new String[]{String.valueOf(idPartido)});
    }

    private ContentValues aValores(Partido pt) {
        ContentValues v = new ContentValues();
        v.put(PartidoT.ID_CAMPEONATO, pt.idCampeonato);
        v.put(PartidoT.ID_EQUIPO_LOCAL, pt.idEquipoLocal);
        v.put(PartidoT.ID_EQUIPO_VISITA, pt.idEquipoVisita);
        v.put(PartidoT.FECHA, pt.fecha);
        v.put(PartidoT.HORA, pt.hora);
        v.put(PartidoT.CAMPO, pt.campo == null ? "Cancha Principal" : pt.campo.trim());
        v.put(PartidoT.GOLES_LOCAL, pt.golesLocal);
        v.put(PartidoT.GOLES_VISITA, pt.golesVisita);
        v.put(PartidoT.ESTADO, pt.estado == null ? "PROGRAMADO" : pt.estado);
        return v;
    }

    private List<Partido> leerLista(Cursor c) {
        List<Partido> lista = new ArrayList<>();
        try {
            int iId = c.getColumnIndexOrThrow(PartidoT.ID);
            int iCamp = c.getColumnIndexOrThrow(PartidoT.ID_CAMPEONATO);
            int iLoc = c.getColumnIndexOrThrow(PartidoT.ID_EQUIPO_LOCAL);
            int iVis = c.getColumnIndexOrThrow(PartidoT.ID_EQUIPO_VISITA);
            int iFec = c.getColumnIndexOrThrow(PartidoT.FECHA);
            int iHor = c.getColumnIndexOrThrow(PartidoT.HORA);
            int iCam = c.getColumnIndexOrThrow(PartidoT.CAMPO);
            int iGLoc = c.getColumnIndexOrThrow(PartidoT.GOLES_LOCAL);
            int iGVis = c.getColumnIndexOrThrow(PartidoT.GOLES_VISITA);
            int iEst = c.getColumnIndexOrThrow(PartidoT.ESTADO);
            int iLocNom = c.getColumnIndexOrThrow("equipo_local_nombre");
            int iVisNom = c.getColumnIndexOrThrow("equipo_visita_nombre");
            int iCampDenom = c.getColumnIndexOrThrow("campeonato_denominacion");

            while (c.moveToNext()) {
                Partido p = new Partido();
                p.idPartido = c.getLong(iId);
                p.idCampeonato = c.getLong(iCamp);
                p.idEquipoLocal = c.getLong(iLoc);
                p.idEquipoVisita = c.getLong(iVis);
                p.fecha = c.getString(iFec);
                p.hora = c.getString(iHor);
                p.campo = c.getString(iCam);
                p.golesLocal = c.getInt(iGLoc);
                p.golesVisita = c.getInt(iGVis);
                p.estado = c.getString(iEst);
                p.equipoLocalNombre = c.getString(iLocNom);
                p.equipoVisitaNombre = c.getString(iVisNom);
                p.campeonatoDenominacion = c.getString(iCampDenom);
                lista.add(p);
            }
        } finally {
            c.close();
        }
        return lista;
    }
}
