package mx.cetys.biblioteca.prestamo;

import java.time.LocalDate;

// ─────────────────────────────────────────────────────────────────────────────
// Modelos auxiliares (simplificados para el ejemplo)
// ─────────────────────────────────────────────────────────────────────────────

class Libro {
    private final String isbn;
    private final String titulo;
    public Libro(String isbn, String titulo) { this.isbn = isbn; this.titulo = titulo; }
    public String getIsbn()   { return isbn; }
    public String getTitulo() { return titulo; }
}

class Estudiante {
    private final String matricula;
    private final String nombre;
    public Estudiante(String matricula, String nombre) { this.matricula = matricula; this.nombre = nombre; }
    public String getMatricula() { return matricula; }
    public String getNombre()    { return nombre; }
}

// ─────────────────────────────────────────────────────────────────────────────
// Clase INMUTABLE que el Builder construye
// ─────────────────────────────────────────────────────────────────────────────

/**
 * SolicitudPrestamo — Clase de dominio INMUTABLE.
 *
 * Una vez construida por el Builder, ningún campo puede cambiar.
 * Todos los atributos son final y no hay setters.
 *
 * REFLEXIÓN sobre inmutabilidad:
 * ──────────────────────────────
 * Un préstamo registrado en el sistema es un documento legal. Si fuera mutable:
 *   - Un bug podría cambiar la fechaDevolucion después de registrarse → fraude.
 *   - Hilos concurrentes podrían leer valores inconsistentes en mitad de una
 *     modificación → race condition.
 *   - Sería imposible cachear instancias de forma segura.
 *
 * Al ser inmutable:
 *   - Es thread-safe por definición (sin sincronización).
 *   - Es fácil de testear (no hay estado cambiante que simular).
 *   - Refleja la realidad del negocio: un préstamo registrado no "cambia",
 *     se cancela o se crea uno nuevo (renovación = nueva solicitud).
 */
public final class SolicitudPrestamo {

    // ── Campos obligatorios ───────────────────────────────────────────────
    private final Estudiante   estudiante;
    private final Libro        libro;
    private final LocalDate    fechaDevolucion;

    // ── Campos opcionales (con defaults) ─────────────────────────────────
    private final String  notasEspeciales;       // default: null
    private final boolean renovacionAutomatica;  // default: false
    private final int     numRenovaciones;        // default: 1

    // ── Constructor PRIVADO: solo el Builder puede instanciar ─────────────
    private SolicitudPrestamo(Builder builder) {
        this.estudiante           = builder.estudiante;
        this.libro                = builder.libro;
        this.fechaDevolucion      = builder.fechaDevolucion;
        this.notasEspeciales      = builder.notasEspeciales;
        this.renovacionAutomatica = builder.renovacionAutomatica;
        this.numRenovaciones      = builder.numRenovaciones;
    }

    // ── Getters (sin setters → inmutabilidad garantizada) ─────────────────
    public Estudiante getEstudiante()           { return estudiante; }
    public Libro      getLibro()                { return libro; }
    public LocalDate  getFechaDevolucion()      { return fechaDevolucion; }
    public String     getNotasEspeciales()      { return notasEspeciales; }
    public boolean    isRenovacionAutomatica()  { return renovacionAutomatica; }
    public int        getNumRenovaciones()      { return numRenovaciones; }

    @Override
    public String toString() {
        return String.format(
            "SolicitudPrestamo{estudiante='%s', libro='%s', fechaDevolucion=%s, " +
            "notas='%s', renovacionAuto=%b, numRenovaciones=%d}",
            estudiante.getNombre(), libro.getTitulo(), fechaDevolucion,
            notasEspeciales, renovacionAutomatica, numRenovaciones
        );
    }

    // ─────────────────────────────────────────────────────────────────────────
    // BUILDER — clase estática anidada
    // ─────────────────────────────────────────────────────────────────────────

    /**
     * SolicitudPrestamoBuilder — Patrón Builder con métodos encadenables.
     *
     * Maneja la complejidad de crear SolicitudPrestamo con campos obligatorios
     * y opcionales, validando antes de construir.
     */
    public static final class Builder {

        // Campos obligatorios (sin default)
        private Estudiante estudiante;
        private Libro      libro;
        private LocalDate  fechaDevolucion;

        // Campos opcionales (con defaults)
        private String  notasEspeciales      = null;
        private boolean renovacionAutomatica = false;
        private int     numRenovaciones      = 1;

        // ── Métodos para campos obligatorios ─────────────────────────────
        public Builder estudiante(Estudiante estudiante) {
            this.estudiante = estudiante;
            return this;   // encadenamiento fluido
        }

        public Builder libro(Libro libro) {
            this.libro = libro;
            return this;
        }

        public Builder fechaDevolucion(LocalDate fechaDevolucion) {
            this.fechaDevolucion = fechaDevolucion;
            return this;
        }

        // ── Métodos para campos opcionales ────────────────────────────────
        public Builder notasEspeciales(String notasEspeciales) {
            this.notasEspeciales = notasEspeciales;
            return this;
        }

        public Builder renovacionAutomatica(boolean renovacionAutomatica) {
            this.renovacionAutomatica = renovacionAutomatica;
            return this;
        }

        public Builder numRenovaciones(int numRenovaciones) {
            if (numRenovaciones < 1) {
                throw new IllegalArgumentException("numRenovaciones debe ser >= 1");
            }
            this.numRenovaciones = numRenovaciones;
            return this;
        }

        /**
         * construir() — Valida campos obligatorios y crea la instancia inmutable.
         *
         * @throws IllegalStateException si falta algún campo obligatorio.
         */
        public SolicitudPrestamo construir() {
            // ── Validación de campos obligatorios ────────────────────────
            if (estudiante == null) {
                throw new IllegalStateException("Campo obligatorio faltante: estudiante");
            }
            if (libro == null) {
                throw new IllegalStateException("Campo obligatorio faltante: libro");
            }
            if (fechaDevolucion == null) {
                throw new IllegalStateException("Campo obligatorio faltante: fechaDevolucion");
            }
            if (fechaDevolucion.isBefore(LocalDate.now())) {
                throw new IllegalStateException("fechaDevolucion no puede ser en el pasado");
            }

            return new SolicitudPrestamo(this);
        }
    }
}
