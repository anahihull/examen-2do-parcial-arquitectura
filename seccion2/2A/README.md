# Pregunta 2A — Singleton: AuditoriaLogger · 10 pts

## Archivos
- `AuditoriaLogger.java` — Implementación del Singleton
- `DemoSingleton.java` — Demostración de uso
- `diagrama-clases.puml` — Diagrama de clases UML (PlantUML)

---

## Decisiones de diseño

### ¿Qué se hizo con el constructor y por qué?
El constructor se declaró **`private`**. Esto impide que cualquier clase externa ejecute `new AuditoriaLogger()`. Sin esta restricción, cada componente del sistema podría crear su propia instancia y el log de auditoría quedaría fragmentado en múltiples objetos independientes, rompiendo la restricción crítica del rector.

### Mecanismo de thread-safety: Double-Checked Locking
```java
if (instancia == null) {               // Evita sincronización en el camino caliente
    synchronized (AuditoriaLogger.class) {
        if (instancia == null) {       // Solo un hilo crea la instancia
            instancia = new AuditoriaLogger();
        }
    }
}
```

---

## Reflexión

**¿Qué problema concreto resuelve el Singleton aquí?**

El rector exige un **único registro de auditoría** centralizado. El Singleton garantiza que en toda la JVM exista exactamente una instancia de `AuditoriaLogger`, lo que significa:
- Un único destino de escritura (tabla `auditoria` en PostgreSQL).
- Orden cronológico garantizado de los eventos.
- Trazabilidad completa de las acciones de cada usuario.

**¿Qué pasaría si hubiera dos instancias simultáneas?**

1. Cada instancia podría apuntar a un destino diferente → logs incompletos.
2. Sin sincronización, dos hilos podrían escribir simultáneamente → condición de carrera y entradas corrompidas.
3. Sería imposible reconstruir el historial completo de un estudiante o una operación.
4. Una auditoría o investigación disciplinaria no podría confiar en el log.

---

## Diagrama de clases UML

```plantuml
@startuml AuditoriaLogger_Singleton

skinparam classAttributeIconSize 0
skinparam class {
    BackgroundColor #FAFAFA
    BorderColor #333333
    FontName Segoe UI
}

class AuditoriaLogger {
    - {static} instancia : AuditoriaLogger  <<volatile>>
    - {static} FMT : DateTimeFormatter
    --
    - AuditoriaLogger()
    + {static} getInstance() : AuditoriaLogger
    + registrar(evento: String, usuario: String) : void
    + registrar(evento: String, usuario: String, nivel: NivelAuditoria) : void
}

enum NivelAuditoria {
    INFO
    ADVERTENCIA
    ERROR
    CRITICO
}

AuditoriaLogger +-- NivelAuditoria : contiene >
AuditoriaLogger --> AuditoriaLogger : instancia única\n(self-reference)

note right of AuditoriaLogger
  Constructor **privado** impide
  new AuditoriaLogger() externo.
  Double-Checked Locking garantiza
  thread-safety sin bloquear siempre.
end note

@enduml
```
