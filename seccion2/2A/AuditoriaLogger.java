package mx.cetys.biblioteca.auditoria;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * AuditoriaLogger — Patrón Singleton (thread-safe, inicialización diferida).
 *
 * DECISIONES DE DISEÑO:
 * ─────────────────────
 * 1. Constructor PRIVADO: impide que cualquier clase externa llame `new AuditoriaLogger()`.
 *    Sin esto, cada componente podría crear su propia instancia y los logs
 *    quedarían fragmentados en múltiples objetos independientes.
 *
 * 2. Instancia estática VOLATILE: garantiza visibilidad del valor entre hilos
 *    en arquitecturas con caché de CPU multinúcleo.
 *
 * 3. Double-checked locking: el primer `if` evita sincronización costosa en
 *    el camino caliente (instancia ya creada). El segundo `if` dentro del
 *    bloque `synchronized` garantiza que solo un hilo cree la instancia
 *    si dos llegan simultáneamente al primer `if`.
 */
public final class AuditoriaLogger {

    // ── Instancia única (volatile para visibilidad en multi-hilo) ──────────
    private static volatile AuditoriaLogger instancia;

    // ── Simulación del destino de log (en producción: tabla BD / archivo) ──
    private static final DateTimeFormatter FMT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    // ── Constructor PRIVADO ────────────────────────────────────────────────
    private AuditoriaLogger() {
        // Protección extra: evita instanciación por reflexión
        if (instancia != null) {
            throw new IllegalStateException(
                "Instancia de AuditoriaLogger ya existe. Use getInstance().");
        }
    }

    // ── Punto de acceso global (Double-Checked Locking) ───────────────────
    public static AuditoriaLogger getInstance() {
        if (instancia == null) {                       // primer check (sin lock)
            synchronized (AuditoriaLogger.class) {
                if (instancia == null) {               // segundo check (con lock)
                    instancia = new AuditoriaLogger();
                }
            }
        }
        return instancia;
    }

    // ── API pública ───────────────────────────────────────────────────────

    /**
     * Registra un evento de auditoría.
     *
     * @param evento  Descripción de la acción realizada (ej. "PRESTAMO_CREADO").
     * @param usuario Matrícula o identificador del usuario que ejecutó la acción.
     */
    public void registrar(String evento, String usuario) {
        String timestamp = LocalDateTime.now().format(FMT);
        String entrada   = String.format("[%s] USUARIO=%s  EVENTO=%s",
                                         timestamp, usuario, evento);
        // En producción: persistir en tabla `auditoria` de PostgreSQL
        System.out.println("[AUDITORIA] " + entrada);
    }

    /**
     * Sobrecarga con nivel de severidad.
     */
    public void registrar(String evento, String usuario, NivelAuditoria nivel) {
        String timestamp = LocalDateTime.now().format(FMT);
        String entrada   = String.format("[%s] [%s] USUARIO=%s  EVENTO=%s",
                                         timestamp, nivel, usuario, evento);
        System.out.println("[AUDITORIA] " + entrada);
    }

    // ── Enum auxiliar ─────────────────────────────────────────────────────
    public enum NivelAuditoria { INFO, ADVERTENCIA, ERROR, CRITICO }
}
