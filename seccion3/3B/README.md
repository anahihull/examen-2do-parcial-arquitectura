# Pregunta 3B — Diseño de la capa de Use Cases (Clean Architecture) · 12 pts

## Archivos
- `RegistrarPrestamoUseCase.java` — Use Case + interfaces del repositorio
- `ImplementacionesInfraestructura.java` — JPA, MongoDB, REST (capa infra)
- `diagrama-clases.puml` — Diagrama de capas y dependencias

---

## 1. ¿Dónde vive la interfaz `RepositorioPrestamos`?

**Capa: Use Cases (dominio)**, junto al Use Case que la usa.

**Justificación (Dependency Rule):**
La Dependency Rule establece que las dependencias del código fuente solo pueden apuntar hacia adentro. Si `RepositorioPrestamos` viviera en la capa de infraestructura, el Use Case dependería de infraestructura, violando la regla.

Al colocar la **interfaz** en el dominio y la **implementación** en infraestructura, el flujo de dependencias queda:

```
Infraestructura (JPA/Mongo)  →  Use Cases (interfaz)  →  Dominio (entidades)
```

La flecha siempre apunta hacia adentro. ✓

---

## 2. Implementación del Use Case

```java
public class RegistrarPrestamoUseCase {

    private final RepositorioPrestamos repositorio; // interfaz, no JPA
    private final ServicioPagos pagos;              // interfaz, no REST

    public SolicitudPrestamo ejecutar(String estudianteId, String isbn, int diasPrestamo) {
        // 1. Validar préstamo activo
        // 2. Construir solicitud (Builder)
        // 3. Cobrar fianza (a través de interfaz ServicioPagos)
        // 4. Persistir (a través de interfaz RepositorioPrestamos)
        // 5. Registrar auditoría (Singleton)
    }
}
```

---

## 3. ¿Cómo la Dependency Rule garantiza independencia del motor de BD?

`RegistrarPrestamoUseCase` solo conoce la interfaz `RepositorioPrestamos`. Cambiar de MySQL a MongoDB implica:

1. Crear `RepositorioPrestamoMongo implements RepositorioPrestamos` (nuevo archivo).
2. Cambiar la inyección en Spring: `@Bean RepositorioPrestamos → new RepositorioPrestamoMongo()`.

**`RegistrarPrestamoUseCase.java` no se toca.**

---

## 4. Patrón implícito: **Repository** (Domain-Driven Design)

El patrón Repository aparece implícitamente en este diseño. Actúa como una **colección en memoria** desde el punto de vista del dominio, ocultando completamente los detalles de la persistencia (SQL, queries, transacciones, mapeo ORM).

Esto complementa la Clean Architecture: el Use Case no sabe si los datos vienen de una tabla relacional, un documento NoSQL o incluso un archivo en disco.
