import java.io.*;
import java.util.*;

class ProcesadorCalificaciones {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);

        // Pedir archivos al usuario
        System.out.print("Ingrese el nombre del archivo de entrada: ");
        String archivoEntrada = sc.nextLine();
        System.out.print("Ingrese el nombre del archivo de salida: ");
        String archivoSalida = sc.nextLine();

        List<Estudiante> estudiantes = new ArrayList<>();

        // 1. Lectura del archivo de entrada
        try (BufferedReader br = new BufferedReader(new FileReader(archivoEntrada))) {
            String linea;
            while ((linea = br.readLine()) != null) {
                String[] datos = linea.split(",");
                if (datos.length < 3) continue; // validación básica

                String nombre = datos[0];
                String apellido = datos[1];

                double suma = 0;
                int cantidadNotas = datos.length - 2;
                try {
                    for (int i = 2; i < datos.length; i++) {
                        suma += Double.parseDouble(datos[i]);
                    }
                } catch (NumberFormatException e) {
                    System.err.println("Error en calificación: " + linea);
                    continue;
                }

                double promedio = suma / cantidadNotas;
                estudiantes.add(new Estudiante(nombre, apellido, promedio));
            }
        } catch (IOException e) {
            System.err.println("Error de lectura: " + e.getMessage());
            return;
        }

        // 2. Procesamiento: calcular estadísticas de la clase
        if (estudiantes.isEmpty()) {
            System.out.println("No se encontraron estudiantes válidos.");
            return;
        }

        double sumaPromedios = 0;
        Estudiante mejor = estudiantes.getFirst();
        Estudiante peor = estudiantes.getFirst();

        for (Estudiante e : estudiantes) {
            sumaPromedios += e.promedio;
            if (e.promedio > mejor.promedio) mejor = e;
            if (e.promedio < peor.promedio) peor = e;
        }

        double promedioGeneral = sumaPromedios / estudiantes.size();

        // 3. Escritura del archivo de salida
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(archivoSalida))) {
            bw.write("RESULTADOS ACADÉMICOS\n");

            for (Estudiante e : estudiantes) {
                bw.write("------------------------\n");
                bw.write("Estudiante: " + e.nombre + " " + e.apellido + "\n");
                bw.write(String.format("Promedio: %.2f\n", e.promedio));
            }
            bw.write("------------------------\n");

            // Agregar estadísticas globales
            bw.write("\nRESUMEN DE LA CLASE\n");
            bw.write("------------------------\n");
            bw.write(String.format("Promedio General: %.2f\n", promedioGeneral));
            bw.write("Mejor Estudiante: " + mejor.nombre + " " + mejor.apellido +
                    " (Promedio: " + String.format("%.2f", mejor.promedio) + ")\n");
            bw.write("Peor Estudiante: " + peor.nombre + " " + peor.apellido +
                    " (Promedio: " + String.format("%.2f", peor.promedio) + ")\n");
            bw.write("------------------------\n");

            System.out.println("Archivo de resultados generado correctamente");
        } catch (IOException e) {
            System.err.println("Error de escritura: " + e.getMessage());
        }
    }

    // Clase auxiliar para representar al estudiante
    static class Estudiante {
        String nombre, apellido;
        double promedio;

        Estudiante(String n, String a, double p) {
            nombre = n;
            apellido = a;
            promedio = p;
        }
    }
}
