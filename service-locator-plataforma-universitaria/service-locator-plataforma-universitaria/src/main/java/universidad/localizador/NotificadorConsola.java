package universidad.localizador;

/** Implementación que imprime los avisos en consola (sustituye al correo real en la demostración). */
public class NotificadorConsola implements ServicioNotificaciones {

    @Override
    public void enviar(String destinatario, String mensaje) {
        System.out.println("  [Aviso] Para " + destinatario + ": " + mensaje);
    }
}
