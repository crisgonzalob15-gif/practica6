package practica06;

import java.util.Locale;
import java.util.concurrent.ThreadLocalRandom;

public class TareaDocente implements Runnable {
    private static final Object LOCK_IMPRESION = new Object();
    private static final int NUM_ESTUDIANTES = 30;
    private static final int NUM_NOTAS = 10;

    private final int idDocente;
    private final double[][] est = new double[NUM_ESTUDIANTES][12];

    public TareaDocente(int idDocente) {
        this.idDocente = idDocente;
    }

    @Override
    public void run() {
        double sumaPromediosCurso = 0;
        int aprobados = 0;
        int suspensos = 0;
        int reprobados = 0;

        for (int estudiante = 0; estudiante < NUM_ESTUDIANTES; estudiante++) {
            double sumNotas = 0;

            for (int nota = 0; nota < NUM_NOTAS; nota++) {
                double calificacion = redondear(ThreadLocalRandom.current().nextDouble(0.0, 10.0), 1);

                if (calificacion <= 2.0) {
                    calificacion = redondear(ThreadLocalRandom.current().nextDouble(2.1, 10.0), 1);
                }

                est[estudiante][nota] = calificacion;
                sumNotas += calificacion;
            }

            double promedio = redondear(sumNotas, 1);
            est[estudiante][10] = promedio;

            int codigoEstado = estado(promedio);
            est[estudiante][11] = codigoEstado;

            sumaPromediosCurso += promedio;

            if (codigoEstado == 1) {
                aprobados++;
            } else if (codigoEstado == 2) {
                suspensos++;
            } else {
                reprobados++;
            }
        }

        double promedioTotal = sumaPromediosCurso / NUM_ESTUDIANTES;
        double pctAprobados = (aprobados * 100.0) / NUM_ESTUDIANTES;
        double pctSuspensos = (suspensos * 100.0) / NUM_ESTUDIANTES;
        double pctReprobados = (reprobados * 100.0) / NUM_ESTUDIANTES;

        imprimirTablaDocente(promedioTotal, pctAprobados, pctSuspensos, pctReprobados);
    }

    public int estado(double promedio) {
        if (promedio >= 70) {
            return 1;
        } else if (promedio >= 65 && promedio < 70) {
            return 2;
        } else {
            return 3;
        }
    }

    private String nombreEstado(double codigo) {
        if (codigo == 1) return "APROBADO";
        if (codigo == 2) return "SUSPENSO";
        return "REPROBADO";
    }

    private void imprimirTablaDocente(double promedioTotal, double pctApr, double pctSus, double pctRep) {
        StringBuilder sb = new StringBuilder();
        sb.append("\nDOCENTE ").append(idDocente).append("  |  HILO: ").append(Thread.currentThread().getName()).append("\n");
        sb.append(String.format("%-13s", "ESTUDIANTE"));
        for (int i = 1; i <= NUM_NOTAS; i++) {
            sb.append(String.format("%-7s", "NOTA" + i));
        }
        sb.append(String.format("%-10s %-10s\n", "PROMEDIO", "ESTADO"));

        for (int i = 0; i < NUM_ESTUDIANTES; i++) {
            sb.append(String.format("%-13s", "estudiante" + (i + 1)));
            for (int j = 0; j < NUM_NOTAS; j++) {
                sb.append(String.format(Locale.US, "%-7.1f", est[i][j]));
            }
            sb.append(String.format(Locale.US, "%-10.1f %-10s\n", est[i][10], nombreEstado(est[i][11])));
        }

        sb.append(String.format(Locale.US, "\nPromedio total:   %.1f/100\n", promedioTotal));
        sb.append(String.format(Locale.US, "%% de Aprobados:   %.0f%%\n", pctApr));
        sb.append(String.format(Locale.US, "%% de Suspensos:   %.0f%%\n", pctSus));
        sb.append(String.format(Locale.US, "%% de Reprobados:  %.0f%%\n", pctRep));

        synchronized (LOCK_IMPRESION) {
            System.out.print(sb.toString());
        }
    }

    private double redondear(double valor, int decimales) {
        double factor = Math.pow(10, decimales);
        return Math.round(valor * factor) / factor;
    }
}
