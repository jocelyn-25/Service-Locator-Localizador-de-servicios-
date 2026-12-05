package universidad.localizador;

import java.util.Optional;

/** Servicio de consulta de estudiantes. */
public interface RepositorioEstudiantes {

    /** Busca un estudiante por matrícula. */
    Optional<Estudiante> buscarPorMatricula(String matricula);
}
