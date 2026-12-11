package com.club.deportivo.ui.partidos;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.club.deportivo.data.CampeonatoDao;
import com.club.deportivo.data.EquipoDao;
import com.club.deportivo.data.PartidoDao;
import com.club.deportivo.databinding.FragmentListaPartidosBinding;
import com.club.deportivo.model.Campeonato;
import com.club.deportivo.model.Equipo;
import com.club.deportivo.model.Partido;
import com.club.deportivo.util.AppExecutors;
import com.club.deportivo.util.SessionManager;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.util.List;

public class ListaPartidosFragment extends Fragment {

    private FragmentListaPartidosBinding b;
    private PartidoAdapter adapter;
    private PartidoDao partidoDao;
    private SessionManager sesion;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        b = FragmentListaPartidosBinding.inflate(inflater, container, false);
        return b.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        sesion = new SessionManager(requireContext());
        partidoDao = new PartidoDao(requireContext());

        boolean esAdmin = sesion.esAdmin();
        b.fabAgregarPartido.setVisibility(esAdmin ? View.VISIBLE : View.GONE);
        b.fabAgregarPartido.setOnClickListener(v -> mostrarDialogoProgramarPartido());

        adapter = new PartidoAdapter(esAdmin, p -> confirmarEliminar(p));
        b.rvPartidos.setAdapter(adapter);

        cargar();
    }

    private void cargar() {
        if (b == null) return;
        AppExecutors.ejecutar(this, () -> partidoDao.listar(), lista -> adapter.setLista(lista), null);
    }

    private void mostrarDialogoProgramarPartido() {
        CampeonatoDao campDao = new CampeonatoDao(requireContext());
        EquipoDao eqDao = new EquipoDao(requireContext());

        AppExecutors.ejecutar(this, () -> {
            class Datos {
                List<Campeonato> campeonatos;
                List<Equipo> equipos;
            }
            Datos d = new Datos();
            d.campeonatos = campDao.listar();
            d.equipos = eqDao.listar();
            return d;
        }, d -> {
            if (d.campeonatos.isEmpty() || d.equipos.size() < 2) {
                Toast.makeText(requireContext(), "Se requiere al menos un campeonato y 2 equipos registrados", Toast.LENGTH_LONG).show();
                return;
            }

            Spinner spCampeonato = new Spinner(requireContext());
            ArrayAdapter<String> campAdapter = new ArrayAdapter<>(requireContext(), android.R.layout.simple_spinner_dropdown_item);
            for (Campeonato c : d.campeonatos) campAdapter.add(c.denominacion);
            spCampeonato.setAdapter(campAdapter);

            Spinner spLocal = new Spinner(requireContext());
            Spinner spVisita = new Spinner(requireContext());
            ArrayAdapter<String> eqAdapter = new ArrayAdapter<>(requireContext(), android.R.layout.simple_spinner_dropdown_item);
            for (Equipo e : d.equipos) eqAdapter.add(e.nombre);
            spLocal.setAdapter(eqAdapter);
            spVisita.setAdapter(eqAdapter);

            EditText etFecha = new EditText(requireContext());
            etFecha.setHint("Fecha (YYYY-MM-DD)");
            etFecha.setText(java.time.LocalDate.now().toString());

            EditText etHora = new EditText(requireContext());
            etHora.setHint("Hora (HH:MM)");
            etHora.setText("15:00");

            EditText etCampo = new EditText(requireContext());
            etCampo.setHint("Campo / Cancha");
            etCampo.setText("Cancha Principal 1");

            LinearLayout layout = new LinearLayout(requireContext());
            layout.setOrientation(LinearLayout.VERTICAL);
            int pad = (int) (16 * getResources().getDisplayMetrics().density);
            layout.setPadding(pad, pad, pad, pad);

            layout.addView(new android.widget.TextView(requireContext()) {{ setText("Campeonato:"); }});
            layout.addView(spCampeonato);
            layout.addView(new android.widget.TextView(requireContext()) {{ setText("Equipo Local:"); }});
            layout.addView(spLocal);
            layout.addView(new android.widget.TextView(requireContext()) {{ setText("Equipo Visitante:"); }});
            layout.addView(spVisita);
            layout.addView(etFecha);
            layout.addView(etHora);
            layout.addView(etCampo);

            new MaterialAlertDialogBuilder(requireContext())
                    .setTitle("Programar Partido")
                    .setView(layout)
                    .setPositiveButton("Guardar", (dialog, which) -> {
                        int posCamp = spCampeonato.getSelectedItemPosition();
                        int posLoc = spLocal.getSelectedItemPosition();
                        int posVis = spVisita.getSelectedItemPosition();

                        if (posLoc == posVis) {
                            Toast.makeText(requireContext(), "El equipo local y visitante no pueden ser el mismo", Toast.LENGTH_SHORT).show();
                            return;
                        }

                        Campeonato campElegido = d.campeonatos.get(posCamp);
                        Equipo locElegido = d.equipos.get(posLoc);
                        Equipo visElegido = d.equipos.get(posVis);

                        Partido pt = new Partido();
                        pt.idCampeonato = campElegido.idCampeonato;
                        pt.idEquipoLocal = locElegido.idEquipo;
                        pt.idEquipoVisita = visElegido.idEquipo;
                        pt.fecha = etFecha.getText().toString().trim();
                        pt.hora = etHora.getText().toString().trim();
                        pt.campo = etCampo.getText().toString().trim();
                        pt.estado = "PROGRAMADO";

                        AppExecutors.ejecutar(this, () -> partidoDao.insertar(pt), id -> {
                            Toast.makeText(requireContext(), "Partido programado correctamente", Toast.LENGTH_SHORT).show();
                            cargar();
                        }, e -> Toast.makeText(requireContext(), "Error al programar partido", Toast.LENGTH_SHORT).show());
                    })
                    .setNegativeButton("Cancelar", null)
                    .show();
        }, null);
    }

    private void confirmarEliminar(Partido p) {
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle("Eliminar Partido")
                .setMessage("¿Desea eliminar el encuentro " + p.equipoLocalNombre + " vs "  + p.equipoVisitaNombre + "?")
                .setPositiveButton("Eliminar", (dialog, which) -> {
                    AppExecutors.ejecutar(this, () -> {
                        partidoDao.eliminar(p.idPartido);
                        return true;
                    }, ok -> {
                        Toast.makeText(requireContext(), "Partido eliminado", Toast.LENGTH_SHORT).show();
                        cargar();
                    }, null);
                })
                .setNegativeButton("Cancelar", null)
                .show();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        b = null;
    }
}
