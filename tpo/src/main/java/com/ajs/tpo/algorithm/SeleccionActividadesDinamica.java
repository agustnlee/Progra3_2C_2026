package com.ajs.tpo.algorithm;

import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

import com.ajs.tpo.model.Actividad;

// Seleccion de actividades compatibles de mayor interes total con Programacion Dinamica
//  Una actividad puede empezar justo cuando termina otra.

public class SeleccionActividadesDinamica {

    public static final int MAX_PASOS = 200;

    public static class Resultado {
        private final List<Actividad> seleccionadas;
        private final long interesTotal;
        private final List<String> pasos;

        private Resultado(List<Actividad> seleccionadas, long interesTotal, List<String> pasos) {
            this.seleccionadas = Collections.unmodifiableList(new ArrayList<>(seleccionadas));
            this.interesTotal = interesTotal;
            this.pasos = Collections.unmodifiableList(new ArrayList<>(pasos));
        }

        // En orden cronologico
        public List<Actividad> getSeleccionadas() { return seleccionadas; }
        public long getInteresTotal() { return interesTotal; }
        public List<String> getPasos() { return pasos; }
    }



    public static Resultado ejecutar(List<Actividad> actividades) {
        if (actividades == null) {
            throw new IllegalArgumentException("La lista de actividades no puede ser null");
        }
        for (Actividad a : actividades) {
            if (a == null) throw new IllegalArgumentException("La lista de actividades no puede contener nulos");
        }


        List<String> pasos = new ArrayList<>();

        // Orden por hora de fin (desempate por inicio e id)
        List<Actividad> actividades_ordenadas = new ArrayList<>(actividades);
        actividades_ordenadas.sort(Comparator.comparing(Actividad::getFin)
                .thenComparing(Actividad::getInicio)
                .thenComparingInt(Actividad::getId));

        int n = actividades_ordenadas.size();
        if (n == 0) {
            registrar(pasos, "No hay actividades para seleccionar");
            return new Resultado(Collections.emptyList(), 0, pasos);
        }
        registrar(pasos, "Actividades ordenadas por hora de fin");


        // mejorInteres[i]: maximo interes usando solo las primeras i actividades (ordenadas por fin) [0] = 0
        // ultima[i]: posicion de actividades que no se superponen con la i-esima 
        

        long[] mejorInteres = new long[n + 1];
        int[] ultima = new int[n + 1];

        // Construccion soluciones parciales optimas
        for (int i = 1; i <= n; i++) {
            Actividad actividad_actual = actividades_ordenadas.get(i - 1);
            ultima[i] = posicionQueTerminanHasta(actividades_ordenadas, actividad_actual.getInicio()); // max segmentacion

            long sinElegir = mejorInteres[i - 1];
            long eligiendo = actividad_actual.getInteres() + mejorInteres[ultima[i]];
            mejorInteres[i] = Math.max(sinElegir, eligiendo);

            registrar(pasos, actividad_actual.getNombre() + " (" + actividad_actual.getInicio() + "-" + actividad_actual.getFin() + ", interes "
                    + actividad_actual.getInteres() + "): ultima compatible = "
                    + (ultima[i] == 0 ? "ninguna" : actividades_ordenadas.get(ultima[i] - 1).getNombre())
                    + " | sin elegir " + sinElegir + ", eligiendo " + eligiendo
                    + " -> " + (eligiendo > sinElegir ? "se elige" : "no se elige")
                    + " (mejorInteres = " + mejorInteres[i] + ")");
        }

        // reconstruccion 
        List<Actividad> elegidas = new ArrayList<>();
        int i = n;
        while (i > 0) {
            if (mejorInteres[i] != mejorInteres[i - 1]) { // la actividad i fue necesaria
                elegidas.add(actividades_ordenadas.get(i - 1));
                registrar(pasos, "Reconstruccion: se incluye " + actividades_ordenadas.get(i - 1).getNombre());
                i = ultima[i]; // para que no se solapen
            } else {
                i--;
            }
        }
        Collections.reverse(elegidas);

        return new Resultado(elegidas, mejorInteres[n], pasos);
    }

    // Busqueda binaria, devuelve del array ordenado, la posicion ultima que a mas tardar terminan en hora
    // Actividades anteriores no superpuestas
    private static int posicionQueTerminanHasta(List<Actividad> actividades_ordenadas, LocalTime hora) {
        int desde = 0;
        int hasta = actividades_ordenadas.size();
        while (desde < hasta) {
            int medio = (desde + hasta) >>> 1;
            if (!actividades_ordenadas.get(medio).getFin().isAfter(hora)) {
                desde = medio + 1;
            } else {
                hasta = medio;
            }
        }
        return desde;
    }

    private static void registrar(List<String> pasos, String paso) {
        if (pasos.size() < MAX_PASOS) pasos.add(paso);
    }
}