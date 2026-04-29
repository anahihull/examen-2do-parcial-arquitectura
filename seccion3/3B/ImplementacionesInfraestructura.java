package mx.cetys.biblioteca.infraestructura;

import mx.cetys.biblioteca.usecase.RepositorioPrestamos;
import mx.cetys.biblioteca.usecase.SolicitudPrestamo;
import mx.cetys.biblioteca.usecase.ServicioPagos;

// ─────────────────────────────────────────────────────────────────────────────
// CAPA: INFRAESTRUCTURA
// Estas clases apuntan HACIA ADENTRO (dependen de las interfaces del dominio).
// El dominio NUNCA depende de estas clases → Dependency Rule cumplida.
// ─────────────────────────────────────────────────────────────────────────────

/**
 * RepositorioPrestamoJPA — Implementación con JPA/PostgreSQL.
 * Si se quiere cambiar a MongoDB, se crea RepositorioPrestamoMongo
 * y se cambia la inyección en Spring. El Use Case no cambia.
 */
class RepositorioPrestamoJPA implements RepositorioPrestamos {

    @Override
    public void guardar(SolicitudPrestamo solicitud) {
        // En producción: entityManager.persist(solicitud)
        System.out.println("[JPA] Guardando préstamo: " + solicitud);
    }

    @Override
    public SolicitudPrestamo buscarPorId(String id) {
        // En producción: entityManager.find(...)
        System.out.println("[JPA] Buscando préstamo id=" + id);
        return null;
    }

    @Override
    public boolean existePrestamoActivo(String estudianteId, String isbn) {
        // En producción: SELECT COUNT(*) FROM prestamos WHERE ...
        System.out.println("[JPA] Verificando préstamo activo...");
        return false; // Simulación
    }
}

/**
 * RepositorioPrestamoMongo — Implementación alternativa con MongoDB.
 * Demuestra que cambiar de motor de BD no toca el Use Case.
 */
class RepositorioPrestamoMongo implements RepositorioPrestamos {

    @Override
    public void guardar(SolicitudPrestamo solicitud) {
        System.out.println("[MongoDB] Insertando préstamo: " + solicitud);
    }

    @Override
    public SolicitudPrestamo buscarPorId(String id) {
        System.out.println("[MongoDB] find({_id: '" + id + "'})");
        return null;
    }

    @Override
    public boolean existePrestamoActivo(String estudianteId, String isbn) {
        System.out.println("[MongoDB] Buscando préstamo activo...");
        return false;
    }
}

/**
 * AdaptadorPagosREST — Implementación del ServicioPagos que llama a la API bancaria.
 */
class AdaptadorPagosREST implements ServicioPagos {

    @Override
    public boolean cobrarFianza(String estudianteId, double monto) {
        // En producción: llamada HTTP a la API REST del banco
        System.out.printf("[REST] Cobrando fianza $%.2f al estudiante %s%n", monto, estudianteId);
        return true; // Simulación de cobro exitoso
    }
}
