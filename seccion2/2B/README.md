# Pregunta 2B — Factory Method: FabricaDeUsuarios · 10 pts

## Archivos
- `Usuario.java` — Interfaz común
- `UsuariosConcretos.java` — Estudiante, Bibliotecario, Admin, Posgrado
- `FabricaDeUsuarios.java` — Fábrica
- `DemoFactory.java` — Demostración de uso
- `diagrama-clases.puml` — Diagrama UML

---

## ¿Cómo agregar el tipo Posgrado sin modificar código existente?

1. **Crear** la clase `Posgrado implements Usuario` (ya incluida).
2. **Agregar** un `case "POSGRADO"` en `FabricaDeUsuarios.crear()`.
3. **No tocar** ninguna de las clases `Estudiante`, `Bibliotecario`, `Admin`.

```java
// Código cliente — igual que siempre, sin cambios
Usuario posgrado = fabrica.crear("POSGRADO", "POS-001", "Dr. Martínez");
```

---

## Principio SOLID que lo garantiza

**Open/Closed Principle (OCP):** El sistema está *abierto* para extensión (nuevos tipos de usuario) pero *cerrado* para modificación (no se tocan las clases existentes).

La `FabricaDeUsuarios` centraliza la lógica de construcción; el código cliente solo depende de la interfaz `Usuario`, por lo que agregar nuevos tipos nunca requiere modificar a los consumidores.

---

## Tabla de tipos de usuario

| Tipo | Días máx. | Préstamos simultáneos | Reserva sala |
|------|----------|-----------------------|--------------|
| Estudiante | 7 | 3 | ✓ |
| Bibliotecario | 30 | 10 | ✓ |
| Admin | 30 | 20 | ✓ |
| **Posgrado** | **14** | **5** | **✓** |
| *(Profesor — futuro)* | — | — | — |
