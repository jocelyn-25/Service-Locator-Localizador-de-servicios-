package universidad.localizador;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.atomic.AtomicInteger;
import universidad.localizador.pruebas.marco.SuiteDePruebas;

/** Criterio 3: los servicios registrados como perezosos se crean al primer pedido, una sola vez, también con hilos. */
public class PruebasProveedoresPerezosos extends SuiteDePruebas {

    @Override
    public String nombreSuite() { return "Servicios perezosos"; }

    @Override
    protected void definirPruebas() {

        prueba("Registrar un servicio perezoso no lo crea; el primer obtener sí", () -> {
            LocalizadorServicios localizador = new LocalizadorServicios();
            AtomicInteger creados = new AtomicInteger();
            localizador.registrarPerezoso(ServicioNotificaciones.class, () -> {
                creados.incrementAndGet();
                return new NotificadorEspia();
            });
            afirmarIgual(0, creados.get(), "Todavía no se crea");
            afirmar(localizador.estaRegistrado(ServicioNotificaciones.class), "Pero sí figura registrado");
            localizador.obtener(ServicioNotificaciones.class);
            afirmarIgual(1, creados.get(), "Se crea en el primer pedido");
        });

        prueba("El servicio perezoso se crea una sola vez y se reutiliza", () -> {
            LocalizadorServicios localizador = new LocalizadorServicios();
            AtomicInteger creados = new AtomicInteger();
            localizador.registrarPerezoso(ServicioNotificaciones.class, () -> {
                creados.incrementAndGet();
                return new NotificadorEspia();
            });
            ServicioNotificaciones primero = localizador.obtener(ServicioNotificaciones.class);
            afirmarMismo(primero, localizador.obtener(ServicioNotificaciones.class), "Segundo pedido");
            afirmarMismo(primero, localizador.obtener(ServicioNotificaciones.class), "Tercer pedido");
            afirmarIgual(1, creados.get(), "Una sola creación");
        });

        prueba("Registrar una instancia después anula la receta perezosa", () -> {
            LocalizadorServicios localizador = new LocalizadorServicios();
            AtomicInteger creados = new AtomicInteger();
            localizador.registrarPerezoso(ServicioNotificaciones.class, () -> {
                creados.incrementAndGet();
                return new NotificadorEspia();
            });
            NotificadorEspia directo = new NotificadorEspia();
            localizador.registrar(ServicioNotificaciones.class, directo);
            afirmarMismo(directo, localizador.obtener(ServicioNotificaciones.class), "Gana la instancia");
            afirmarIgual(0, creados.get(), "La receta nunca se ejecutó");
        });

        prueba("Registrar una receta después reemplaza la instancia anterior", () -> {
            LocalizadorServicios localizador = new LocalizadorServicios();
            localizador.registrar(ServicioNotificaciones.class, new NotificadorEspia());
            NotificadorEspia nuevo = new NotificadorEspia();
            localizador.registrarPerezoso(ServicioNotificaciones.class, () -> nuevo);
            afirmarMismo(nuevo, localizador.obtener(ServicioNotificaciones.class), "Gana la receta nueva");
        });

        prueba("Con 20 hilos simultáneos el servicio perezoso se crea una sola vez", () -> {
            LocalizadorServicios localizador = new LocalizadorServicios();
            AtomicInteger creados = new AtomicInteger();
            localizador.registrarPerezoso(ServicioNotificaciones.class, () -> {
                creados.incrementAndGet();
                try {
                    Thread.sleep(40); // Creación lenta: aumenta la posibilidad de carrera.
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
                return new NotificadorEspia();
            });
            CountDownLatch salida = new CountDownLatch(1);
            List<Object> obtenidos = Collections.synchronizedList(new ArrayList<>());
            List<Thread> hilos = new ArrayList<>();
            for (int i = 0; i < 20; i++) {
                Thread hilo = new Thread(() -> {
                    try {
                        salida.await();
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                    }
                    obtenidos.add(localizador.obtener(ServicioNotificaciones.class));
                });
                hilos.add(hilo);
                hilo.start();
            }
            salida.countDown();
            for (Thread hilo : hilos) {
                hilo.join();
            }
            afirmarIgual(1, creados.get(), "Una sola creación con 20 hilos");
            for (Object o : obtenidos) {
                afirmarMismo(obtenidos.get(0), o, "Todos reciben el mismo servicio");
            }
        });
    }
}
