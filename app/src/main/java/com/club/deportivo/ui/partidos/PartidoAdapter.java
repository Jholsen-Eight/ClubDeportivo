package com.club.deportivo.ui.partidos;

import android.annotation.SuppressLint;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.club.deportivo.databinding.ItemPartidoBinding;
import com.club.deportivo.model.Partido;

import java.util.ArrayList;
import java.util.List;

public class PartidoAdapter extends RecyclerView.Adapter<PartidoAdapter.VH> {

    public interface OnPartidoListener {
        void onEliminar(Partido p);
    }

    private List<Partido> lista = new ArrayList<>();
    private final boolean esAdmin;
    private final OnPartidoListener listener;

    public PartidoAdapter(boolean esAdmin, OnPartidoListener listener) {
        this.esAdmin = esAdmin;
        this.listener = listener;
    }

    @SuppressLint("NotifyDataSetChanged")
    public void setLista(List<Partido> lista) {
        this.lista = lista != null ? lista : new ArrayList<>();
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemPartidoBinding b = ItemPartidoBinding.inflate(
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
        private final ItemPartidoBinding b;

        VH(ItemPartidoBinding b) {
            super(b.getRoot());
            this.b = b;
        }

        void bind(Partido p) {
            b.tvCampeonato.setText(p.campeonatoDenominacion != null ? p.campeonatoDenominacion : "Torneo Oficial");
            b.tvLocal.setText(p.equipoLocalNombre != null ? p.equipoLocalNombre : "Local");
            b.tvVisita.setText(p.equipoVisitaNombre != null ? p.equipoVisitaNombre : "Visita");
            String info = "Fecha: " + p.fecha + " | Hora: " + p.hora + " | Campo: " + p.campo;
            b.tvFechaHoraCampo.setText(info);

            b.btnEliminarPartido.setVisibility(esAdmin ? View.VISIBLE : View.GONE);
            b.btnEliminarPartido.setOnClickListener(v -> {
                if (listener != null) listener.onEliminar(p);
            });
        }
    }
}
