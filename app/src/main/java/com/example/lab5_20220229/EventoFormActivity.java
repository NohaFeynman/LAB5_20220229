package com.example.lab5_20220229;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.lab5_20220229.databinding.ActivityEventoFormBinding;
import com.example.lab5_20220229.models.Evento;
import com.example.lab5_20220229.storage.EventoStorage;
import com.example.lab5_20220229.utils.NotificacionUtils;
import java.util.Calendar;

public class EventoFormActivity extends AppCompatActivity {

    ActivityEventoFormBinding binding;

    int selectedYear = -1;
    int selectedMonth = -1;
    int selectedDay = -1;
    int selectedHour = 0;
    int selectedMinute = 0;
    boolean tieneHora = false;

    String[] opcionesPlazo = {
            "1 semana antes",
            "3 días antes",
            "1 día antes",
            "El mismo día"
    };

    int[] valoresPlazo = {7, 3, 1, 0};

    int eventoIdEditar = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        binding = ActivityEventoFormBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        configurarSpinner();

        eventoIdEditar = getIntent().getIntExtra("eventoId", -1);

        if (eventoIdEditar != -1) {
            cargarEventoParaEditar(eventoIdEditar);
        }

        binding.buttonFecha.setOnClickListener(view -> mostrarDatePicker());
        binding.buttonHora.setOnClickListener(view -> mostrarTimePicker());
        binding.buttonGuardar.setOnClickListener(view -> guardarEvento());
    }

    private void configurarSpinner() {
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                opcionesPlazo
        );

        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        binding.spinnerPlazo.setAdapter(adapter);
        binding.spinnerPlazo.setSelection(2);
    }

    private void mostrarDatePicker() {
        Calendar calendar = Calendar.getInstance();

        DatePickerDialog dialog = new DatePickerDialog(
                this,
                (datePicker, year, month, day) -> {
                    selectedYear = year;
                    selectedMonth = month + 1;
                    selectedDay = day;

                    String fecha = selectedDay + "/" + selectedMonth + "/" + selectedYear;
                    binding.buttonFecha.setText(fecha);
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
        );

        dialog.show();
    }

    private void mostrarTimePicker() {
        Calendar calendar = Calendar.getInstance();

        TimePickerDialog dialog = new TimePickerDialog(
                this,
                (timePicker, hour, minute) -> {
                    selectedHour = hour;
                    selectedMinute = minute;
                    tieneHora = true;

                    String hora = String.format("%02d:%02d", selectedHour, selectedMinute);
                    binding.buttonHora.setText(hora);
                },
                calendar.get(Calendar.HOUR_OF_DAY),
                calendar.get(Calendar.MINUTE),
                true
        );

        dialog.show();
    }

    private void guardarEvento() {
        String nombre = binding.editTextNombre.getText().toString().trim();

        if (nombre.isEmpty()) {
            binding.editTextNombre.setError("Ingrese el nombre del evento");
            return;
        }

        if (selectedYear == -1) {
            Toast.makeText(this, "Seleccione una fecha", Toast.LENGTH_SHORT).show();
            return;
        }

        String periodicidad;

        if (binding.radioAnual.isChecked()) {
            periodicidad = "ANUAL";
        } else {
            periodicidad = "UNICA";
        }

        int posicionPlazo = binding.spinnerPlazo.getSelectedItemPosition();
        int diasAntes = valoresPlazo[posicionPlazo];

        int nuevoId;

        if (eventoIdEditar != -1) {
            nuevoId = eventoIdEditar;
        } else {
            nuevoId = EventoStorage.generarNuevoId(this);
        }

        Evento evento = new Evento(
                nuevoId,
                nombre,
                selectedYear,
                selectedMonth,
                selectedDay,
                selectedHour,
                selectedMinute,
                tieneHora,
                periodicidad,
                diasAntes
        );

        if (eventoIdEditar != -1) {
            EventoStorage.actualizarEvento(this, evento);
            Toast.makeText(this, "Evento actualizado", Toast.LENGTH_SHORT).show();
        } else {
            EventoStorage.agregarEvento(this, evento);
            Toast.makeText(this, "Evento guardado", Toast.LENGTH_SHORT).show();
        }
        NotificacionUtils.cancelarNotificacion(this, evento.getId());
        NotificacionUtils.programarNotificacion(this, evento);
        //Toast.makeText(this, "Evento guardado", Toast.LENGTH_SHORT).show();
        finish();
    }
    private void cargarEventoParaEditar(int eventoId) {
        java.util.ArrayList<Evento> eventos = EventoStorage.obtenerEventos(this);

        for (Evento evento : eventos) {
            if (evento.getId() == eventoId) {
                binding.textViewTituloFormulario.setText("Editar evento");

                binding.editTextNombre.setText(evento.getNombre());

                selectedYear = evento.getYear();
                selectedMonth = evento.getMonth();
                selectedDay = evento.getDay();
                selectedHour = evento.getHour();
                selectedMinute = evento.getMinute();
                tieneHora = evento.isTieneHora();

                String fecha = selectedDay + "/" + selectedMonth + "/" + selectedYear;
                binding.buttonFecha.setText(fecha);

                if (tieneHora) {
                    String hora = String.format("%02d:%02d", selectedHour, selectedMinute);
                    binding.buttonHora.setText(hora);
                }

                if (evento.getPeriodicidad().equals("ANUAL")) {
                    binding.radioAnual.setChecked(true);
                } else {
                    binding.radioUnicaVez.setChecked(true);
                }

                if (evento.getDiasAntesNotificacion() == 7) {
                    binding.spinnerPlazo.setSelection(0);
                } else if (evento.getDiasAntesNotificacion() == 3) {
                    binding.spinnerPlazo.setSelection(1);
                } else if (evento.getDiasAntesNotificacion() == 1) {
                    binding.spinnerPlazo.setSelection(2);
                } else {
                    binding.spinnerPlazo.setSelection(3);
                }

                break;
            }
        }
    }
}