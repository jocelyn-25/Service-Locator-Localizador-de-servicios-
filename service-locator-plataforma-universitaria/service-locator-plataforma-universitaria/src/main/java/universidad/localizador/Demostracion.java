package universidad.localizador;

/** Demostración ejecutable del Service Locator: avisos académicos con servicios registrados. */
public class Demostracion {

    /** Punto de entrada: registra servicios, envía avisos y muestra el error de un servicio faltante. */
    public static void main(String[] args) {
        System.out.println("=== Service Locator: avisos académicos ===");
        LocalizadorServicios localizador = new LocalizadorServicios();
        Servicios.reemplazar(localizador);

        RepositorioEstudiantesMemoria repositorio = new RepositorioEstudiantesMemoria();
        repositorio.agregar(new Estudiante("2024001", "Ana López", "a2024001@alumnos.universidad.edu.mx"));
        localizador.registrar(RepositorioEstudiantes.class, repositorio);
        // El notificador se registra como perezoso: no se crea hasta el primer aviso.
        localizador.registrarPerezoso(ServicioNotificaciones.class, () -> {
            System.out.println("  (se crea el notificador por primera vez)");
            return new NotificadorConsola();
        });

        AvisoAcademico aviso = new AvisoAcademico();
        System.out.println("Aviso a 2024001 enviado: " + aviso.avisar("2024001", "Tu inscripción fue confirmada."));
        System.out.println("Aviso a 2024001 enviado: " + aviso.avisar("2024001", "Hay cambio de aula."));
        System.out.println("Aviso a 9999999 enviado: " + aviso.avisar("9999999", "No existe."));

        localizador.eliminar(ServicioNotificaciones.class);
        try {
            aviso.avisar("2024001", "Esto fallará.");
        } catch (ServicioNoRegistradoException e) {
            System.out.println("Error tardío por dependencia oculta: " + e.getMessage());
        }
    }
}
