package com.ajs.tpo.repository;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import com.ajs.tpo.model.Actividad;

// Almacena en memoria las instancias de Actividad, indexadas por id unico. No contiene logica de negocio
public class ActividadRepository {

    private final Map<Integer, Actividad> actividades = new LinkedHashMap<>();
    private int siguienteId = 1;

    public int generarId() {
        while (actividades.containsKey(siguienteId)) {
            siguienteId++;
        }
        return siguienteId++;
    }

    // Alta. Falla si ya existe un elemento con ese id
    public void agregar(Actividad actividad) {
        if (actividad == null) throw new IllegalArgumentException("Actividad nula");
        if (actividades.containsKey(actividad.getId())) {
            throw new IllegalArgumentException("Ya existe actividad con id " + actividad.getId());
        }
        actividades.put(actividad.getId(), actividad);
    }

    public Optional<Actividad> buscarPorId(int id) {
        return Optional.ofNullable(actividades.get(id));
    }

    public boolean existe(int id) {
        return actividades.containsKey(id);
    }

    // Baja. Devuelve true si existia
    public boolean eliminar(int id) {
        return actividades.remove(id) != null;
    }

    // Copia de la lista, en orden de alta
    public List<Actividad> listar() {
        return new ArrayList<>(actividades.values());
    }

    public int cantidad() {
        return actividades.size();
    }
}