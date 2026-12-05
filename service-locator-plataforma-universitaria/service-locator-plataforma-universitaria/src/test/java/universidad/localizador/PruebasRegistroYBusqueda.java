package universidad.localizador;

import universidad.localizador.pruebas.marco.SuiteDePruebas;

/** Criterios 1 y 2: registrar servicios por tipo, obtenerlos, sustituirlos y reportar los que faltan. */
public class PruebasRegistroYBusqueda extends SuiteDePruebas {

    @Override
    public String nombreSuite() { return "Registro y búsqueda de servicios por tipo"; }

    @Override
    protected void definirPruebas() {

        prueba("Un servicio registrado se obtiene por su tipo (misma instancia)", () -> {
            LocalizadorServicios localizador = new LocalizadorServicios();
            NotificadorEspia espia = new NotificadorEspia();
            localizador.registrar(ServicioNotificaciones.class, espia);
            afirmarMismo(espia, localizador.obtener(ServicioNotificaciones.class), "Debe devolver el mismo objeto");
        });

        prueba("Pedir un servicio no registrado lanza ServicioNoRegistradoException con el tipo", () -> {
            LocalizadorServicios localizador = new LocalizadorServicios();
            try {
                localizador.obtener(ServicioNotificaciones.class);
                afirmar(false, "Debía lanzar excepción");
            } catch (ServicioNoRegistradoException e) {
                afirmar(e.getMessage().contains("ServicioNotificaciones"), "El mensaje nombra el tipo faltante");
            }
        });

        prueba("Registrar de nuevo el mismo tipo reemplaza la implementación", () -> {
            LocalizadorServicios localizador = new LocalizadorServicios();
            NotificadorEspia primero = new NotificadorEspia();
            NotificadorEspia segundo = new NotificadorEspia();
            localizador.registrar(ServicioNotificaciones.class, primero);
            localizador.registrar(ServicioNotificaciones.class, segundo);
            afirmarMismo(segundo, localizador.obtener(ServicioNotificaciones.class), "Gana el último registro");
        });

        prueba("Servicios de tipos distintos conviven sin mezclarse", () -> {
            LocalizadorServicios localizador = new LocalizadorServicios();
            RepositorioEstudiantesMemoria repositorio = new RepositorioEstudiantesMemoria();
            NotificadorEspia espia = new NotificadorEspia();
            localizador.registrar(RepositorioEstudiantes.class, repositorio);
            localizador.registrar(ServicioNotificaciones.class, espia);
            afirmarMismo(repositorio, localizador.obtener(RepositorioEstudiantes.class), "Repositorio");
            afirmarMismo(espia, localizador.obtener(ServicioNotificaciones.class), "Notificaciones");
        });

        prueba("estaRegistrado, eliminar y limpiar", () -> {
            LocalizadorServicios localizador = new LocalizadorServicios();
            afirmar(!localizador.estaRegistrado(ServicioNotificaciones.class), "Al inicio no hay nada");
            localizador.registrar(ServicioNotificaciones.class, new NotificadorEspia());
            localizador.registrar(RepositorioEstudiantes.class, new RepositorioEstudiantesMemoria());
            afirmar(localizador.estaRegistrado(ServicioNotificaciones.class), "Registrado");
            localizador.eliminar(ServicioNotificaciones.class);
            afirmar(!localizador.estaRegistrado(ServicioNotificaciones.class), "Eliminado");
            afirmar(localizador.estaRegistrado(RepositorioEstudiantes.class), "El otro sigue");
            localizador.limpiar();
            afirmar(!localizador.estaRegistrado(RepositorioEstudiantes.class), "Todo limpio");
        });

        prueba("Los argumentos nulos se rechazan", () -> {
            LocalizadorServicios localizador = new LocalizadorServicios();
            afirmarLanza(NullPointerException.class, () -> localizador.registrar(null, "x"), "Tipo nulo");
            afirmarLanza(NullPointerException.class,
                    () -> localizador.registrar(ServicioNotificaciones.class, null), "Servicio nulo");
            afirmarLanza(NullPointerException.class,
                    () -> localizador.registrarPerezoso(ServicioNotificaciones.class, null), "Proveedor nulo");
            afirmarLanza(NullPointerException.class, () -> localizador.obtener(null), "Obtener con tipo nulo");
        });
    }
}
