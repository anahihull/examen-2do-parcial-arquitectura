# Pregunta 3A — Análisis de violaciones SOLID · 8 pts

## Diseño problemático: `GestorBiblioteca`

```java
class GestorBiblioteca {
    void prestarLibro()             { ... }
    void devolverLibro()            { ... }
    void registrarMulta()           { ... }
    void enviarEmailNotificacion()  { ... }
    void generarReportePDF()        { ... }
    void autenticarUsuario()        { ... }
    void consultarCatalogoCETYS()   { ... }
}
```

---

## Principios SOLID violados

### S — Single Responsibility Principle (SRP)
**Violación:** `GestorBiblioteca` tiene **7 responsabilidades distintas**. Una clase debería tener una sola razón para cambiar. Esta clase cambia si:
- Cambia la lógica de préstamos (negocio)
- Cambia el servidor de correo (infraestructura)
- Cambia el generador de PDF (infraestructura)
- Cambia el mecanismo de autenticación (seguridad)
- Cambia el proveedor del catálogo (integración externa)

Eso son al menos **5 razones independientes para cambiar** → violación directa del SRP.

---

### O — Open/Closed Principle (OCP)
**Violación:** Para agregar un nuevo tipo de notificación (ej. SMS, WhatsApp), hay que **modificar** `GestorBiblioteca`. La clase no está cerrada para modificación ni abierta para extensión.

---

### I — Interface Segregation Principle (ISP)
**Violación:** Si otro módulo solo necesita autenticar usuarios, aun así debe depender de toda la clase `GestorBiblioteca`, arrastrando las dependencias de PDF, correo y catálogo. Los clientes están forzados a depender de métodos que no necesitan.

---

### D — Dependency Inversion Principle (DIP)
**Violación:** `consultarCatalogoCETYS()` y `autenticarUsuario()` hacen llamadas directas a sistemas externos concretos, sin pasar por abstracciones (interfaces). El módulo de alto nivel (lógica de negocio) depende de módulos de bajo nivel (infraestructura).

> **Nota:** El Liskov Substitution Principle (LSP) no se viola directamente aquí porque no hay herencia.

---

## Refactorización propuesta

### Clases resultantes

| Clase / Interfaz | Responsabilidad única |
|-----------------|----------------------|
| `ServicioPrestamos` | Lógica de préstamos y devoluciones |
| `ServicioMultas` | Cálculo y registro de multas |
| `ServicioNotificaciones` / `NotificadorEmail` | Envío de notificaciones |
| `ServicioReportes` / `GeneradorPDF` | Generación de reportes |
| `ServicioAutenticacion` | Autenticación de usuarios |
| `CatalogoBiblioteca` + `AdaptadorCatalogoSOAP` | Consulta del catálogo (Adapter) |

---

## Relación con la Dependency Rule de Clean Architecture

La Dependency Rule establece que las dependencias del código fuente solo pueden apuntar **hacia adentro** (hacia las políticas de alto nivel), nunca hacia afuera (hacia detalles de infraestructura).

La refactorización alinea el diseño con esta regla:
- `ServicioPrestamos` y `ServicioMultas` pertenecen a la capa de **Use Cases** (dominio puro).
- `NotificadorEmail` y `GeneradorPDF` son detalles de **infraestructura** que implementan interfaces definidas en el dominio.
- `CatalogoBiblioteca` es una **interface** en el dominio; `AdaptadorCatalogoSOAP` es su implementación en infraestructura.

Esto hace que el dominio no dependa de Spring, SOAP, ni ninguna tecnología concreta.

---

## Diagrama de clases UML (archivo: `diagrama-clases.puml`)

```plantuml
@startuml Refactorizacion_SOLID

interface INotificador {
    + enviar(destinatario: String, mensaje: String)
}

interface IGeneradorReporte {
    + generar(datos: Object) : byte[]
}

interface CatalogoBiblioteca {
    + buscarLibro(isbn: String) : Libro
}

interface IAutenticador {
    + autenticar(id: String, password: String) : Usuario
}

class ServicioPrestamos {
    - repo : RepositorioPrestamos
    - notificador : INotificador
    - auditoria : AuditoriaLogger
    ==
    + prestarLibro(solicitud: SolicitudPrestamo) : void
    + devolverLibro(prestamoId: String) : void
}

class ServicioMultas {
    - repo : RepositorioPrestamos
    - notificador : INotificador
    ==
    + registrarMulta(prestamoId: String) : Multa
    + calcularMonto(diasRetraso: int) : BigDecimal
}

class NotificadorEmail implements INotificador {
    + enviar(destinatario: String, mensaje: String)
}

class GeneradorPDF implements IGeneradorReporte {
    + generar(datos: Object) : byte[]
}

class AdaptadorCatalogoSOAP implements CatalogoBiblioteca {
    + buscarLibro(isbn: String) : Libro
}

class AutenticadorLDAP implements IAutenticador {
    + autenticar(id: String, password: String) : Usuario
}

ServicioPrestamos --> INotificador
ServicioPrestamos --> RepositorioPrestamos
ServicioMultas --> INotificador
@enduml
```
