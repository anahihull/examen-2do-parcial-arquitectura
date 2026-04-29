package mx.cetys.biblioteca.catalogo;

/**
 * Demostración del patrón Adapter.
 * El código cliente solo conoce CatalogoBiblioteca — nunca sabe que hay SOAP debajo.
 */
public class DemoAdapter {

    public static void main(String[] args) {

        // Instancia del servicio SOAP externo (normalmente inyectado por Spring)
        CatalogoCETYSSOAP soapExterno = new CatalogoCETYSSOAP();

        // El adaptador "envuelve" el servicio SOAP haciéndolo compatible
        CatalogoBiblioteca catalogo = new AdaptadorCatalogoSOAP(soapExterno);

        // El código cliente usa la interfaz interna limpia
        Libro libro = catalogo.buscarLibro("978-0-13-235088-4");
        System.out.println("Libro encontrado: " + libro);

        /*
         * REFLEXIÓN — ¿Cuánto código hay que modificar si CETYS cambia de proveedor?
         * ────────────────────────────────────────────────────────────────────────────
         * RESPUESTA: Solo hay que crear un NUEVO adaptador. NINGUNA otra clase cambia.
         *
         * Pasos:
         *   1. Crear `AdaptadorNuevoCatalogo implements CatalogoBiblioteca`
         *      que envuelva la nueva interfaz del proveedor.
         *   2. Cambiar la inyección de dependencia en Spring:
         *      @Bean CatalogoBiblioteca → new AdaptadorNuevoCatalogo(...)
         *
         * Clases que NO cambian:
         *   - CatalogoBiblioteca (interfaz interna) → intacta.
         *   - Toda la lógica de negocio que llama a buscarLibro() → intacta.
         *   - AdaptadorCatalogoSOAP (el viejo) → puede dejarse o eliminarse.
         *
         * Esto es la aplicación directa del principio Open/Closed:
         * el sistema está abierto para nuevos adaptadores pero cerrado
         * para modificación del código existente.
         */
    }
}
