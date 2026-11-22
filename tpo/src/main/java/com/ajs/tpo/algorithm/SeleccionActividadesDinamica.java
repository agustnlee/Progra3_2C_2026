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

        // Orden por hora de fin (desempate por inicio e id para que sea siempre determinista)
        List<Actividad> orden = new ArrayList<>(actividades);
        orden.sort(Comparator.comparing(Actividad::getFin)
                .thenComparing(Actividad::getInicio)
                .thenComparingInt(Actividad::getId));

        int n = orden.size();
        if (n == 0) {
            registrar(pasos, "No hay actividades para seleccionar");
            return new Resultado(Collections.emptyList(), 0, pasos);
        }
        registrar(pasos, "Actividades ordenadas por hora de fin");

        // dp[i]: maximo interes usando solo las primeras i actividades (ordenadas por fin)
        // ultima[i]: cantidad de actividades que terminan hasta el inicio de la i-esima
     
        long[] dp = new long[n + 1];
        int[] ultima = new int[n + 1];

        // Recurrencia, dp[i] = max( dp[i-1], interes_i + dp[ultima[i]] )
        for (int i = 1; i <= n; i++) {
            Actividad a = orden.get(i - 1);
            ultima[i] = cantidadQueTerminanHasta(orden, a.getInicio());

            long sinElegir = dp[i - 1];
            long eligiendo = a.getInteres() + dp[ultima[i]];
            dp[i] = Math.max(sinElegir, eligiendo);

            registrar(pasos, a.getNombre() + " (" + a.getInicio() + "-" + a.getFin() + ", interes "
                    + a.getInteres() + "): ultima compatible = "
                    + (ultima[i] == 0 ? "ninguna" : orden.get(ultima[i] - 1).getNombre())
                    + " | sin elegir " + sinElegir + ", eligiendo " + eligiendo
                    + " -> " + (eligiendo > sinElegir ? "se elige" : "no se elige")
                    + " (dp = " + dp[i] + ")");
        }

        // reconstruccion, si dp[i] != dp[i-1], la actividad i fue necesaria
        List<Actividad> elegidas = new ArrayList<>();
        int i = n;
        while (i > 0) {
            if (dp[i] != dp[i - 1]) {
                elegidas.add(orden.get(i - 1));
                registrar(pasos, "Reconstruccion: se incluye " + orden.get(i - 1).getNombre());
                i = ultima[i];
            } else {
                i--;
            }
        }
        Collections.reverse(elegidas);

        return new Resultado(elegidas, dp[n], pasos);
    }

    // Busqueda binaria, como estan ordenadas por fin, las que terminan <= hora forman un prefijo.
    // devuelve el tamanio de ese prefijo ( siendo primer indice cuyo fin es > hora).
    private static int cantidadQueTerminanHasta(List<Actividad> orden, LocalTime hora) {
        int lo = 0;
        int hi = orden.size();
        while (lo < hi) {
            int medio = (lo + hi) >>> 1;
            if (!orden.get(medio).getFin().isAfter(hora)) {
                lo = medio + 1;
            } else {
                hi = medio;
            }
        }
        return lo;
    }

    private static void registrar(List<String> pasos, String paso) {
        if (pasos.size() < MAX_PASOS) pasos.add(paso);
    }
}