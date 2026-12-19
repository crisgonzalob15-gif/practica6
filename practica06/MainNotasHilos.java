package practica06;

import java.util.ArrayList;
import java.util.List;

public class MainNotasHilos {
    private static final int NUM_DOCENTES = 5;

    public static void main(String[] args) {
        System.out.println("Iniciando registro concurrente de notas (5 Docentes x 30 Estudiantes)...");

        List<Thread> hilos = new ArrayList<>();

        for (int i = 1; i <= NUM_DOCENTES; i++) {
            Runnable tarea = new TareaDocente(i);
            Thread hilo = new Thread(tarea, "Hilo-Docente-" + i);
            hilos.add(hilo);
            hilo.start();
        }

        for (Thread hilo : hilos) {
            try {
                hilo.join();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                System.err.println("Error esperando al hilo: " + hilo.getName());
            }
        }

        System.out.println("\nRegistro y calculo de calificaciones completado para los 5 docentes.");
    }
}
