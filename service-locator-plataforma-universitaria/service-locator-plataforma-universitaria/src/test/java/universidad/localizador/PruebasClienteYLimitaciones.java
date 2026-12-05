package universidad.localizador;

import universidad.localizador.pruebas.marco.SuiteDePruebas;

/**
 * Criterio 4: un cliente puede obtener sus servicios del localizador y cambiarlos sin modificarlo; y se
 * documentan con pruebas las limitaciones del patrón (dependencias ocultas y estado global).
 */
public class PruebasClienteYLimitaciones extends SuiteDePruebas {

    @Override
    public String nombreSuite() { return "Cliente que usa el localizador y limitaciones del patrón"; }

    /** Deja el localizador global vacío y listo para que cada prueba registre lo que necesita. */
    private static LocalizadorServicios nuevoLocalizadorGlobal() {
        LocalizadorServicios localizador = new LocalizadorServicios();
        Servicios.reemplazar(localizador);
        return localizador;
    }

    /** Registra un repositorio con una estudiante de ejemplo. */
    private static RepositorioEstudiantesMemoria repositorioConAna() {
        RepositorioEstudiantesMemoria repositorio = new RepositorioEstudiantesMemoria();
        repositorio.agregar(new Estudiante("2024001", "Ana López", "ana@correo.mx"));
        return repositorio;
    }

    @Override
    protected void definirPruebas() {

        prueba("El cliente obtiene sus servicios del localizador y envía el aviso al correo correcto", () -> {
            LocalizadorServicios localizador = nuevoLocalizadorGlobal();
            NotificadorEspia espia = new NotificadorEspia();
            localizador.registrar(RepositorioEstudiantes.class, repositorioConAna());
            localizador.registrar(ServicioNotificaciones.class, espia);
            afirmar(new AvisoAcademico().avisar("2024001", "Hola"), "El aviso debe enviarse");
            afirmarIgual("ana@correo.mx", espia.destinatarios.get(0), "Correo de la estudiante");
            afirmarIgual("Hola", espia.mensajes.get(0), "Mensaje enviado");
        });

        prueba("Se puede cambiar la implementación sin tocar el cliente", () -> {
            LocalizadorServicios localizador = nuevoLocalizadorGlobal();
            localizador.registrar(RepositorioEstudiantes.class, repositorioConAna());
            NotificadorEspia primero = new NotificadorEspia();
            NotificadorEspia segundo = new NotificadorEspia();
            AvisoAcademico cliente = new AvisoAcademico(); // El mismo cliente en los dos avisos.
            localizador.registrar(ServicioNotificaciones.class, primero);
            cliente.avisar("2024001", "Uno");
            localizador.registrar(ServicioNotificaciones.class, segundo);
            cliente.avisar("2024001", "Dos");
            afirmarIgual(1, primero.mensajes.size(), "El primero recibió solo el primer aviso");
            afirmarIgual("Dos", segundo.mensajes.get(0), "El segundo recibió el segundo aviso");
        });

        prueba("Una matrícula inexistente no envía ningún aviso", () -> {
            LocalizadorServicios localizador = nuevoLocalizadorGlobal();
            NotificadorEspia espia = new NotificadorEspia();
            localizador.registrar(RepositorioEstudiantes.class, repositorioConAna());
            localizador.registrar(ServicioNotificaciones.class, espia);
            afirmar(!new AvisoAcademico().avisar("9999999", "Hola"), "Debe devolver false");
            afirmarIgual(0, espia.mensajes.size(), "Sin avisos");
        });

        prueba("Limitación: la dependencia faltante se descubre tarde, al usar el cliente", () -> {
            nuevoLocalizadorGlobal(); // Localizador vacío: nadie registró nada.
            AvisoAcademico cliente = new AvisoAcademico(); // Crear el cliente NO falla...
            afirmarLanza(ServicioNoRegistradoException.class, () -> cliente.avisar("2024001", "Hola"),
                    "...pero usarlo sí falla por una dependencia oculta");
        });

        prueba("Contraste: con inyección por constructor la dependencia faltante falla al crear el objeto", () -> {
            afirmarLanza(NullPointerException.class, () -> new AvisoAcademicoInyectado(null, new NotificadorEspia()),
                    "Sin repositorio");
            afirmarLanza(NullPointerException.class, () -> new AvisoAcademicoInyectado(repositorioConAna(), null),
                    "Sin notificaciones");
        });

        prueba("Con las mismas dependencias, localizador e inyección producen el mismo resultado", () -> {
            LocalizadorServicios localizador = nuevoLocalizadorGlobal();
            NotificadorEspia espiaLocalizador = new NotificadorEspia();
            NotificadorEspia espiaInyectado = new NotificadorEspia();
            RepositorioEstudiantesMemoria repositorio = repositorioConAna();
            localizador.registrar(RepositorioEstudiantes.class, repositorio);
            localizador.registrar(ServicioNotificaciones.class, espiaLocalizador);
            new AvisoAcademico().avisar("2024001", "Hola");
            new AvisoAcademicoInyectado(repositorio, espiaInyectado).avisar("2024001", "Hola");
            afirmarIgual(espiaLocalizador.destinatarios, espiaInyectado.destinatarios, "Mismos destinatarios");
            afirmarIgual(espiaLocalizador.mensajes, espiaInyectado.mensajes, "Mismos mensajes");
        });

        prueba("El acceso global se puede sustituir y rechaza un localizador nulo", () -> {
            LocalizadorServicios propio = nuevoLocalizadorGlobal();
            afirmarMismo(propio, Servicios.localizador(), "Servicios.localizador() devuelve el sustituto");
            afirmarLanza(NullPointerException.class, () -> Servicios.reemplazar(null), "Localizador nulo");
        });
    }
}
