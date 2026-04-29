package mx.cetys.biblioteca.catalogo;

// ─────────────────────────────────────────────────────────────────────────────
// Modelo de dominio interno
// ─────────────────────────────────────────────────────────────────────────────

/**
 * Libro — Modelo de dominio interno de la biblioteca.
 */
class Libro {
    private final String isbn;
    private final String titulo;
    private final String autor;
    private final boolean disponible;

    public Libro(String isbn, String titulo, String autor, boolean disponible) {
        this.isbn       = isbn;
        this.titulo     = titulo;
        this.autor      = autor;
        this.disponible = disponible;
    }

    public String  getIsbn()       { return isbn; }
    public String  getTitulo()     { return titulo; }
    public String  getAutor()      { return autor; }
    public boolean isDisponible()  { return disponible; }

    @Override
    public String toString() {
        return String.format("Libro{isbn='%s', titulo='%s', autor='%s', disponible=%b}",
                isbn, titulo, autor, disponible);
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// INTERFAZ INTERNA — lo que el sistema espera
// ─────────────────────────────────────────────────────────────────────────────

/**
 * CatalogoBiblioteca — Interfaz interna del sistema.
 * El resto del sistema usa esta interfaz; NUNCA sabe que por debajo hay SOAP.
 */
interface CatalogoBiblioteca {
    Libro buscarLibro(String isbn);
}

// ─────────────────────────────────────────────────────────────────────────────
// CLASE ADAPTADA — el servicio externo SOAP de CETYS (no la podemos modificar)
// ─────────────────────────────────────────────────────────────────────────────

/**
 * ResultadoSOAP — Respuesta con el esquema propio del Catálogo CETYS.
 */
class ResultadoSOAP {
    public String codigoCETYS;
    public String nombreObra;
    public String responsable;     // campo con nombre diferente a "autor"
    public String estado;          // "DISPONIBLE" | "PRESTADO" | "REFERENCIA"
    public String formato;

    public ResultadoSOAP(String codigoCETYS, String nombreObra,
                         String responsable, String estado, String formato) {
        this.codigoCETYS = codigoCETYS;
        this.nombreObra  = nombreObra;
        this.responsable = responsable;
        this.estado      = estado;
        this.formato     = formato;
    }
}

/**
 * CatalogoCETYSSOAP — Sistema externo de CETYS expuesto vía SOAP.
 * CLASE EXISTENTE: NO se puede modificar.
 * Tiene su propio esquema de datos y firma de método diferente.
 */
class CatalogoCETYSSOAP {

    /**
     * Método SOAP del catálogo institucional.
     * Firma incompatible con la interfaz interna (distinto nombre y parámetros).
     */
    public ResultadoSOAP consultarObra(String codigoCETYS, String formato) {
        // Simulación de llamada SOAP real
        System.out.println("[SOAP] consultarObra(" + codigoCETYS + ", " + formato + ")");
        // Datos de ejemplo
        return new ResultadoSOAP(
                codigoCETYS,
                "Clean Code: A Handbook of Agile Software Craftsmanship",
                "Robert C. Martin",
                "DISPONIBLE",
                formato
        );
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// ADAPTADOR — traduce CatalogoBiblioteca ↔ CatalogoCETYSSOAP
// ─────────────────────────────────────────────────────────────────────────────

/**
 * AdaptadorCatalogoSOAP — Patrón Adapter (Object Adapter).
 *
 * Implementa la interfaz interna {@code CatalogoBiblioteca} y traduce
 * las llamadas al método SOAP incompatible {@code consultarObra()}.
 *
 * El sistema interno NUNCA toca {@code CatalogoCETYSSOAP} directamente.
 */
class AdaptadorCatalogoSOAP implements CatalogoBiblioteca {

    // Referencia al servicio externo (composición, no herencia → Object Adapter)
    private final CatalogoCETYSSOAP catalogoSOAP;

    public AdaptadorCatalogoSOAP(CatalogoCETYSSOAP catalogoSOAP) {
        this.catalogoSOAP = catalogoSOAP;
    }

    /**
     * Implementa la interfaz interna convirtiendo ISBN → código CETYS
     * y mapeando ResultadoSOAP → Libro del dominio interno.
     */
    @Override
    public Libro buscarLibro(String isbn) {
        // 1. Traducir ISBN interno a código CETYS (en producción: consultar mapeo en BD)
        String codigoCETYS = "CETYS-" + isbn;

        // 2. Llamar al servicio SOAP con su firma incompatible
        ResultadoSOAP resultado = catalogoSOAP.consultarObra(codigoCETYS, "FISICO");

        // 3. Traducir la respuesta SOAP al modelo de dominio interno
        boolean disponible = "DISPONIBLE".equalsIgnoreCase(resultado.estado);

        return new Libro(
                isbn,                    // isbn interno (no el código CETYS)
                resultado.nombreObra,
                resultado.responsable,   // "responsable" → "autor" en dominio interno
                disponible
        );
    }
}
