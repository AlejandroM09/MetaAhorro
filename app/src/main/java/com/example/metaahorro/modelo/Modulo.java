package com.example.metaahorro.modelo;

public class Modulo {
    private long id;
    private String nombre;
    private double planeado;
    private double ganado;

    public Modulo(long id, String nombre, double planeado, double ganado) {
        this.id = id;
        this.nombre = nombre;
        this.planeado = planeado;
        this.ganado = ganado;
    }

    public long getId() { return id; }
    public String getNombre() { return nombre; }
    public double getPlaneado() { return planeado; }
    public double getGanado() { return ganado; }
}
