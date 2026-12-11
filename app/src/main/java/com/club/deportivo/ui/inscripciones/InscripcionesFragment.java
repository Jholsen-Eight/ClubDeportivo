package com.club.deportivo.ui.inscripciones;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.fragment.NavHostFragment;

import com.club.deportivo.data.CampeonatoDao;
import com.club.deportivo.data.EquipoDao;
import com.club.deportivo.data.InscripcionEquipoDao;
import com.club.deportivo.databinding.FragmentInscripcionesBinding;
import com.club.deportivo.model.Campeonato;
import com.club.deportivo.model.Equipo;
import com.club.deportivo.model.InscripcionEquipo;
import com.club.deportivo.util.AppExecutors;
import com.club.deportivo.util.SessionManager;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.util.List;

public class InscripcionesFragment extends Fragment {

    public static final String ARG_CAMPEONATO_ID = "campeonato_id";

    private FragmentInscripcionesBinding b;
    private InscripcionAdapter adapter;
    private InscripcionEquipoDao inscripcionDao;
    private CampeonatoDao campeonatoDao;
    private EquipoDao equipoDao;
    private SessionManager sesion;
    private long campeonatoId;
    private Campeonato campeonato;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        b = FragmentInscripcionesBinding.inflate(inflater, container, false);
        return b.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        sesion = new SessionManager(requireContext());
        inscripcionDao = new InscripcionEquipoDao(requireContext());
        campeonatoDao = new CampeonatoDao(requireContext());
        equipoDao = new EquipoDao(requireContext());

        if (getArguments() != null) {
            campeonatoId = getArguments().getLong(ARG_CAMPEONATO_ID, 0);
        }

        b.toolbar.setNavigationOnClickListener(v -> NavHostFragment.findNavController(this).navigateUp());

        boolean puedeInscribir = sesion.esAdmin() || sesion.esDelegado();
        boolean puedeCancelar = sesion.esAdmin();
        b.layoutInscribir.setVisibility(puedeInscribir ? View.VISIBLE : View.GONE);

        adapter = new InscripcionAdapter(puedeCancelar, this::confirmarCancelarInscripcion);
        b.rvInscritos.setAdapter(adapter);

        b.btnInscribirEquipo.setOnClickListener(v -> abrirDialogoInscribir());

        cargar();
    }

    private void cargar() {
        if (b == null) return;
        AppExecutors.ejecutar(this, () -> {
            campeonato = campeonatoDao.obtener(campeonatoId);
            return inscripcionDao.listarInscritosPorCampeonato(campeonatoId);
        }, lista -> {
            if (campeonato != null) {
                b.tvCampeonatoTitulo.setText(campeonato.denominacion);
            }
            adapter.setLista(lista);
        }, null);
    }

    private void abrirDialogoInscribir() {
        AppExecutors.ejecutar(this, () -> {
            return inscripcionDao.listarEquiposDisponiblesParaCampeonato(campeonatoId);
        }, equipos -> {
            if (equipos.isEmpty()) {
                Toast.makeText(requireContext(), "No hay equipos disponibles para inscribir", Toast.LENGTH_SHORT).show();
                return;
            }
            String[] nombres = new String[equipos.size()];
            for (int i = 0; i < equipos.size(); i++) {
                nombres[i] = equipos.get(i).nombre;
            }

            new MaterialAlertDialogBuilder(requireContext())
                    .setTitle("Seleccione Equipo a Inscribir")
                    .setItems(nombres, (dialog, which) -> {
                        Equipo elegido = equipos.get(which);
                        inscribirEquipo(elegido.idEquipo);
                    })
                    .setNegativeButton("Cancelar", null)
                    .show();
        }, null);
    }

    private void inscribirEquipo(long idEquipo) {
        long usuarioId = sesion.getUsuarioId();
        AppExecutors.ejecutar(this, () -> {
            inscripcionDao.inscribir(campeonatoId, idEquipo, usuarioId);
            return true;
        }, ok -> {
            Toast.makeText(requireContext(), "Equipo inscrito correctamente", Toast.LENGTH_SHORT).show();
            cargar();
        }, e -> Toast.makeText(requireContext(), "El equipo ya está inscrito o hubo un error", Toast.LENGTH_SHORT).show());
    }

    private void confirmarCancelarInscripcion(InscripcionEquipo ie) {
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle("Cancelar Inscripción")
                .setMessage("¿Desea cancelar la inscripción del equipo " + ie.equipoNombre + "?")
                .setPositiveButton("Sí, cancelar", (dialog, which) -> {
                    AppExecutors.ejecutar(this, () -> {
                        inscripcionDao.cancelarInscripcion(ie.idCampeonato, ie.idEquipo);
                        return true;
                    }, ok -> {
                        Toast.makeText(requireContext(), "Inscripción cancelada", Toast.LENGTH_SHORT).show();
                        cargar();
                    }, null);
                })
                .setNegativeButton("No", null)
                .show();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        b = null;
    }
}
