package universidad.localizador;

/** Se lanza cuando se pide al localizador un servicio que nadie registró. */
public class ServicioNoRegistradoException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    /** Crea la excepción indicando qué tipo de servicio faltaba. */
    public ServicioNoRegistradoException(Class<?> tipo) {
        super("No hay ningún servicio registrado para: " + tipo.getName());
    }
}
