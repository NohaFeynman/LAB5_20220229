package com.example.lab5_20220229.utils;

import static android.Manifest.permission.POST_NOTIFICATIONS;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.Context;
import android.content.pm.PackageManager;
import android.os.Build;

import androidx.core.app.ActivityCompat;
import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;

import com.example.lab5_20220229.R;
import androidx.work.Data;
import androidx.work.OneTimeWorkRequest;
import androidx.work.WorkManager;

import com.example.lab5_20220229.models.Evento;
import com.example.lab5_20220229.workers.NotificacionWorker;

import java.util.Calendar;
import java.util.concurrent.TimeUnit;

public class NotificacionUtils {

    public static final String CANAL_EVENTOS_ANUALES = "canal_eventos_anuales";
    public static final String CANAL_EVENTOS_UNICOS = "canal_eventos_unicos";

    public static void crearCanales(Context context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel canalAnual = new NotificationChannel(
                    CANAL_EVENTOS_ANUALES,
                    "Eventos anuales",
                    NotificationManager.IMPORTANCE_HIGH
            );
            canalAnual.setDescription("Canal para recordatorios de eventos anuales");

            NotificationChannel canalUnico = new NotificationChannel(
                    CANAL_EVENTOS_UNICOS,
                    "Eventos únicos",
                    NotificationManager.IMPORTANCE_DEFAULT
            );
            canalUnico.setDescription("Canal para recordatorios de eventos únicos");

            NotificationManager manager = context.getSystemService(NotificationManager.class);
            manager.createNotificationChannel(canalAnual);
            manager.createNotificationChannel(canalUnico);
        }
    }

    public static void lanzarNotificacion(
            Context context,
            int notificationId,
            String nombreEvento,
            String fechaEvento,
            String periodicidad
    ) {
        String canalId;

        if (periodicidad.equals("ANUAL")) {
            canalId = CANAL_EVENTOS_ANUALES;
        } else {
            canalId = CANAL_EVENTOS_UNICOS;
        }

        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, canalId)
                //.setSmallIcon(R.drawable.ic_notificaciones)
                .setSmallIcon(android.R.drawable.ic_dialog_info)
                .setContentTitle(nombreEvento)
                .setContentText("Fecha del evento: " + fechaEvento)
                .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                .setAutoCancel(true);

        NotificationManagerCompat manager = NotificationManagerCompat.from(context);

        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
                ActivityCompat.checkSelfPermission(context, POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED) {
            android.util.Log.d("LAB5_NOTIF", "Intentando lanzar notificación");
            manager.notify(notificationId, builder.build());
        } else {
            android.util.Log.d("LAB5_NOTIF", "Sin permiso de notificación");
        }
    }

    public static void programarNotificacion(Context context, Evento evento) {
        Calendar fechaEvento = FechaUtils.obtenerFechaObjetivo(evento);
        fechaEvento.add(Calendar.DAY_OF_MONTH, -evento.getDiasAntesNotificacion());

        long delayMillis = fechaEvento.getTimeInMillis() - Calendar.getInstance().getTimeInMillis();

        if (delayMillis < 0) {
            delayMillis = 0;
        }

        Data data = new Data.Builder()
                .putInt("eventoId", evento.getId())
                .putString("nombre", evento.getNombre())
                .putString("fecha", FechaUtils.formatearFecha(evento))
                .putString("periodicidad", evento.getPeriodicidad())
                .build();

        OneTimeWorkRequest request = new OneTimeWorkRequest.Builder(NotificacionWorker.class)
                .setInputData(data)
                .setInitialDelay(delayMillis, TimeUnit.MILLISECONDS)
                .addTag("evento_" + evento.getId())
                .build();

        WorkManager.getInstance(context).enqueue(request);
    }

    public static void cancelarNotificacion(Context context, int eventoId) {
        WorkManager.getInstance(context).cancelAllWorkByTag("evento_" + eventoId);
    }
}