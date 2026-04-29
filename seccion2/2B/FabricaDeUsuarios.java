package mx.cetys.biblioteca.usuarios;

/**
 * FabricaDeUsuarios — Patrón Factory Method.
 *
 * El código cliente solo conoce la interfaz `Usuario` y llama a `crear()`.
 * Las clases concretas (Estudiante, Bibliotecario, Admin, Posgrado)
 * quedan OCULTAS al resto del sistema.
 *
 * PRINCIPIO SOLID garantizado: Open/Closed Principle (OCP)
 * ─────────────────────────────────────────────────────────
 * Para agregar un nuevo tipo de usuario (ej. Profesor, Externo) SOLO hay que:
 *   1. Crear una nueva clase que implemente `Usuario`.
 *   2. Agregar un `case` en el switch de esta fábrica.
 *
 * No se modifica ninguna de las clases concretas existentes.
 */
public class FabricaDeUsuarios {

    /**
     * Crea y retorna la implementación concreta de Usuario según el tipo.
     *
     * @param tipo    Tipo de usuario: "ESTUDIANTE", "BIBLIOTECARIO", "ADMIN", "POSGRADO"
     * @param id      Identificador único del usuario.
     * @param nombre  Nombre completo del usuario.
     * @return        Instancia de Usuario correspondiente al tipo.
     */
    public Usuario crear(String tipo, String id, String nombre) {
        return switch (tipo.toUpperCase()) {
            case "ESTUDIANTE"    -> new Estudiante(id, nombre);
            case "BIBLIOTECARIO" -> new Bibliotecario(id, nombre);
            case "ADMIN"         -> new Admin(id, nombre);
            case "POSGRADO"      -> new Posgrado(id, nombre);
            // Para agregar PROFESOR en el futuro: solo añadir este case
            // case "PROFESOR"   -> new Profesor(id, nombre);
            default -> throw new IllegalArgumentException(
                    "Tipo de usuario desconocido: " + tipo);
        };
    }
}
