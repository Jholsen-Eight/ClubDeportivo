package com.club.deportivo.ui.equipos;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.club.deportivo.data.EquipoDao;
import com.club.deportivo.databinding.FragmentListaEquiposBinding;
import com.club.deportivo.model.Equipo;
import com.club.deportivo.model.EstadoEquipo;
import com.club.deportivo.util.AppExecutors;
import com.club.deportivo.util.SessionManager;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

public class ListaEquiposFragment extends Fragment {

    private FragmentListaEquiposBinding b;
    private EquipoAdapter adapter;
    private EquipoDao dao;
    private SessionManager sesion;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        b = FragmentListaEquiposBinding.inflate(inflater, container, false);
        return b.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        sesion = new SessionManager(requireContext());
        dao = new EquipoDao(requireContext());

        boolean puedeCrear = sesion.esAdmin();
        b.fabAgregarEquipo.setVisibility(puedeCrear ? View.VISIBLE : View.GONE);
        b.fabAgregarEquipo.setOnClickListener(v -> mostrarDialogoNuevoEquipo());

        adapter = new EquipoAdapter();
        b.rvEquipos.setAdapter(adapter);

        cargar();
    }

    private void cargar() {
        if (b == null) return;
        AppExecutors.ejecutar(this, () -> dao.listar(), lista -> adapter.setLista(lista), null);
    }

    private void mostrarDialogoNuevoEquipo() {
        android.widget.EditText inputNombre = new android.widget.EditText(requireContext());
        inputNombre.setHint("Nombre del Equipo");
        android.widget.EditText inputDni = new android.widget.EditText(requireContext());
        inputDni.setHint("DNI del Delegado (opcional)");
        inputDni.setInputType(android.text.InputType.TYPE_CLASS_NUMBER);

        LinearLayout layout = new LinearLayout(requireContext());
        layout.setOrientation(LinearLayout.VERTICAL);
        int pad = (int) (16 * getResources().getDisplayMetrics().density);
        layout.setPadding(pad, pad, pad, pad);
        layout.addView(inputNombre);
        layout.addView(inputDni);

        new MaterialAlertDialogBuilder(requireContext())
                .setTitle("Nuevo Equipo")
                .setView(layout)
                .setPositiveButton("Guardar", (dialog, which) -> {
                    String nombre = inputNombre.getText().toString().trim();
                    String dni = inputDni.getText().toString().trim();
                    if (nombre.isEmpty()) {
                        Toast.makeText(requireContext(), "El nombre es obligatorio", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    if (dao.existeNombre(nombre, 0)) {
                        Toast.makeText(requireContext(), "Ya existe un equipo con ese nombre", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    Equipo e = new Equipo();
                    e.nombre = nombre;
                    e.dniDelegado = dni.isEmpty() ? null : dni;
                    e.estado = EstadoEquipo.ACTIVO;

                    AppExecutors.ejecutar(this, () -> dao.insertar(e), id -> {
                        Toast.makeText(requireContext(), "Equipo creado", Toast.LENGTH_SHORT).show();
                        cargar();
                    }, err -> Toast.makeText(requireContext(), "Error al crear equipo", Toast.LENGTH_SHORT).show());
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
