package mx.cetys.biblioteca.auditoria;

/**
 * Demostración del patrón Singleton para AuditoriaLogger.
 * Verifica que ambas referencias apunten exactamente a la misma instancia.
 */
public class DemoSingleton {

    public static void main(String[] args) {

        // Intento de obtener la instancia desde dos "componentes" distintos
        AuditoriaLogger loggerDesdePrestamoService  = AuditoriaLogger.getInstance();
        AuditoriaLogger loggerDesdeAutenticacion    = AuditoriaLogger.getInstance();

        // Verificación: deben ser el mismo objeto en memoria
        System.out.println("¿Misma instancia? " +
                (loggerDesdePrestamoService == loggerDesdeAutenticacion)); // true

        // Registrar eventos desde distintos puntos del sistema
        loggerDesdePrestamoService.registrar("PRESTAMO_CREADO",   "EST-2024-001");
        loggerDesdeAutenticacion.registrar("LOGIN_EXITOSO",       "EST-2024-002",
                AuditoriaLogger.NivelAuditoria.INFO);
        loggerDesdePrestamoService.registrar("MULTA_GENERADA",    "EST-2024-001",
                AuditoriaLogger.NivelAuditoria.ADVERTENCIA);

        /*
         * REFLEXIÓN — ¿Qué problema resuelve este Singleton?
         * ────────────────────────────────────────────────────
         * El rector exige UN ÚNICO registro de auditoría en todo el sistema.
         * Si existieran dos instancias de AuditoriaLogger:
         *   - Cada instancia escribiría en destinos distintos (o en el mismo
         *     destino sin sincronización → condiciones de carrera).
         *   - Sería imposible garantizar el orden cronológico de los eventos.
         *   - La trazabilidad de las acciones de un usuario quedaría fragmentada.
         *
         * Con Singleton:
         *   - Hay un solo objeto en memoria → un solo destino de escritura.
         *   - El método registrar() puede sincronizarse internamente si se necesita.
         *   - Cualquier parte del sistema que llame getInstance() obtiene
         *     exactamente el mismo logger → log coherente y completo.
         */
    }
}
