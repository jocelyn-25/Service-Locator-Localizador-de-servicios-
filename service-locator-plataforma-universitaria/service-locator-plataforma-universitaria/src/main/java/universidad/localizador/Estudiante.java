package universidad.localizador;

/**
 * Estudiante de la plataforma universitaria.
 *
 * @param matricula identificador único
 * @param nombre    nombre completo
 * @param correo    correo para avisos
 */
public record Estudiante(String matricula, String nombre, String correo) { }
