package com.ajs.tpo.service;

import java.time.LocalTime;
import java.util.List;

import com.ajs.tpo.algorithm.SeleccionActividadesDinamica;
import com.ajs.tpo.model.Actividad;
import com.ajs.tpo.repository.ActividadRepository;

// Gestion de actividades y seleccion del conjunto compatible de mayor interes
public class ActividadService {

    private final ActividadRepository actividades;

    public ActividadService(ActividadRepository actividades) {
        this.actividades = actividades;
    }

    public Actividad crear(String nombre, LocalTime inicio, LocalTime fin, int interes) {
        return crear(actividades.generarId(), nombre, inicio, fin, interes);
    }

    // Alta con id fijo para pruebas y datos de ejemplo
    public Actividad crear(int id, String nombre, LocalTime inicio, LocalTime fin, int interes) {
        Actividad a = new Actividad(id, nombre, inicio, fin, interes); // valida inicio < fin e interes >= 0
        actividades.agregar(a);
        return a;
    }

    public Actividad modificar(int id, String nombre, LocalTime inicio, LocalTime fin, int interes) {
        Actividad a = obtener(id);
        a.modificar(nombre, inicio, fin, interes);
        return a;
    }

    public void eliminar(int id) {
        obtener(id);
        actividades.eliminar(id);
    }

    public Actividad obtener(int id) {
        return actividades.buscarPorId(id)
                .orElseThrow(() -> new IllegalArgumentException("No existe la actividad con id " + id));
    }

    public List<Actividad> listar() {
        return actividades.listar();
    }

    // aplicacion algoritmo
    public SeleccionActividadesDinamica.Resultado seleccionarActividades() {
        return SeleccionActividadesDinamica.ejecutar(actividades.listar());
    }
}