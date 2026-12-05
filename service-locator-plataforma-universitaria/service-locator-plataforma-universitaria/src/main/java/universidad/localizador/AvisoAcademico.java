package universidad.localizador;

/**
 * Cliente del Service Locator: envía avisos a estudiantes pidiendo sus servicios al localizador
 * global en el momento de usarlos. No declara sus dependencias en el constructor, por eso quedan
 * <b>ocultas</b>: si falta un servicio, el error aparece recién al ejecutar {@link #avisar}.
 */
public class AvisoAcademico {

    /**
     * Avisa a un estudiante por su matrícula.
     *
     * @return {@code true} si se envió el aviso; {@code false} si la matrícula no existe
     * @throws ServicioNoRegistradoException si falta algún servicio en el localizador
     */
    public boolean avisar(String matricula, String mensaje) {
        LocalizadorServicios localizador = Servicios.localizador();
        RepositorioEstudiantes repositorio = localizador.obtener(RepositorioEstudiantes.class);
        ServicioNotificaciones notificaciones = localizador.obtener(ServicioNotificaciones.class);
        return repositorio.buscarPorMatricula(matricula)
                .map(estudiante -> {
                    notificaciones.enviar(estudiante.correo(), mensaje);
                    return true;
                })
                .orElse(false);
    }
}
