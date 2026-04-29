package mx.cetys.biblioteca.usecase;

import java.time.LocalDate;

// ─────────────────────────────────────────────────────────────────────────────
// CAPA: DOMINIO / ENTIDADES
// ─────────────────────────────────────────────────────────────────────────────

/** Entidad de dominio: representa un préstamo de libro. */
class SolicitudPrestamo {
    private final String   estudianteId;
    private final String   libroIsbn;
    private final LocalDate fechaDevolucion;

    public SolicitudPrestamo(String estudianteId, String libroIsbn, LocalDate fechaDevolucion) {
        this.estudianteId   = estudianteId;
        this.libroIsbn      = libroIsbn;
        this.fechaDevolucion = fechaDevolucion;
    }

    public String    getEstudianteId()   { return estudianteId; }
    public String    getLibroIsbn()      { return libroIsbn; }
    public LocalDate getFechaDevolucion() { return fechaDevolucion; }

    @Override
    public String toString() {
        return String.format("SolicitudPrestamo{estudiante='%s', isbn='%s', devolucion=%s}",
                estudianteId, libroIsbn, fechaDevolucion);
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// CAPA: USE CASES — INTERFAZ DEL REPOSITORIO
//
// UBICACIÓN CORRECTA: La interfaz vive en la capa de Use Cases / Dominio,
// NO en la capa de infraestructura.
//
// JUSTIFICACIÓN (Dependency Rule de Clean Architecture):
// ───────────────────────────────────────────────────────
// Las dependencias del código fuente deben apuntar hacia adentro (dominio).
// El Use Case define QUÉ necesita (interfaz), pero no CÓMO se implementa.
// La implementación concreta (JPA, MongoDB, etc.) vive en infraestructura
// y apunta hacia adentro implementando esta interfaz.
//
// Esto garantiza que el Use Case sea independiente del motor de base de datos.
// ─────────────────────────────────────────────────────────────────────────────

/**
 * RepositorioPrestamos — Interfaz de acceso a datos.
 *
 * CAPA: Use Cases (dominio).
 * La implementación concreta (JPA/Mongo) vive en la capa de infraestructura.
 *
 * Patrón implícito: REPOSITORY (de Domain-Driven Design).
 * Este patrón abstrae la persistencia permitiendo cambiar el motor de BD
 * sin tocar ninguna clase de la capa de negocio.
 */
interface RepositorioPrestamos {
    void guardar(SolicitudPrestamo solicitud);
    SolicitudPrestamo buscarPorId(String id);
    boolean existePrestamoActivo(String estudianteId, String isbn);
}

// ─────────────────────────────────────────────────────────────────────────────
// CAPA: USE CASES — INTERFAZ DE PAGOS (abstracción interna)
// ─────────────────────────────────────────────────────────────────────────────

interface ServicioPagos {
    boolean cobrarFianza(String estudianteId, double monto);
}

// ─────────────────────────────────────────────────────────────────────────────
// CAPA: USE CASES — CASO DE USO PRINCIPAL
// ─────────────────────────────────────────────────────────────────────────────

/**
 * RegistrarPrestamoUseCase — Caso de uso: registrar un préstamo y cobrar fianza.
 *
 * INDEPENDENCIA GARANTIZADA:
 * ─────────────────────────
 * Esta clase no importa:
 *   - Spring, Hibernate, JPA, JDBC → sin acoplamiento a frameworks.
 *   - PostgreSQL, MongoDB → sin acoplamiento a motor de BD.
 *   - HTTP, REST, SOAP → sin acoplamiento a protocolos de transporte.
 *
 * Solo conoce:
 *   - Entidades de dominio (SolicitudPrestamo).
 *   - Interfaces del repositorio y servicios externos definidas en este mismo paquete.
 *   - AuditoriaLogger (Singleton de dominio).
 *
 * PATRÓN IMPLÍCITO: Repository (DDD)
 * Permite que cambiar de MySQL a MongoDB sea únicamente una cuestión de
 * proporcionar una nueva implementación de RepositorioPrestamos.
 * El Use Case no necesita saber nada al respecto.
 */
public class RegistrarPrestamoUseCase {

    // Dependencias inyectadas (interfaces, no implementaciones concretas)
    private final RepositorioPrestamos repositorio;
    private final ServicioPagos        pagos;

    /**
     * Constructor con inyección de dependencias.
     * En producción Spring Boot inyecta las implementaciones concretas.
     */
    public RegistrarPrestamoUseCase(RepositorioPrestamos repositorio,
                                    ServicioPagos pagos) {
        this.repositorio = repositorio;
        this.pagos       = pagos;
    }

    /**
     * Ejecuta el caso de uso: valida, crea la solicitud, cobra la fianza,
     * persiste y registra en auditoría.
     *
     * @param estudianteId  Matrícula del estudiante.
     * @param isbn          ISBN del libro solicitado.
     * @param diasPrestamo  Duración del préstamo en días.
     * @throws IllegalStateException si el estudiante ya tiene ese libro prestado.
     * @throws RuntimeException      si el cobro de la fianza falla.
     */
    public SolicitudPrestamo ejecutar(String estudianteId, String isbn, int diasPrestamo) {

        // 1. Validar que no exista un préstamo activo del mismo libro
        if (repositorio.existePrestamoActivo(estudianteId, isbn)) {
            throw new IllegalStateException(
                "El estudiante " + estudianteId + " ya tiene prestado el libro " + isbn);
        }

        // 2. Construir la solicitud de préstamo (Builder)
        SolicitudPrestamo solicitud = new SolicitudPrestamo(
                estudianteId,
                isbn,
                LocalDate.now().plusDays(diasPrestamo)
        );

        // 3. Cobrar fianza al sistema de pagos
        double montoFianza = calcularFianza(diasPrestamo);
        boolean pagoExitoso = pagos.cobrarFianza(estudianteId, montoFianza);
        if (!pagoExitoso) {
            throw new RuntimeException("El cobro de fianza falló para el estudiante: " + estudianteId);
        }

        // 4. Persistir la solicitud (el repositorio oculta el motor de BD)
        repositorio.guardar(solicitud);

        // 5. Registrar en auditoría (Singleton)
        mx.cetys.biblioteca.auditoria.AuditoriaLogger.getInstance()
                .registrar("PRESTAMO_REGISTRADO isbn=" + isbn, estudianteId);

        return solicitud;
    }

    private double calcularFianza(int diasPrestamo) {
        return diasPrestamo * 5.0; // $5 MXN por día de préstamo
    }
}
