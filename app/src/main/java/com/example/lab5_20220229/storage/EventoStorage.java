package com.example.lab5_20220229.storage;

import android.content.Context;
import android.content.SharedPreferences;

import com.example.lab5_20220229.models.Evento;

import java.util.ArrayList;

public class EventoStorage {

    private static final String PREF_NAME = "eventos_pref";
    private static final String KEY_EVENTOS = "eventos";

    public static ArrayList<Evento> obtenerEventos(Context context) {
        SharedPreferences preferences = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        String data = preferences.getString(KEY_EVENTOS, "");

        ArrayList<Evento> eventos = new ArrayList<>();

        if (data.isEmpty()) {
            return eventos;
        }

        String[] filas = data.split("\\n");

        for (String fila : filas) {
            String[] campos = fila.split("\\|");

            if (campos.length == 10) {
                Evento evento = new Evento();
                evento.setId(Integer.parseInt(campos[0]));
                evento.setNombre(campos[1]);
                evento.setYear(Integer.parseInt(campos[2]));
                evento.setMonth(Integer.parseInt(campos[3]));
                evento.setDay(Integer.parseInt(campos[4]));
                evento.setHour(Integer.parseInt(campos[5]));
                evento.setMinute(Integer.parseInt(campos[6]));
                evento.setTieneHora(Boolean.parseBoolean(campos[7]));
                evento.setPeriodicidad(campos[8]);
                evento.setDiasAntesNotificacion(Integer.parseInt(campos[9]));

                eventos.add(evento);
            }
        }

        return eventos;
    }

    public static void guardarEventos(Context context, ArrayList<Evento> eventos) {
        StringBuilder builder = new StringBuilder();

        for (Evento evento : eventos) {
            builder.append(evento.getId()).append("|")
                    .append(evento.getNombre()).append("|")
                    .append(evento.getYear()).append("|")
                    .append(evento.getMonth()).append("|")
                    .append(evento.getDay()).append("|")
                    .append(evento.getHour()).append("|")
                    .append(evento.getMinute()).append("|")
                    .append(evento.isTieneHora()).append("|")
                    .append(evento.getPeriodicidad()).append("|")
                    .append(evento.getDiasAntesNotificacion())
                    .append("\n");
        }

        SharedPreferences preferences = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = preferences.edit();
        editor.putString(KEY_EVENTOS, builder.toString());
        editor.apply();
    }

    public static void agregarEvento(Context context, Evento evento) {
        ArrayList<Evento> eventos = obtenerEventos(context);
        eventos.add(evento);
        guardarEventos(context, eventos);
    }

    public static void eliminarEvento(Context context, int id) {
        ArrayList<Evento> eventos = obtenerEventos(context);

        for (int i = 0; i < eventos.size(); i++) {
            if (eventos.get(i).getId() == id) {
                eventos.remove(i);
                break;
            }
        }

        guardarEventos(context, eventos);
    }

    public static void actualizarEvento(Context context, Evento eventoActualizado) {
        ArrayList<Evento> eventos = obtenerEventos(context);

        for (int i = 0; i < eventos.size(); i++) {
            if (eventos.get(i).getId() == eventoActualizado.getId()) {
                eventos.set(i, eventoActualizado);
                break;
            }
        }

        guardarEventos(context, eventos);
    }

    public static int generarNuevoId(Context context) {
        ArrayList<Evento> eventos = obtenerEventos(context);
        int mayorId = 0;

        for (Evento evento : eventos) {
            if (evento.getId() > mayorId) {
                mayorId = evento.getId();
            }
        }

        return mayorId + 1;
    }
}