package com.example.lab5_20220229.models;

public class Evento {

    private int id;
    private String nombre;
    private int year;
    private int month;
    private int day;
    private int hour;
    private int minute;
    private boolean tieneHora;
    private String periodicidad;
    private int diasAntesNotificacion;

    public Evento() {
    }

    public Evento(int id, String nombre, int year, int month, int day, int hour, int minute,
                  boolean tieneHora, String periodicidad, int diasAntesNotificacion) {
        this.id = id;
        this.nombre = nombre;
        this.year = year;
        this.month = month;
        this.day = day;
        this.hour = hour;
        this.minute = minute;
        this.tieneHora = tieneHora;
        this.periodicidad = periodicidad;
        this.diasAntesNotificacion = diasAntesNotificacion;
    }

    public int getId() {
        return id;
    }

    public String getNombre() {
        return nombre;
    }

    public int getYear() {
        return year;
    }

    public int getMonth() {
        return month;
    }

    public int getDay() {
        return day;
    }

    public int getHour() {
        return hour;
    }

    public int getMinute() {
        return minute;
    }

    public boolean isTieneHora() {
        return tieneHora;
    }

    public String getPeriodicidad() {
        return periodicidad;
    }

    public int getDiasAntesNotificacion() {
        return diasAntesNotificacion;
    }

    public void setId(int id) {
        this.id = id;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public void setYear(int year) {
        this.year = year;
    }

    public void setMonth(int month) {
        this.month = month;
    }

    public void setDay(int day) {
        this.day = day;
    }

    public void setHour(int hour) {
        this.hour = hour;
    }

    public void setMinute(int minute) {
        this.minute = minute;
    }

    public void setTieneHora(boolean tieneHora) {
        this.tieneHora = tieneHora;
    }

    public void setPeriodicidad(String periodicidad) {
        this.periodicidad = periodicidad;
    }

    public void setDiasAntesNotificacion(int diasAntesNotificacion) {
        this.diasAntesNotificacion = diasAntesNotificacion;
    }
}