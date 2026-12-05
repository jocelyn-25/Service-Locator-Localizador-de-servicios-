package universidad.localizador;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.function.Supplier;

/**
 * <b>Service Locator</b>: registro central donde se guardan servicios por su tipo (normalmente una
 * interfaz) y desde donde cualquier clase puede pedirlos sin saber qué implementación concreta recibe
 * ni cómo se creó.
 *
 * <p>Soporta servicios ya creados ({@link #registrar}) y servicios <b>perezosos</b>
 * ({@link #registrarPerezoso}), que se crean la primera vez que se piden y se reutilizan. Es seguro
 * para varios hilos (métodos sincronizados).</p>
 */
public class LocalizadorServicios {

    /** Servicios ya creados, por tipo. */
    private final Map<Class<?>, Object> instancias = new HashMap<>();

    /** Recetas para crear servicios la primera vez que se pidan, por tipo. */
    private final Map<Class<?>, Supplier<?>> proveedores = new HashMap<>();

    /**
     * Registra un servicio ya creado. Si el tipo ya estaba registrado, se reemplaza
     * (así se puede sustituir una implementación por un doble de prueba).
     */
    public synchronized <T> void registrar(Class<T> tipo, T servicio) {
        Objects.requireNonNull(tipo, "El tipo del servicio es obligatorio.");
        Objects.requireNonNull(servicio, "El servicio no puede ser nulo.");
        proveedores.remove(tipo); // Una instancia nueva anula cualquier receta anterior.
        instancias.put(tipo, servicio);
    }

    /**
     * Registra la receta para crear el servicio cuando alguien lo pida por primera vez.
     * Reemplaza cualquier registro anterior del mismo tipo.
     */
    public synchronized <T> void registrarPerezoso(Class<T> tipo, Supplier<? extends T> proveedor) {
        Objects.requireNonNull(tipo, "El tipo del servicio es obligatorio.");
        Objects.requireNonNull(proveedor, "El proveedor no puede ser nulo.");
        instancias.remove(tipo); // La receta nueva anula la instancia anterior.
        proveedores.put(tipo, proveedor);
    }

    /**
     * Obtiene el servicio registrado para el tipo, creándolo si estaba registrado como perezoso.
     *
     * @throws ServicioNoRegistradoException si nadie registró ese tipo
     */
    public synchronized <T> T obtener(Class<T> tipo) {
        Objects.requireNonNull(tipo, "El tipo del servicio es obligatorio.");
        Object existente = instancias.get(tipo);
        if (existente == null && proveedores.containsKey(tipo)) {
            existente = proveedores.get(tipo).get(); // Primera petición: se crea...
            instancias.put(tipo, existente);         // ...y se guarda para reutilizarlo.
            proveedores.remove(tipo);
        }
        if (existente == null) {
            throw new ServicioNoRegistradoException(tipo);
        }
        return tipo.cast(existente);
    }

    /** Indica si hay un servicio (creado o perezoso) registrado para el tipo. */
    public synchronized boolean estaRegistrado(Class<?> tipo) {
        return instancias.containsKey(tipo) || proveedores.containsKey(tipo);
    }

    /** Quita el registro de un tipo. */
    public synchronized void eliminar(Class<?> tipo) {
        instancias.remove(tipo);
        proveedores.remove(tipo);
    }

    /** Quita todos los registros. */
    public synchronized void limpiar() {
        instancias.clear();
        proveedores.clear();
    }
}
