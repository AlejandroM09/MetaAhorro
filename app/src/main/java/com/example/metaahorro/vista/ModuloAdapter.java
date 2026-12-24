package com.example.metaahorro.vista;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.metaahorro.R;
import com.example.metaahorro.modelo.Modulo;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class ModuloAdapter extends RecyclerView.Adapter<ModuloAdapter.VH> {

    public interface OnModuloClickListener {
        void onModuloClick(Modulo modulo);
    }

    private final List<Modulo> datos = new ArrayList<>();
    private final OnModuloClickListener listener;
    private final NumberFormat dinero = NumberFormat.getCurrencyInstance(new Locale("es", "MX"));

    public ModuloAdapter(OnModuloClickListener listener) {
        this.listener = listener;
    }

    public void setDatos(List<Modulo> nuevos) {
        datos.clear();
        datos.addAll(nuevos);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_module, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int position) {
        final Modulo m = datos.get(position);
        h.nombre.setText(m.getNombre());
        h.ganado.setText("Ha dejado: " + dinero.format(m.getGanado()));

        if (m.getPlaneado() > 0) {
            h.planeado.setText("Planeado: " + dinero.format(m.getPlaneado()));
            int pct = (int) Math.min(100, Math.round(m.getGanado() / m.getPlaneado() * 100));
            h.progreso.setProgress(pct);
            h.progreso.setVisibility(View.VISIBLE);
        } else {
            h.planeado.setText("Sin cantidad planeada");
            h.progreso.setVisibility(View.GONE);
        }
        h.itemView.setOnClickListener(v -> listener.onModuloClick(m));
    }

    @Override
    public int getItemCount() {
        return datos.size();
    }

    static class VH extends RecyclerView.ViewHolder {
        final TextView nombre, ganado, planeado;
        final ProgressBar progreso;

        VH(@NonNull View itemView) {
            super(itemView);
            nombre = itemView.findViewById(R.id.tvModuleName);
            ganado = itemView.findViewById(R.id.tvModuleEarned);
            planeado = itemView.findViewById(R.id.tvModuleExpected);
            progreso = itemView.findViewById(R.id.progressModule);
        }
    }
}
