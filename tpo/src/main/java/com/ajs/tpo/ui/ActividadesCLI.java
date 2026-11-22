package com.ajs.tpo.ui;

import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

import com.ajs.tpo.algorithm.SeleccionActividadesDinamica;
import com.ajs.tpo.model.Actividad;
import com.ajs.tpo.service.ActividadService;

public class ActividadesCLI implements ModuloCLI {

    private static final int MAX_PASOS_MOSTRADOS = 20;

    private final Consola consola;
    private final ActividadService actividades;

    public ActividadesCLI(Consola consola, ActividadService actividades) {
        this.consola = consola;
        this.actividades = actividades;
    }

    @Override
    public String nombre() { return "Actividades compatibles"; }

    @Override
    public void ejecutar() {
        int op;
        do {
            consola.titulo("Actividades");
            System.out.println("1. Listar   2. Crear   3. Modificar   4. Eliminar");
            System.out.println("5. Seleccionar actividades compatibles de mayor interes   0. Volver");
            consola.cierre();
            op = consola.leerOpcion("Opcion: ");
            final int opcion = op;
            consola.seguro(() -> accion(opcion));
        } while (op != 0);
    }

    private void accion(int op) {
        switch (op) {
            case 1 -> consola.listado("Listado de actividades", filas(actividades.listar()));
            case 2 -> consola.mensaje("Creada: " + fila(actividades.crear(
                    consola.leerTexto("Nombre: "), leerHora("Hora de inicio (HH:mm): "),
                    leerHora("Hora de fin (HH:mm): "), consola.leerInt("Interes (entero >= 0): "))));
            case 3 -> consola.mensaje("Modificada: " + fila(actividades.modificar(
                    consola.leerInt("Id: "), consola.leerTexto("Nombre: "), leerHora("Hora de inicio (HH:mm): "),
                    leerHora("Hora de fin (HH:mm): "), consola.leerInt("Interes: "))));
            case 4 -> { actividades.eliminar(consola.leerInt("Id: ")); consola.mensaje("Eliminada."); }
            case 5 -> seleccionar();
            case 0 -> { }
            default -> consola.mensaje("Opcion invalida.");
        }
    }

    private void seleccionar() {
        SeleccionActividadesDinamica.Resultado r = actividades.seleccionarActividades();

        consola.listado("Actividades elegidas (orden cronologico)", filas(r.getSeleccionadas()));
        System.out.println("Interes total obtenido: " + r.getInteresTotal());

        System.out.println("Decisiones principales:");
        int mostrados = 0;
        for (String paso : r.getPasos()) {
            if (mostrados == MAX_PASOS_MOSTRADOS) {
                System.out.println("  ... (" + (r.getPasos().size() - mostrados) + " pasos mas registrados)");
                break;
            }
            System.out.println("  " + paso);
            mostrados++;
        }
        consola.cierre();
    }

    // formatos "9:30" o "09:30"
    private LocalTime leerHora(String mensaje) {
        while (true) {
            String t = consola.leerTexto(mensaje);
            try {
                return LocalTime.parse(t.length() == 4 && t.charAt(1) == ':' ? "0" + t : t);
            } catch (DateTimeParseException e) {
                consola.mensaje("Formato invalido. Ejemplo: 09:30");
            }
        }
    }

    private List<String> filas(List<Actividad> lista) {
        List<String> filas = new ArrayList<>();
        for (Actividad a : lista) filas.add(fila(a));
        return filas;
    }

    private static String fila(Actividad a) {
        return String.format("[%d] %-26s %s - %s  interes: %d",
                a.getId(), a.getNombre(), a.getInicio(), a.getFin(), a.getInteres());
    }
}