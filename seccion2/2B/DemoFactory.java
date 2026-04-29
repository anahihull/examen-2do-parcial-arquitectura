package mx.cetys.biblioteca.usuarios;

/**
 * Demostración del patrón Factory Method.
 * El código cliente NUNCA hace `new Estudiante()`, `new Admin()`, etc.
 */
public class DemoFactory {

    public static void main(String[] args) {

        FabricaDeUsuarios fabrica = new FabricaDeUsuarios();

        // El cliente solo conoce la interfaz Usuario
        Usuario estudiante    = fabrica.crear("ESTUDIANTE",    "EST-001", "Ana García");
        Usuario bibliotecario = fabrica.crear("BIBLIOTECARIO", "BIB-001", "Carlos López");
        Usuario admin         = fabrica.crear("ADMIN",         "ADM-001", "Directora Ruiz");
        Usuario posgrado      = fabrica.crear("POSGRADO",      "POS-001", "Dr. Martínez");

        // Todos se usan a través de la interfaz común
        for (Usuario u : new Usuario[]{estudiante, bibliotecario, admin, posgrado}) {
            System.out.printf("Tipo: %-14s | ID: %s | Días max: %d | Préstamos max: %d%n",
                    u.getTipoUsuario(), u.getId(),
                    u.getDiasMaximoPrestamo(), u.getMaximoPrestamosSimultaneos());
        }
    }
}
