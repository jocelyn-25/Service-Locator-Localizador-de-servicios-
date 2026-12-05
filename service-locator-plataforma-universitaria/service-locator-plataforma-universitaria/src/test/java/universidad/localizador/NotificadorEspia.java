package universidad.localizador;

import java.util.ArrayList;
import java.util.List;

/** Doble de prueba: anota los avisos recibidos en lugar de enviarlos. */
public class NotificadorEspia implements ServicioNotificaciones {

    /** Destinatarios que recibieron un aviso, en orden. */
    public final List<String> destinatarios = new ArrayList<>();

    /** Mensajes recibidos, en orden. */
    public final List<String> mensajes = new ArrayList<>();

    @Override
    public void enviar(String destinatario, String mensaje) {
        destinatarios.add(destinatario);
        mensajes.add(mensaje);
    }
}
