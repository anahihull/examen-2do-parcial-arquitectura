# Pregunta 4 — Flujo completo: Solicitud de préstamo con cobro de fianza · 10 pts

## Escenario
> "Un estudiante solicita un préstamo y el sistema cobra la fianza al Sistema de Pagos Bancario."

---

## Diagrama de secuencia (PlantUML)

Ver archivo: `diagrama-secuencia.puml`

---

## Participantes en orden cronológico

| # | Clase / Componente | Capa C4 | Patrón activo |
|---|-------------------|---------|---------------|
| 1 | `Estudiante` (actor) | Nivel 1 — Contexto | — |
| 2 | `Web Application` (SPA React) | Nivel 2 — Contenedores | — |
| 3 | `AutenticadorLDAP` | Nivel 3 — Componentes | — |
| 4 | `FabricaDeUsuarios` | Nivel 3 — Componentes | **Factory** |
| 5 | `RegistrarPrestamoUseCase` | Nivel 3 — Componentes | Clean Architecture |
| 6 | `SolicitudPrestamoBuilder` | Nivel 3 — Componentes | **Builder** |
| 7 | `AdaptadorCatalogoSOAP` | Nivel 3 — Componentes | **Adapter** |
| 8 | `Catálogo CETYS SOAP` | Nivel 1 — Contexto | — |
| 9 | `RepositorioPrestamos` (JPA) | Nivel 3 — Componentes | Repository |
| 10 | `AdaptadorPagosREST` | Nivel 3 — Componentes | **Adapter** |
| 11 | `Sistema de Pagos Bancario` | Nivel 1 — Contexto | — |
| 12 | `AuditoriaLogger` | Nivel 3 — Componentes | **Singleton** |
| 13 | `Message Broker (RabbitMQ)` | Nivel 2 — Contenedores | — |
| 14 | `Worker de Notificaciones` | Nivel 2 — Contenedores | — |

---

## Activación de cada patrón en el flujo

### Singleton — AuditoriaLogger
**Momento:** Paso 12 — Después de que el préstamo y el pago se confirman.  
`AuditoriaLogger.getInstance().registrar("PRESTAMO_CREADO", estudianteId)`  
Garantiza que el log sea único en todo el sistema, independientemente de cuántos hilos simultáneos procesen solicitudes.

### Factory Method — FabricaDeUsuarios
**Momento:** Paso 4 — Después de autenticar con LDAP.  
`Usuario usuario = fabrica.crear("ESTUDIANTE", id, nombre)`  
El Use Case recibe un objeto `Usuario` sin conocer si es `Estudiante`, `Posgrado` u otro tipo concreto.

### Adapter — AdaptadorCatalogoSOAP
**Momento:** Paso 7 — Verificación de disponibilidad del libro.  
`catalogo.buscarLibro(isbn)` → internamente llama a `consultarObra(codigoCETYS, "FISICO")` vía SOAP.  
El Use Case nunca sabe que por debajo hay un servicio SOAP.

### Adapter — AdaptadorPagosREST
**Momento:** Paso 10 — Cobro de fianza.  
`pagos.cobrarFianza(estudianteId, monto)` → internamente llama a la API REST bancaria con su firma específica.

### Builder — SolicitudPrestamoBuilder
**Momento:** Paso 6 — Construcción de la solicitud.  
El Use Case construye un objeto `SolicitudPrestamo` inmutable con campos obligatorios validados antes de persistir.

---

## Niveles C4 de cada interacción

| Interacción | Nivel C4 |
|------------|----------|
| Estudiante → Web App | **Nivel 1 (Contexto)** — Relación persona-sistema |
| Web App → API Backend | **Nivel 2 (Contenedores)** — Comunicación entre contenedores |
| API Backend → Catálogo CETYS | **Nivel 1 (Contexto)** — Sistema a sistema externo |
| API Backend → Pagos Bancario | **Nivel 1 (Contexto)** — Sistema a sistema externo |
| UseCase → Repositorio | **Nivel 3 (Componentes)** — Componente a componente |
| UseCase → AuditoriaLogger | **Nivel 3 (Componentes)** — Componente a componente |
| API Backend → Message Broker | **Nivel 2 (Contenedores)** — Contenedor a contenedor |

---

## Decisión arquitectónica tomada y justificación

**Decisión:** Usar el patrón **Adapter** para ambas integraciones externas (SOAP y REST bancario), en lugar de llamar directamente a los servicios desde el Use Case.

**Justificación:**
1. **Aislamiento del cambio:** Si CETYS cambia de proveedor de catálogo, solo cambia el adaptador — el Use Case y toda la lógica de negocio permanecen intactos.
2. **Testabilidad:** En pruebas unitarias, se puede sustituir el adaptador por un mock que implemente `CatalogoBiblioteca` o `ServicioPagos` sin necesidad de conectarse a servicios reales.
3. **Cumplimiento de la Dependency Rule:** Los Use Cases dependen de interfaces (definidas en el dominio); los adaptadores son detalles de infraestructura que apuntan hacia el dominio, nunca al revés.
4. **Separación de preocupaciones (SRP):** La lógica de traducción de protocolos (SOAP→dominio, REST→dominio) está encapsulada en clases dedicadas, no mezclada con la lógica de negocio.

Esta decisión es correcta porque hace que el sistema sea **extensible sin ser frágil**: agregar un nuevo sistema de pagos o cambiar el catálogo es una operación quirúrgica de 1 archivo, no una cirugía mayor en el corazón del sistema.
