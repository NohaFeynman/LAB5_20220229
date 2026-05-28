package com.example.lab5_20220229.utils;

import com.example.lab5_20220229.models.Evento;

import java.util.Calendar;
import java.util.concurrent.TimeUnit;

public class FechaUtils {

    public static String formatearFecha(Evento evento) {
        String fecha = evento.getDay() + "/" + evento.getMonth() + "/" + evento.getYear();

        if (evento.isTieneHora()) {
            String hora = String.format("%02d:%02d", evento.getHour(), evento.getMinute());
            fecha = fecha + " " + hora;
        }

        return fecha;
    }

    public static Calendar obtenerFechaObjetivo(Evento evento) {
        Calendar ahora = Calendar.getInstance();

        Calendar fecha = Calendar.getInstance();
        fecha.set(Calendar.YEAR, evento.getYear());
        fecha.set(Calendar.MONTH, evento.getMonth() - 1);
        fecha.set(Calendar.DAY_OF_MONTH, evento.getDay());

        if (evento.isTieneHora()) {
            fecha.set(Calendar.HOUR_OF_DAY, evento.getHour());
            fecha.set(Calendar.MINUTE, evento.getMinute());
        } else {
            fecha.set(Calendar.HOUR_OF_DAY, 0);
            fecha.set(Calendar.MINUTE, 0);
        }

        fecha.set(Calendar.SECOND, 0);
        fecha.set(Calendar.MILLISECOND, 0);

        if (evento.getPeriodicidad().equals("ANUAL")) {
            fecha.set(Calendar.YEAR, ahora.get(Calendar.YEAR));

            if (fecha.before(ahora)) {
                fecha.add(Calendar.YEAR, 1);
            }
        }

        return fecha;
    }

    public static String calcularTiempoRestante(Evento evento) {
        Calendar ahora = Calendar.getInstance();
        Calendar fechaObjetivo = obtenerFechaObjetivo(evento);

        long diferenciaMillis = fechaObjetivo.getTimeInMillis() - ahora.getTimeInMillis();

        if (diferenciaMillis < 0) {
            return "Evento vencido";
        }

        long dias = TimeUnit.MILLISECONDS.toDays(diferenciaMillis);
        long horas = TimeUnit.MILLISECONDS.toHours(diferenciaMillis) % 24;

        if (dias > 0) {
            return "Faltan " + dias + " días y " + horas + " horas";
        } else if (horas > 0) {
            return "Faltan " + horas + " horas";
        } else {
            long minutos = TimeUnit.MILLISECONDS.toMinutes(diferenciaMillis) % 60;
            return "Faltan " + minutos + " minutos";
        }
    }
}