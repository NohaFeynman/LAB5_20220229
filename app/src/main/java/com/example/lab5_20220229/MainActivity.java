package com.example.lab5_20220229;

import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.lab5_20220229.adapters.EventoAdapter;
import com.example.lab5_20220229.databinding.ActivityMainBinding;
import com.example.lab5_20220229.models.Evento;
import com.example.lab5_20220229.storage.EventoStorage;

import java.util.ArrayList;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

public class MainActivity extends AppCompatActivity {

    ActivityMainBinding binding;
    ArrayList<Evento> listaEventos;
    EventoAdapter eventoAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        binding.fabAgregar.setOnClickListener(view -> {
            android.content.Intent intent = new android.content.Intent(this, EventoFormActivity.class);
            startActivity(intent);
        });
    }

    private void cargarEventos() {
        listaEventos = EventoStorage.obtenerEventos(this);

        eventoAdapter = new EventoAdapter(this, listaEventos, new EventoAdapter.OnEventoClickListener() {
            @Override
            public void onEliminarClick(Evento evento) {
                mostrarDialogoEliminar(evento);
            }

            @Override
            public void onEventoClick(Evento evento) {
                android.content.Intent intent = new android.content.Intent(MainActivity.this, EventoFormActivity.class);
                intent.putExtra("eventoId", evento.getId());
                startActivity(intent);
            }
        });

        binding.recyclerViewEventos.setAdapter(eventoAdapter);
        binding.recyclerViewEventos.setLayoutManager(new LinearLayoutManager(this));

        if (listaEventos.isEmpty()) {
            binding.textViewSinEventos.setVisibility(android.view.View.VISIBLE);
            binding.recyclerViewEventos.setVisibility(android.view.View.GONE);
        } else {
            binding.textViewSinEventos.setVisibility(android.view.View.GONE);
            binding.recyclerViewEventos.setVisibility(android.view.View.VISIBLE);
        }
    }
    private void mostrarDialogoEliminar(Evento evento) {
        new MaterialAlertDialogBuilder(this)
                .setTitle("Eliminar evento")
                .setMessage("¿Deseas eliminar \"" + evento.getNombre() + "\"?")
                .setPositiveButton("Eliminar", (dialogInterface, i) -> {
                    EventoStorage.eliminarEvento(MainActivity.this, evento.getId());
                    cargarEventos();
                    Toast.makeText(MainActivity.this, "Evento eliminado", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Cancelar", null)
                .show();
    }

    @Override
    protected void onResume() {
        super.onResume();
        cargarEventos();
    }
}