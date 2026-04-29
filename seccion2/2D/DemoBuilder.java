package mx.cetys.biblioteca.prestamo;

import java.time.LocalDate;

/**
 * Demostración del patrón Builder con tres combinaciones de atributos opcionales.
 */
public class DemoBuilder {

    public static void main(String[] args) {

        Estudiante ana    = new Estudiante("EST-001", "Ana García");
        Estudiante pedro  = new Estudiante("EST-002", "Pedro Ramírez");
        Estudiante lucia  = new Estudiante("EST-003", "Lucía Mendoza");

        Libro cleanCode   = new Libro("978-0-13-235088-4", "Clean Code");
        Libro designPatt  = new Libro("978-0-20-163361-5", "Design Patterns");
        Libro dddBook     = new Libro("978-0-32-112521-7", "Domain-Driven Design");

        // ── Ejemplo 1: Solo campos obligatorios (todos los opcionales en default) ──
        SolicitudPrestamo solicitud1 = new SolicitudPrestamo.Builder()
                .estudiante(ana)
                .libro(cleanCode)
                .fechaDevolucion(LocalDate.now().plusDays(7))
                .construir();

        System.out.println("Ejemplo 1 (solo obligatorios):");
        System.out.println(solicitud1);

        // ── Ejemplo 2: Con notas especiales y renovación automática ───────────────
        SolicitudPrestamo solicitud2 = new SolicitudPrestamo.Builder()
                .estudiante(pedro)
                .libro(designPatt)
                .fechaDevolucion(LocalDate.now().plusDays(14))
                .notasEspeciales("Para tesis de grado — prioridad")
                .renovacionAutomatica(true)
                .construir();

        System.out.println("\nEjemplo 2 (con notas y renovación automática):");
        System.out.println(solicitud2);

        // ── Ejemplo 3: Todos los campos incluyendo numRenovaciones ────────────────
        SolicitudPrestamo solicitud3 = new SolicitudPrestamo.Builder()
                .estudiante(lucia)
                .libro(dddBook)
                .fechaDevolucion(LocalDate.now().plusDays(21))
                .notasEspeciales("Uso en proyecto integrador grupal")
                .renovacionAutomatica(true)
                .numRenovaciones(3)
                .construir();

        System.out.println("\nEjemplo 3 (todos los campos):");
        System.out.println(solicitud3);

        // ── Validación: campo obligatorio faltante ────────────────────────────────
        System.out.println("\nEjemplo 4 (campo obligatorio faltante — debe lanzar excepción):");
        try {
            SolicitudPrestamo invalida = new SolicitudPrestamo.Builder()
                    .estudiante(ana)
                    // Sin libro ni fechaDevolucion
                    .construir();
        } catch (IllegalStateException e) {
            System.out.println("Error capturado correctamente: " + e.getMessage());
        }
    }
}
