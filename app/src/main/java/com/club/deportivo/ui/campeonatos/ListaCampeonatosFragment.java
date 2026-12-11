package com.club.deportivo.ui.campeonatos;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.fragment.NavHostFragment;

import com.club.deportivo.R;
import com.club.deportivo.data.CampeonatoDao;
import com.club.deportivo.databinding.FragmentListaCampeonatosBinding;
import com.club.deportivo.model.Campeonato;
import com.club.deportivo.model.EstadoCampeonato;
import com.club.deportivo.ui.inscripciones.InscripcionesFragment;
import com.club.deportivo.util.AppExecutors;
import com.club.deportivo.util.SessionManager;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

public class ListaCampeonatosFragment extends Fragment {

    private FragmentListaCampeonatosBinding b;
    private CampeonatoAdapter adapter;
    private CampeonatoDao dao;
    private SessionManager sesion;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        b = FragmentListaCampeonatosBinding.inflate(inflater, container, false);
        return b.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        sesion = new SessionManager(requireContext());
        dao = new CampeonatoDao(requireContext());

        boolean puedeCrear = sesion.esAdmin();
        b.fabAgregarCampeonato.setVisibility(puedeCrear ? View.VISIBLE : View.GONE);
        b.fabAgregarCampeonato.setOnClickListener(v -> mostrarDialogoNuevoCampeonato());
        b.btnVerPartidos.setOnClickListener(v ->
                NavHostFragment.findNavController(this).navigate(R.id.nav_partidos));

        adapter = new CampeonatoAdapter(c -> {
            Bundle args = new Bundle();
            args.putLong(InscripcionesFragment.ARG_CAMPEONATO_ID, c.idCampeonato);
            NavHostFragment.findNavController(this).navigate(R.id.inscripcionesFragment, args);
        });
        b.rvCampeonatos.setAdapter(adapter);

        cargar();
    }

    private void cargar() {
        if (b == null) return;
        AppExecutors.ejecutar(this, () -> dao.listar(), lista -> adapter.setLista(lista), null);
    }

    private void mostrarDialogoNuevoCampeonato() {
        android.widget.EditText inputDenom = new android.widget.EditText(requireContext());
        inputDenom.setHint("Denominación (ej. Copa Apertura 2026)");
        android.widget.EditText inputTemp = new android.widget.EditText(requireContext());
        inputTemp.setHint("Temporada (ej. Apertura)");
        android.widget.EditText inputAnio = new android.widget.EditText(requireContext());
        inputAnio.setHint("Año (ej. 2026)");
        inputAnio.setInputType(android.text.InputType.TYPE_CLASS_NUMBER);

        LinearLayout layout = new LinearLayout(requireContext());
        layout.setOrientation(LinearLayout.VERTICAL);
        int pad = (int) (16 * getResources().getDisplayMetrics().density);
        layout.setPadding(pad, pad, pad, pad);
        layout.addView(inputDenom);
        layout.addView(inputTemp);
        layout.addView(inputAnio);

        new MaterialAlertDialogBuilder(requireContext())
                .setTitle("Nuevo Campeonato")
                .setView(layout)
                .setPositiveButton("Guardar", (dialog, which) -> {
                    String denom = inputDenom.getText().toString().trim();
                    String temp = inputTemp.getText().toString().trim();
                    String anioStr = inputAnio.getText().toString().trim();
                    if (denom.isEmpty() || temp.isEmpty() || anioStr.isEmpty()) {
                        Toast.makeText(requireContext(), "Complete todos los campos", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    Campeonato c = new Campeonato();
                    c.denominacion = denom;
                    c.temporada = temp;
                    c.anio = Integer.parseInt(anioStr);
                    c.fechaInicio = java.time.LocalDate.now().toString();
                    c.fechaFin = java.time.LocalDate.now().plusMonths(4).toString();
                    c.estado = EstadoCampeonato.PLANIFICADO;

                    AppExecutors.ejecutar(this, () -> dao.insertar(c), id -> {
                        Toast.makeText(requireContext(), "Campeonato creado", Toast.LENGTH_SHORT).show();
                        cargar();
                    }, e -> Toast.makeText(requireContext(), "Error al crear campeonato", Toast.LENGTH_SHORT).show());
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
