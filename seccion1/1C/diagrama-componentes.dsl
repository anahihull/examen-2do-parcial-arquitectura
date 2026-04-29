workspace "Sistema Biblioteca CETYS — Componentes API Backend" "C4 Nivel 3" {

    model {
        # ── Sistemas / contenedores externos al API Backend ──────────
        webApp                  = softwareSystem "Web Application"                 "SPA React — consume el API Backend."           "External"
        baseDatos               = softwareSystem "Base de Datos PostgreSQL"         "Almacena toda la información del sistema."     "Database"
        messageBroker           = softwareSystem "Message Broker (RabbitMQ)"        "Cola de mensajes asíncrona."                  "External"
        catalogoCETYS           = softwareSystem "Catálogo CETYS"                   "Servicio SOAP externo de obras."              "External System"
        sistemaPagos            = softwareSystem "Sistema de Pagos Bancario"         "API REST externa para cobros."               "External System"
        directorioInstitucional = softwareSystem "Directorio Estudiantil (LDAP)"    "Autenticación y perfil de alumnos."           "External System"

        # ── Contenedor bajo análisis ─────────────────────────────────
        apiBackend = softwareSystem "API Backend — Spring Boot 3" "Orquesta toda la lógica de negocio." {

            # ── Componente 1 · Singleton ─────────────────────────────
            auditoriaLogger = container "AuditoriaLogger (Singleton)" {
                description "Instancia única que registra TODAS las acciones del sistema en el log centralizado. Patrón: Singleton."
                technology  "Java · Singleton pattern"
                tags "Singleton"
            }

            # ── Componente 2 · Factory ───────────────────────────────
            fabricaUsuarios = container "FabricaDeUsuarios (Factory)" {
                description "Crea instancias de Usuario (Estudiante, Bibliotecario, Admin) sin exponer las clases concretas al cliente. Patrón: Factory Method."
                technology  "Java · Factory Method pattern"
                tags "Factory"
            }

            # ── Componente 3 · Adapter ───────────────────────────────
            adaptadorCatalogo = container "AdaptadorCatalogoSOAP (Adapter)" {
                description "Traduce la interfaz interna CatalogoBiblioteca a las llamadas SOAP del Catálogo CETYS. Patrón: Adapter."
                technology  "Java · Spring-WS · Adapter pattern"
                tags "Adapter"
            }

            # ── Componente 4 · Builder ───────────────────────────────
            prestamoBuilder = container "SolicitudPrestamoBuilder (Builder)" {
                description "Construye objetos SolicitudPrestamo complejos con campos obligatorios validados y opcionales por defecto. Patrón: Builder."
                technology  "Java · Builder pattern"
                tags "Builder"
            }

            # ── Componente 5 · Use Case / Clean Architecture ─────────
            registrarPrestamoUC = container "RegistrarPrestamoUseCase" {
                description "Caso de uso principal: orquesta la validación del alumno, la disponibilidad del libro, la creación de la solicitud y el cobro de la fianza."
                technology  "Java · Clean Architecture Use Case"
                tags "UseCase"
            }

            # ── Componente 6 · Adapter Pagos ─────────────────────────
            adaptadorPagos = container "AdaptadorPagosREST (Adapter)" {
                description "Traduce las llamadas internas de cobro a la firma de la API REST del Sistema de Pagos Bancario. Patrón: Adapter."
                technology  "Java · Spring WebClient · Adapter pattern"
                tags "Adapter"
            }

            # ── Componente 7 · Repositorio ───────────────────────────
            repositorioPrestamos = container "RepositorioPrestamos (Repository)" {
                description "Interfaz de acceso a datos para SolicitudPrestamo. La implementación concreta usa JPA/PostgreSQL."
                technology  "Java · Spring Data JPA · Repository pattern"
                tags "Repository"
            }

            # ── Componente 8 · Auth / LDAP ───────────────────────────
            autenticadorLDAP = container "AutenticadorLDAP" {
                description "Conecta con el Directorio Estudiantil para autenticar usuarios y recuperar su perfil."
                technology  "Java · Spring Security LDAP"
                tags "Auth"
            }

            # ── Relaciones internas ──────────────────────────────────
            registrarPrestamoUC -> fabricaUsuarios      "Solicita creación de objeto Usuario"
            registrarPrestamoUC -> prestamoBuilder      "Construye SolicitudPrestamo"
            registrarPrestamoUC -> repositorioPrestamos "Persiste la solicitud"
            registrarPrestamoUC -> adaptadorPagos       "Solicita cobro de fianza"
            registrarPrestamoUC -> auditoriaLogger      "Registra la operación"
            adaptadorCatalogo   -> auditoriaLogger      "Registra consultas al catálogo"
            fabricaUsuarios     -> auditoriaLogger      "Registra creación de usuarios"
            autenticadorLDAP    -> fabricaUsuarios      "Tras autenticar, crea objeto Usuario vía fábrica"
            autenticadorLDAP    -> auditoriaLogger      "Registra intentos de autenticación"

            # ── Relaciones con sistemas externos ────────────────────
            adaptadorCatalogo   -> catalogoCETYS           "Consulta obras"           "SOAP / XML"
            adaptadorPagos      -> sistemaPagos            "Procesa cobros"           "HTTPS / REST JSON"
            autenticadorLDAP    -> directorioInstitucional "Autentica y consulta datos" "LDAP / TLS"
            repositorioPrestamos -> baseDatos              "Lee/escribe solicitudes"   "JDBC / SQL"
            auditoriaLogger     -> baseDatos              "Persiste log de auditoría" "JDBC / SQL"
            registrarPrestamoUC -> messageBroker           "Publica evento de notificación" "AMQP"
        }

        webApp -> apiBackend "HTTP Request" "HTTPS / REST JSON"
    }

    views {
        container apiBackend "Diagrama-1C-Componentes" {
            include *
            autolayout lr
            title "1C — Diagrama de Componentes · API Backend (C4 Nivel 3)"
        }

        styles {
            element "Singleton" {
                background #B71C1C
                color #FFFFFF
            }
            element "Factory" {
                background #1565C0
                color #FFFFFF
            }
            element "Adapter" {
                background #E65100
                color #FFFFFF
            }
            element "Builder" {
                background #4A148C
                color #FFFFFF
            }
            element "UseCase" {
                background #1B5E20
                color #FFFFFF
            }
            element "Repository" {
                background #4E342E
                color #FFFFFF
            }
            element "Auth" {
                background #006064
                color #FFFFFF
            }
            element "Database" {
                background #F57F17
                color #FFFFFF
                shape Cylinder
            }
            element "External System" {
                background #757575
                color #FFFFFF
            }
            element "External" {
                background #546E7A
                color #FFFFFF
            }
            relationship "Relationship" {
                thickness 2
                fontSize 10
            }
        }

        theme default
    }
}
