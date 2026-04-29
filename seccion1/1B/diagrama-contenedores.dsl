workspace "Sistema Biblioteca CETYS — Contenedores" "C4 Nivel 2" {

    model {
        # ── Actores humanos ──────────────────────────────────────────
        estudiante    = person "Estudiante"    "Consulta catálogo, solicita préstamos y paga multas."
        bibliotecario = person "Bibliotecario" "Gestiona préstamos y devoluciones."
        admin         = person "Administrador" "Configura el sistema y revisa auditoría."

        # ── Sistemas externos ─────────────────────────────────────────
        catalogoCETYS          = softwareSystem "Catálogo CETYS"                  "Obras bibliográficas vía SOAP."          "External System"
        sistemaPagos           = softwareSystem "Sistema de Pagos Bancario"        "Cobros y confirmaciones vía REST."       "External System"
        directorioInstitucional = softwareSystem "Directorio Estudiantil (LDAP)"   "Autenticación y perfil de alumnos."     "External System"

        # ── Sistema principal con sus contenedores ───────────────────
        sistemaBiblioteca = softwareSystem "Sistema de Biblioteca CETYS" "Gestiona préstamos, reservas y multas." {

            # 1 — Aplicación Web (Frontend SPA)
            webApp = container "Web Application" {
                description "Interfaz de usuario SPA consumida por Estudiantes, Bibliotecarios y Admins."
                technology  "React 18 + TypeScript · Vite"
                tags "Frontend"
            }

            # 2 — API Backend (núcleo del sistema)
            apiBackend = container "API Backend" {
                description "Orquesta toda la lógica de negocio: préstamos, reservas, multas, auditoría y adaptadores externos."
                technology  "Java 21 · Spring Boot 3 · REST/JSON"
                tags "Backend"
            }

            # 3 — Base de datos principal
            baseDatos = container "Base de Datos" {
                description "Almacena préstamos, reservas, multas, usuarios y el log de auditoría centralizado."
                technology  "PostgreSQL 16"
                tags "Database"
                shape Cylinder
            }

            # 4 — Worker de Notificaciones
            workerNotificaciones = container "Worker de Notificaciones" {
                description "Procesa de forma asíncrona el envío de correos de vencimiento, recordatorios y confirmaciones de pago."
                technology  "Java 21 · Spring Batch · RabbitMQ Consumer"
                tags "Worker"
            }

            # 5 — Message Broker
            messageBroker = container "Message Broker" {
                description "Cola de mensajes asíncrona para desacoplar el API Backend del Worker de Notificaciones."
                technology  "RabbitMQ 3.13"
                tags "Broker"
                shape Pipe
            }

            # ── Relaciones internas ──────────────────────────────────
            webApp               -> apiBackend          "Realiza peticiones de negocio"          "HTTPS / REST JSON"
            apiBackend           -> baseDatos           "Lee y escribe préstamos, multas, auditoría" "JDBC / SQL"
            apiBackend           -> messageBroker       "Publica eventos de notificación"        "AMQP"
            workerNotificaciones -> messageBroker       "Consume eventos de notificación"        "AMQP"
            workerNotificaciones -> baseDatos           "Actualiza estado de notificaciones"     "JDBC / SQL"

            # ── Relaciones con sistemas externos ────────────────────
            apiBackend -> catalogoCETYS           "Consulta obras bibliográficas"          "SOAP / XML"
            apiBackend -> sistemaPagos            "Procesa cobros de fianzas/multas"       "HTTPS / REST JSON"
            apiBackend -> directorioInstitucional "Autentica usuarios y obtiene perfil"    "LDAP / TLS"
            sistemaPagos -> apiBackend            "Notifica confirmación de pago"          "HTTPS Webhook / JSON"
        }

        # ── Relaciones externas (actor → contenedor) ────────────────
        estudiante    -> webApp    "Usa el sistema desde navegador"   "HTTPS"
        bibliotecario -> webApp    "Gestiona operaciones de biblioteca" "HTTPS"
        admin         -> webApp    "Administra configuración y reportes" "HTTPS"
    }

    views {
        container sistemaBiblioteca "Diagrama-1B-Contenedores" {
            include *
            autolayout lr
            title "1B — Diagrama de Contenedores · Sistema de Biblioteca CETYS (C4 Nivel 2)"
        }

        styles {
            element "Person" {
                shape Person
                background #1168BD
                color #FFFFFF
                fontSize 13
            }
            element "Frontend" {
                background #438DD5
                color #FFFFFF
            }
            element "Backend" {
                background #2E7D32
                color #FFFFFF
            }
            element "Database" {
                background #B45309
                color #FFFFFF
                shape Cylinder
            }
            element "Worker" {
                background #6A1B9A
                color #FFFFFF
            }
            element "Broker" {
                background #AD1457
                color #FFFFFF
            }
            element "External System" {
                background #999999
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
