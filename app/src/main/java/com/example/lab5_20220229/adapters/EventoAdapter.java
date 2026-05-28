package com.example.lab5_20220229.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.lab5_20220229.R;
import com.example.lab5_20220229.models.Evento;

import java.util.ArrayList;
import com.example.lab5_20220229.utils.FechaUtils;
public class EventoAdapter extends RecyclerView.Adapter<EventoAdapter.EventoViewHolder> {

    private ArrayList<Evento> listaEventos;
    private Context context;
    private OnEventoClickListener listener;

    public interface OnEventoClickListener {
        void onEliminarClick(Evento evento);
        void onEventoClick(Evento evento);
    }

    public EventoAdapter(Context context, ArrayList<Evento> listaEventos, OnEventoClickListener listener) {
        this.context = context;
        this.listaEventos = listaEventos;
        this.listener = listener;
    }

    @NonNull
    @Override
    public EventoViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_evento, parent, false);
        return new EventoViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull EventoViewHolder holder, int position) {
        Evento evento = listaEventos.get(position);
        if (evento.getPeriodicidad().equals("ANUAL")) {
            holder.itemView.setBackgroundResource(R.drawable.bg_dia_evento_anual);
        } else {
            holder.itemView.setBackgroundResource(R.drawable.bg_dia_evento_unico);
        }

        holder.textViewNombre.setText(evento.getNombre());

        holder.textViewFecha.setText(FechaUtils.formatearFecha(evento));
        holder.textViewTiempo.setText(FechaUtils.calcularTiempoRestante(evento));

        holder.buttonEliminar.setOnClickListener(view -> {
            if (listener != null) {
                listener.onEliminarClick(evento);
            }
        });

        holder.itemView.setOnClickListener(view -> {
            if (listener != null) {
                listener.onEventoClick(evento);
            }
        });
    }

    @Override
    public int getItemCount() {
        return listaEventos.size();
    }

    public static class EventoViewHolder extends RecyclerView.ViewHolder {

        TextView textViewNombre;
        TextView textViewFecha;
        TextView textViewTiempo;
        Button buttonEliminar;

        public EventoViewHolder(@NonNull View itemView) {
            super(itemView);

            textViewNombre = itemView.findViewById(R.id.textViewNombre);
            textViewFecha = itemView.findViewById(R.id.textViewFecha);
            textViewTiempo = itemView.findViewById(R.id.textViewTiempo);
            buttonEliminar = itemView.findViewById(R.id.buttonEliminar);
        }
    }
}