package com.club.deportivo.ui.inscripciones;

import android.annotation.SuppressLint;
import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.club.deportivo.databinding.ItemInscripcionBinding;
import com.club.deportivo.model.InscripcionEquipo;

import java.util.ArrayList;
import java.util.List;

public class InscripcionAdapter extends RecyclerView.Adapter<InscripcionAdapter.VH> {

    public interface OnInscripcionListener {
        void onCancelarInscripcion(InscripcionEquipo ie);
    }

    private List<InscripcionEquipo> lista = new ArrayList<>();
    private final OnInscripcionListener listener;
    private final boolean puedeCancelar;

    public InscripcionAdapter(boolean puedeCancelar, OnInscripcionListener listener) {
        this.puedeCancelar = puedeCancelar;
        this.listener = listener;
    }

    @SuppressLint("NotifyDataSetChanged")
    public void setLista(List<InscripcionEquipo> lista) {
        this.lista = lista != null ? lista : new ArrayList<>();
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemInscripcionBinding b = ItemInscripcionBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new VH(b);
    }

    @Override
    public void onBindViewHolder(@NonNull VH holder, int position) {
        holder.bind(lista.get(position));
    }

    @Override
    public int getItemCount() {
        return lista.size();
    }

    class VH extends RecyclerView.ViewHolder {
        private final ItemInscripcionBinding b;

        VH(ItemInscripcionBinding b) {
            super(b.getRoot());
            this.b = b;
        }

        void bind(InscripcionEquipo ie) {
            b.tvEquipoNombre.setText(ie.equipoNombre);
            String fec = "Inscrito el: " + ie.fechaInscripcion;
            b.tvFechaInscripcion.setText(fec);

            b.btnCancelarInscripcion.setVisibility(puedeCancelar ? android.view.View.VISIBLE : android.view.View.GONE);
            b.btnCancelarInscripcion.setOnClickListener(v -> {
                if (listener != null) listener.onCancelarInscripcion(ie);
            });
        }
    }
}
