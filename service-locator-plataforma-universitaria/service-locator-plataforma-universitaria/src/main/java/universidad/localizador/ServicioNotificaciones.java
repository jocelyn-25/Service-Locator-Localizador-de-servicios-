package universidad.localizador;

/** Servicio que envía avisos; puede ser correo, SMS o consola. */
public interface ServicioNotificaciones {

    /** Envía un mensaje a un destinatario. */
    void enviar(String destinatario, String mensaje);
}
