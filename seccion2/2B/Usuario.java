package mx.cetys.biblioteca.usuarios;

/**
 * INTERFAZ USUARIO — Contrato común para todos los tipos de usuario del sistema.
 * Principio de diseño: programar hacia interfaces, no hacia implementaciones.
 */
public interface Usuario {
    String getId();
    String getNombre();
    String getTipoUsuario();
    int    getDiasMaximoPrestamo();
    int    getMaximoPrestamosSimultaneos();
    boolean puedeReservarSala();
}
