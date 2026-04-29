workspace "Sistema Biblioteca CETYS" "Examen Parcial - Arquitectura de Software" {

    model {
        # ── Actores humanos ──────────────────────────────────────────
        estudiante   = person "Estudiante"    "Consulta el catálogo, solicita préstamos, reserva salas y paga multas."
        bibliotecario = person "Bibliotecario" "Gestiona préstamos, devoluciones y verifica el inventario físico."
        admin        = person "Administrador" "Configura el sistema, gestiona usuarios y consulta reportes de auditoría."

        # ── Sistema principal ─────────────────────────────────────────
        sistemaBiblioteca = softwareSystem "Sistema de Biblioteca CETYS" "Gestiona préstamos de libros, reservas de salas y cobro de multas a estudiantes de CETYS Universidad." "Target System"

        # ── Sistemas externos ─────────────────────────────────────────
        catalogoCETYS = softwareSystem "Catálogo CETYS" "Repositorio institucional de obras bibliográficas expuesto mediante servicios SOAP." "External System"
        sistemaPagos  = softwareSystem "Sistema de Pagos Bancario" "Plataforma bancaria externa para el cobro de fianzas y multas vía API REST." "External System"
        directorioInstitucional = softwareSystem "Directorio Estudiantil Institucional" "Servicio LDAP que almacena datos de autenticación y perfil de los alumnos de CETYS." "External System"

        # ── Relaciones: actores → sistema ────────────────────────────
        estudiante    -> sistemaBiblioteca "Solicita préstamos, reserva salas y consulta multas" "HTTPS / Web Browser"
        bibliotecario -> sistemaBiblioteca "Registra devoluciones y gestiona el inventario" "HTTPS / Web Browser"
        admin         -> sistemaBiblioteca "Administra usuarios, roles y configuración global" "HTTPS / Web Browser"

        # ── Relaciones: sistema → sistemas externos ──────────────────
        sistemaBiblioteca -> catalogoCETYS          "Consulta disponibilidad y datos bibliográficos" "SOAP / XML"
        sistemaBiblioteca -> sistemaPagos           "Procesa cobro de fianzas y multas" "REST / JSON"
        sistemaBiblioteca -> directorioInstitucional "Autentica usuarios y obtiene datos del alumno" "LDAP"

        # ── Relación: sistema bancario notifica de vuelta (webhook) ──
        sistemaPagos -> sistemaBiblioteca "Notifica confirmación o rechazo de pago" "REST Webhook / JSON"
    }

    views {
        systemContext sistemaBiblioteca "Diagrama-1A-Contexto" {
            include *
            autolayout lr
            title "1A — Diagrama de Contexto · Sistema de Biblioteca CETYS (C4 Nivel 1)"
            description "Vista de contexto para audiencia no técnica. Muestra el sistema, los actores humanos y los sistemas externos con los que se integra."
        }

        styles {
            element "Person" {
                shape Person
                background #1168BD
                color #FFFFFF
                fontSize 14
            }
            element "Target System" {
                background #2E7D32
                color #FFFFFF
                shape RoundedBox
                fontSize 15
            }
            element "External System" {
                background #999999
                color #FFFFFF
                shape RoundedBox
                fontSize 13
            }
            relationship "Relationship" {
                thickness 2
                fontSize 11
                color #333333
            }
        }

        theme default
    }
}
