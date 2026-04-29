# Pregunta 2D — Builder: SolicitudPrestamo · 10 pts

## Archivos
- `SolicitudPrestamo.java` — Clase inmutable + Builder anidado
- `DemoBuilder.java` — 3 ejemplos de uso + validación
- `diagrama-clases.puml` — Diagrama UML

---

## Atributos

| Atributo | Tipo | ¿Obligatorio? | Default |
|----------|------|---------------|---------|
| `estudiante` | Estudiante | ✓ Sí | — |
| `libro` | Libro | ✓ Sí | — |
| `fechaDevolucion` | LocalDate | ✓ Sí | — |
| `notasEspeciales` | String | No | `null` |
| `renovacionAutomatica` | boolean | No | `false` |
| `numRenovaciones` | int | No | `1` |

---

## Tres ejemplos de uso

```java
// Ejemplo 1: Solo obligatorios
SolicitudPrestamo s1 = new SolicitudPrestamo.Builder()
    .estudiante(ana)
    .libro(cleanCode)
    .fechaDevolucion(LocalDate.now().plusDays(7))
    .construir();

// Ejemplo 2: Con notas y renovación automática
SolicitudPrestamo s2 = new SolicitudPrestamo.Builder()
    .estudiante(pedro)
    .libro(designPatt)
    .fechaDevolucion(LocalDate.now().plusDays(14))
    .notasEspeciales("Para tesis de grado")
    .renovacionAutomatica(true)
    .construir();

// Ejemplo 3: Todos los campos
SolicitudPrestamo s3 = new SolicitudPrestamo.Builder()
    .estudiante(lucia)
    .libro(dddBook)
    .fechaDevolucion(LocalDate.now().plusDays(21))
    .notasEspeciales("Proyecto integrador grupal")
    .renovacionAutomatica(true)
    .numRenovaciones(3)
    .construir();
```

---

## Reflexión: ¿Por qué conviene que SolicitudPrestamo sea inmutable?

Un préstamo registrado es esencialmente un **documento legal**. La inmutabilidad aporta:

1. **Seguridad de datos:** No es posible que un bug cambie `fechaDevolucion` después de registrarse, lo que podría constituir fraude o pérdida de trazabilidad.

2. **Thread-safety gratuita:** Múltiples hilos pueden leer el objeto simultáneamente sin sincronización, ya que ninguno puede modificarlo.

3. **Facilidad de testing:** El estado del objeto es predecible; no hay efectos secundarios que simular.

4. **Refleja la realidad del negocio:** Un préstamo no "cambia" — si hay una renovación, se crea una *nueva* `SolicitudPrestamo`. El registro original permanece intacto para auditoría.

5. **Eliminación del constructor telescópico:** Sin Builder, habría que crear constructores con 2, 3, 4, 5 y 6 parámetros, o usar setters que rompen la inmutabilidad.
