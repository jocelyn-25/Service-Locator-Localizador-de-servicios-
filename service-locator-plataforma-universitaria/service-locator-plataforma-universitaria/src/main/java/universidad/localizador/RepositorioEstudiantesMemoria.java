package universidad.localizador;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/** Repositorio que guarda los estudiantes en memoria. */
public class RepositorioEstudiantesMemoria implements RepositorioEstudiantes {

    private final Map<String, Estudiante> estudiantes = new HashMap<>();

    /** Agrega un estudiante al repositorio. */
    public void agregar(Estudiante estudiante) {
        estudiantes.put(estudiante.matricula(), estudiante);
    }

    @Override
    public Optional<Estudiante> buscarPorMatricula(String matricula) {
        return Optional.ofNullable(estudiantes.get(matricula));
    }
}
