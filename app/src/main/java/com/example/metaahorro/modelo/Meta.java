package com.example.metaahorro.modelo;

public class Meta {
    private String nombre;
    private double objetivo;

    public Meta(String nombre, double objetivo) {
        this.nombre = nombre;
        this.objetivo = objetivo;
    }

    public String getNombre() { return nombre; }
    public double getObjetivo() { return objetivo; }
}
