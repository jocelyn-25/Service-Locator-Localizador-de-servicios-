package universidad.localizador;

import java.util.Objects;

/**
 * Misma funcionalidad que {@link AvisoAcademico}, pero con inyección por constructor. Se incluye solo
 * como contraste: aquí las dependencias son visibles y su ausencia falla al crear el objeto,
 * no más tarde al usarlo.
 */
public class AvisoAcademicoInyectado {

    private final RepositorioEstudiantes repositorio;
    private final ServicioNotificaciones notificaciones;

    /** Las dos dependencias son obligatorias y quedan a la vista en la firma del constructor. */
    public AvisoAcademicoInyectado(RepositorioEstudiantes repositorio, ServicioNotificaciones notificaciones) {
        this.repositorio = Objects.requireNonNull(repositorio, "Falta el repositorio de estudiantes.");
        this.notificaciones = Objects.requireNonNull(notificaciones, "Falta el servicio de notificaciones.");
    }

    /** Avisa a un estudiante; devuelve {@code false} si la matrícula no existe. */
    public boolean avisar(String matricula, String mensaje) {
        return repositorio.buscarPorMatricula(matricula)
                .map(estudiante -> {
                    notificaciones.enviar(estudiante.correo(), mensaje);
                    return true;
                })
                .orElse(false);
    }
}
