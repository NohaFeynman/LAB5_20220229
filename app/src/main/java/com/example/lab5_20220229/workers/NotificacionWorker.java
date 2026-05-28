package com.example.lab5_20220229.workers;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.work.Worker;
import androidx.work.WorkerParameters;

import com.example.lab5_20220229.utils.NotificacionUtils;

public class NotificacionWorker extends Worker {

    public NotificacionWorker(@NonNull Context context, @NonNull WorkerParameters workerParams) {
        super(context, workerParams);
    }

    @NonNull
    @Override
    public Result doWork() {
        String nombre = getInputData().getString("nombre");
        String fecha = getInputData().getString("fecha");
        String periodicidad = getInputData().getString("periodicidad");
        int eventoId = getInputData().getInt("eventoId", 0);

        if (nombre == null || fecha == null || periodicidad == null) {
            return Result.failure();
        }

        NotificacionUtils.crearCanales(getApplicationContext());

        NotificacionUtils.lanzarNotificacion(
                getApplicationContext(),
                eventoId,
                nombre,
                fecha,
                periodicidad
        );

        return Result.success();
    }
}