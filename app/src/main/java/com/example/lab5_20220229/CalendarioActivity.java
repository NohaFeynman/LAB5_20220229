package com.example.lab5_20220229;

import android.graphics.Color;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.lab5_20220229.adapters.EventoAdapter;
import com.example.lab5_20220229.databinding.ActivityCalendarioBinding;
import com.example.lab5_20220229.models.Evento;
import com.example.lab5_20220229.storage.EventoStorage;
import com.example.lab5_20220229.utils.FechaUtils;

import java.text.DateFormatSymbols;
import java.util.ArrayList;
import java.util.Calendar;
import android.widget.GridLayout;

public class CalendarioActivity extends AppCompatActivity {

    ActivityCalendarioBinding binding;

    ArrayList<Evento> listaEventos;
    EventoAdapter eventoAdapter;

    Calendar calendarioActual = Calendar.getInstance();
    Calendar diaSeleccionado = Calendar.getInstance();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        binding = ActivityCalendarioBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        listaEventos = EventoStorage.obtenerEventos(this);
        diaSeleccionado = Calendar.getInstance();
        calendarioActual = Calendar.getInstance();

        binding.buttonMesAnterior.setOnClickListener(view -> {
            calendarioActual.add(Calendar.MONTH, -1);
            generarCalendario();
        });

        binding.buttonMesSiguiente.setOnClickListener(view -> {
            calendarioActual.add(Calendar.MONTH, 1);
            generarCalendario();
        });


        generarCalendario();
        cargarEventosDesdeDiaSeleccionado();
    }

    private void generarCalendario() {
        binding.gridCalendario.removeAllViews();

        String nombreMes = new DateFormatSymbols().getMonths()[calendarioActual.get(Calendar.MONTH)];
        int year = calendarioActual.get(Calendar.YEAR);

        binding.textViewMesActual.setText(
                nombreMes.substring(0, 1).toUpperCase() + nombreMes.substring(1) + " " + year
        );

        Calendar calendar = Calendar.getInstance();
        calendar.set(Calendar.YEAR, year);
        calendar.set(Calendar.MONTH, calendarioActual.get(Calendar.MONTH));
        calendar.set(Calendar.DAY_OF_MONTH, 1);

        int primerDiaSemana = calendar.get(Calendar.DAY_OF_WEEK);
        int espaciosAntes = primerDiaSemana - Calendar.MONDAY;

        if (espaciosAntes < 0) {
            espaciosAntes = 6;
        }

        int diasMes = calendar.getActualMaximum(Calendar.DAY_OF_MONTH);

        for (int i = 0; i < espaciosAntes; i++) {
            agregarCeldaVacia();
        }

        for (int dia = 1; dia <= diasMes; dia++) {
            agregarCeldaDia(dia, year, calendarioActual.get(Calendar.MONTH) + 1);
        }
    }

    private void agregarCeldaVacia() {
        TextView textView = (TextView) LayoutInflater.from(this)
                .inflate(R.layout.item_dia_calendario, binding.gridCalendario, false);

        textView.setText("");
        textView.setLayoutParams(crearParametrosCelda());

        binding.gridCalendario.addView(textView);
    }

    private void agregarCeldaDia(int dia, int year, int month) {
        TextView textView = (TextView) LayoutInflater.from(this)
                .inflate(R.layout.item_dia_calendario, binding.gridCalendario, false);

        textView.setText(String.valueOf(dia));
        textView.setLayoutParams(crearParametrosCelda());

        if (esDiaSeleccionado(dia, month, year)) {
            textView.setBackgroundResource(R.drawable.bg_dia_seleccionado);
        } else {
            textView.setBackgroundColor(Color.TRANSPARENT);
        }

        textView.setOnClickListener(view -> {
            diaSeleccionado.set(Calendar.YEAR, year);
            diaSeleccionado.set(Calendar.MONTH, month - 1);
            diaSeleccionado.set(Calendar.DAY_OF_MONTH, dia);

            generarCalendario();
            cargarEventosDesdeDiaSeleccionado();
        });

        binding.gridCalendario.addView(textView);
    }

    private boolean tieneEventoUnico(int dia, int month, int year) {
        for (Evento evento : listaEventos) {
            if (evento.getPeriodicidad().equals("UNICA")
                    && evento.getDay() == dia
                    && evento.getMonth() == month
                    && evento.getYear() == year) {
                return true;
            }
        }

        return false;
    }

    private boolean tieneEventoAnual(int dia, int month) {
        for (Evento evento : listaEventos) {
            if (evento.getPeriodicidad().equals("ANUAL")
                    && evento.getDay() == dia
                    && evento.getMonth() == month) {
                return true;
            }
        }

        return false;
    }

    private boolean esDiaSeleccionado(int dia, int month, int year) {
        return diaSeleccionado.get(Calendar.DAY_OF_MONTH) == dia
                && diaSeleccionado.get(Calendar.MONTH) + 1 == month
                && diaSeleccionado.get(Calendar.YEAR) == year;
    }

    private void cargarEventosDesdeDiaSeleccionado() {
        ArrayList<Evento> eventosFiltrados = new ArrayList<>();

        Calendar desde = Calendar.getInstance();
        desde.set(Calendar.YEAR, diaSeleccionado.get(Calendar.YEAR));
        desde.set(Calendar.MONTH, diaSeleccionado.get(Calendar.MONTH));
        desde.set(Calendar.DAY_OF_MONTH, diaSeleccionado.get(Calendar.DAY_OF_MONTH));
        desde.set(Calendar.HOUR_OF_DAY, 0);
        desde.set(Calendar.MINUTE, 0);
        desde.set(Calendar.SECOND, 0);
        desde.set(Calendar.MILLISECOND, 0);

        for (Evento evento : EventoStorage.obtenerEventos(this)) {
            Calendar fechaEvento = FechaUtils.obtenerFechaObjetivo(evento);

            if (!fechaEvento.before(desde)) {
                eventosFiltrados.add(evento);
            }
        }

        eventoAdapter = new EventoAdapter(this, eventosFiltrados, new EventoAdapter.OnEventoClickListener() {
            @Override
            public void onEliminarClick(Evento evento) {
                EventoStorage.eliminarEvento(CalendarioActivity.this, evento.getId());
                listaEventos = EventoStorage.obtenerEventos(CalendarioActivity.this);
                generarCalendario();
                cargarEventosDesdeDiaSeleccionado();
            }

            @Override
            public void onEventoClick(Evento evento) {
                android.content.Intent intent = new android.content.Intent(CalendarioActivity.this, EventoFormActivity.class);
                intent.putExtra("eventoId", evento.getId());
                startActivity(intent);
            }
        });

        binding.recyclerViewEventos.setAdapter(eventoAdapter);
        binding.recyclerViewEventos.setLayoutManager(new LinearLayoutManager(this));

        if (eventosFiltrados.isEmpty()) {
            binding.textViewSinEventos.setVisibility(View.VISIBLE);
            binding.recyclerViewEventos.setVisibility(View.GONE);
        } else {
            binding.textViewSinEventos.setVisibility(View.GONE);
            binding.recyclerViewEventos.setVisibility(View.VISIBLE);
        }
    }

    @Override
    protected void onResume() {
        super.onResume();

        listaEventos = EventoStorage.obtenerEventos(this);
        generarCalendario();
        cargarEventosDesdeDiaSeleccionado();
    }

    private GridLayout.LayoutParams crearParametrosCelda() {
        GridLayout.LayoutParams params = new GridLayout.LayoutParams();
        params.width = 0;
        params.height = 44;
        params.columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f);
        params.setMargins(2, 2, 2, 2);
        return params;
    }
}