package com.example.metaahorro.modelo;

public class Progreso {
    private final double ganado;
    private final double objetivo;

    public Progreso(double ganado, double objetivo) {
        this.ganado = ganado;
        this.objetivo = objetivo;
    }

    public double getGanado() { return ganado; }
    public double getObjetivo() { return objetivo; }
    public double getPorcentaje() { return ganado / objetivo * 100.0; }
    public double getExcedente() { return ganado - objetivo; }
    public double getFaltante() { return objetivo - ganado; }
    public boolean isSuperada() { return ganado >= objetivo; }
}
