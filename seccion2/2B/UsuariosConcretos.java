package mx.cetys.biblioteca.usuarios;

// ─────────────────────────────────────────────────────────────────────────────
// Clase concreta: Estudiante
// ─────────────────────────────────────────────────────────────────────────────
class Estudiante implements Usuario {

    private final String id;
    private final String nombre;

    Estudiante(String id, String nombre) {
        this.id     = id;
        this.nombre = nombre;
    }

    @Override public String  getId()                        { return id; }
    @Override public String  getNombre()                    { return nombre; }
    @Override public String  getTipoUsuario()               { return "ESTUDIANTE"; }
    @Override public int     getDiasMaximoPrestamo()        { return 7; }
    @Override public int     getMaximoPrestamosSimultaneos() { return 3; }
    @Override public boolean puedeReservarSala()            { return true; }
}

// ─────────────────────────────────────────────────────────────────────────────
// Clase concreta: Bibliotecario
// ─────────────────────────────────────────────────────────────────────────────
class Bibliotecario implements Usuario {

    private final String id;
    private final String nombre;

    Bibliotecario(String id, String nombre) {
        this.id     = id;
        this.nombre = nombre;
    }

    @Override public String  getId()                        { return id; }
    @Override public String  getNombre()                    { return nombre; }
    @Override public String  getTipoUsuario()               { return "BIBLIOTECARIO"; }
    @Override public int     getDiasMaximoPrestamo()        { return 30; }
    @Override public int     getMaximoPrestamosSimultaneos() { return 10; }
    @Override public boolean puedeReservarSala()            { return true; }
}

// ─────────────────────────────────────────────────────────────────────────────
// Clase concreta: Admin
// ─────────────────────────────────────────────────────────────────────────────
class Admin implements Usuario {

    private final String id;
    private final String nombre;

    Admin(String id, String nombre) {
        this.id     = id;
        this.nombre = nombre;
    }

    @Override public String  getId()                        { return id; }
    @Override public String  getNombre()                    { return nombre; }
    @Override public String  getTipoUsuario()               { return "ADMIN"; }
    @Override public int     getDiasMaximoPrestamo()        { return 30; }
    @Override public int     getMaximoPrestamosSimultaneos() { return 20; }
    @Override public boolean puedeReservarSala()            { return true; }
}

// ─────────────────────────────────────────────────────────────────────────────
// Clase concreta: Posgrado — AGREGADA SIN MODIFICAR CLASES EXISTENTES
// Principio: Open/Closed (abierto para extensión, cerrado para modificación)
// ─────────────────────────────────────────────────────────────────────────────
class Posgrado implements Usuario {

    private final String id;
    private final String nombre;

    Posgrado(String id, String nombre) {
        this.id     = id;
        this.nombre = nombre;
    }

    @Override public String  getId()                        { return id; }
    @Override public String  getNombre()                    { return nombre; }
    @Override public String  getTipoUsuario()               { return "POSGRADO"; }
    @Override public int     getDiasMaximoPrestamo()        { return 14; }
    @Override public int     getMaximoPrestamosSimultaneos() { return 5; }
    @Override public boolean puedeReservarSala()            { return true; }
}
