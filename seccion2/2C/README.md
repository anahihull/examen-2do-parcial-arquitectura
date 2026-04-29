# Pregunta 2C — Adapter: Catálogo CETYS · 10 pts

## Archivos
- `AdaptadorCatalogoSOAP.java` — Contiene: `Libro`, `CatalogoBiblioteca`, `ResultadoSOAP`, `CatalogoCETYSSOAP`, `AdaptadorCatalogoSOAP`
- `DemoAdapter.java` — Demostración
- `diagrama-clases.puml` — Diagrama UML

---

## Tres clases involucradas

| Clase | Rol | ¿Se puede modificar? |
|-------|-----|----------------------|
| `CatalogoBiblioteca` | Interfaz interna esperada | ✓ (nuestra) |
| `AdaptadorCatalogoSOAP` | **Adaptador** — traduce las dos interfaces | ✓ (nueva) |
| `CatalogoCETYSSOAP` | Servicio SOAP externo | ✗ (externa) |

---

## Traducción realizada por el adaptador

```
buscarLibro(isbn)
    → isbn a codigoCETYS (prefijo "CETYS-")
    → consultarObra(codigoCETYS, "FISICO")
    → ResultadoSOAP.nombreObra   → Libro.titulo
    → ResultadoSOAP.responsable  → Libro.autor
    → ResultadoSOAP.estado       → Libro.disponible (boolean)
```

---

## Reflexión: ¿Cuánto código cambiaría si CETYS cambia de proveedor?

**Solo 1 clase nueva.** El proceso sería:

1. Crear `AdaptadorNuevoCatalogo implements CatalogoBiblioteca` que envuelva la nueva interfaz del proveedor.
2. Cambiar la inyección de dependencia en Spring (1 línea de configuración).

**Lo que NO cambia:**
- `CatalogoBiblioteca` (interfaz interna) — intacta.
- Toda la lógica de negocio que llama a `buscarLibro()` — intacta.
- Los casos de uso, controladores, repositorios — intactos.

Esto es exactamente el **Open/Closed Principle** aplicado: el sistema está abierto para nuevos adaptadores pero cerrado para modificación del código existente.
