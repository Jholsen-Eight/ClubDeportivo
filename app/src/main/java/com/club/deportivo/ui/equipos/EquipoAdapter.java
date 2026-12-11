package com.club.deportivo.ui.equipos;

import android.annotation.SuppressLint;
import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.club.deportivo.databinding.ItemEquipoBinding;
import com.club.deportivo.model.Equipo;

import java.util.ArrayList;
import java.util.List;

public class EquipoAdapter extends RecyclerView.Adapter<EquipoAdapter.VH> {

    private List<Equipo> lista = new ArrayList<>();

    @SuppressLint("NotifyDataSetChanged")
    public void setLista(List<Equipo> lista) {
        this.lista = lista != null ? lista : new ArrayList<>();
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemEquipoBinding b = ItemEquipoBinding.inflate(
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

    static class VH extends RecyclerView.ViewHolder {
        private final ItemEquipoBinding b;

        VH(ItemEquipoBinding b) {
            super(b.getRoot());
            this.b = b;
        }

        void bind(Equipo e) {
            b.tvNombre.setText(e.nombre);
            String del = "Delegado: " + (e.delegadoNombre != null ? e.delegadoNombre : "Sin asignar");
            b.tvDelegado.setText(del);
            b.chipEstadoEquipo.setText(e.estado.name());
        }
    }
}
