package com.club.deportivo.ui.campeonatos;

import android.annotation.SuppressLint;
import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.club.deportivo.databinding.ItemCampeonatoBinding;
import com.club.deportivo.model.Campeonato;

import java.util.ArrayList;
import java.util.List;

public class CampeonatoAdapter extends RecyclerView.Adapter<CampeonatoAdapter.VH> {

    public interface OnCampeonatoListener {
        void onInscripcionesClick(Campeonato campeonato);
    }

    private List<Campeonato> lista = new ArrayList<>();
    private final OnCampeonatoListener listener;

    public CampeonatoAdapter(OnCampeonatoListener listener) {
        this.listener = listener;
    }

    @SuppressLint("NotifyDataSetChanged")
    public void setLista(List<Campeonato> lista) {
        this.lista = lista != null ? lista : new ArrayList<>();
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemCampeonatoBinding b = ItemCampeonatoBinding.inflate(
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
        private final ItemCampeonatoBinding b;

        VH(ItemCampeonatoBinding b) {
            super(b.getRoot());
            this.b = b;
        }

        void bind(Campeonato c) {
            b.tvDenominacion.setText(c.denominacion);
            String det = "Temporada: " + c.temporada + " | Año: " + c.anio;
            b.tvDetalle.setText(det);
            String fechas = "Inicio: " + c.fechaInicio + " - Fin: " + c.fechaFin;
            b.tvFechas.setText(fechas);
            b.chipEstado.setText(c.estado.name());

            b.btnInscripciones.setOnClickListener(v -> {
                if (listener != null) listener.onInscripcionesClick(c);
            });
        }
    }
}
