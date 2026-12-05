package universidad.localizador;

import java.util.Objects;

/**
 * Punto de acceso global al localizador, tal como lo usa el patrón clásico: cualquier clase llama a
 * {@code Servicios.localizador()} sin recibirlo por parámetro. Es cómodo, pero convierte al localizador
 * en estado global (ver las limitaciones en el README).
 */
public final class Servicios {

    private static volatile LocalizadorServicios actual = new LocalizadorServicios();

    /** Clase de utilidad: no se instancia. */
    private Servicios() { }

    /** Localizador global en uso. */
    public static LocalizadorServicios localizador() {
        return actual;
    }

    /** Sustituye el localizador global (útil para dejarlo limpio en cada prueba). */
    public static void reemplazar(LocalizadorServicios nuevo) {
        actual = Objects.requireNonNull(nuevo, "El localizador no puede ser nulo.");
    }
}
