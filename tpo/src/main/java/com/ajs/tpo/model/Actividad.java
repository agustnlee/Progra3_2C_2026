package com.ajs.tpo.model;

import java.time.LocalTime;

// Actividad con horario de inicio y fin (dentro de un mismo dia) y un puntaje de interes
// puede comenzar en el mismo momento en que termina otra, pero la duracion debe ser positiva

public class Actividad {

    private final int id;
    private String nombre;
    private LocalTime inicio;
    private LocalTime fin;
    private int interes;

    public Actividad(int id, String nombre, LocalTime inicio, LocalTime fin, int interes) {
        validar(nombre, inicio, fin, interes);
        this.id = id;
        this.nombre = nombre.trim();
        this.inicio = inicio;
        this.fin = fin;
        this.interes = interes;
    }

    // Se modifica todo junto para validar la consistencia inicio < fin
    public void modificar(String nombre, LocalTime inicio, LocalTime fin, int interes) {
        validar(nombre, inicio, fin, interes);
        this.nombre = nombre.trim();
        this.inicio = inicio;
        this.fin = fin;
        this.interes = interes;
    }

    private static void validar(String nombre, LocalTime inicio, LocalTime fin, int interes) {
        if (nombre == null || nombre.isBlank()) throw new IllegalArgumentException("El nombre no puede estar vacio");
        if (inicio == null || fin == null) throw new IllegalArgumentException("El inicio y el fin son obligatorios");
        if (!inicio.isBefore(fin)) throw new IllegalArgumentException("La hora de inicio debe ser anterior a la de fin");
        if (interes < 0) throw new IllegalArgumentException("El interes no puede ser negativo");
    }

    public int getId() { return id; }
    public String getNombre() { return nombre; }
    public LocalTime getInicio() { return inicio; }
    public LocalTime getFin() { return fin; }
    public int getInteres() { return interes; }

    @Override
    public String toString() {
        return "Actividad{id=" + id + ", nombre='" + nombre + "', " + inicio + "-" + fin + ", interes=" + interes + "}";
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Actividad)) return false;
        return id == ((Actividad) o).id;
    }

    @Override
    public int hashCode() { return Integer.hashCode(id); }
}