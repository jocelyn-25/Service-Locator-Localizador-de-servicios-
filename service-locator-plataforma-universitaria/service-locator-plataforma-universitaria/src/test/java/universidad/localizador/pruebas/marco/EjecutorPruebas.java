package universidad.localizador.pruebas.marco;

import java.util.List;
import universidad.localizador.PruebasClienteYLimitaciones;
import universidad.localizador.PruebasProveedoresPerezosos;
import universidad.localizador.PruebasRegistroYBusqueda;

/**
 * Punto de entrada de las pruebas automatizadas: ejecuta todas las suites, imprime el resultado de cada
 * prueba y termina con código 0 si todas pasan (o 1 si alguna falla), de modo que se pueda usar en scripts.
 */
public class EjecutorPruebas {

    /** Ejecuta todas las suites e imprime el resumen. */
    public static void main(String[] args) {
        // Cada suite cubre un criterio de aceptación distinto del caso de uso.
        List<SuiteDePruebas> suites = List.of(
                new PruebasClienteYLimitaciones(),
                new PruebasProveedoresPerezosos(),
                new PruebasRegistroYBusqueda());

        int total = 0;
        int fallidas = 0;
        for (SuiteDePruebas suite : suites) {
            System.out.println();
            System.out.println("Suite: " + suite.nombreSuite());
            for (SuiteDePruebas.ResultadoPrueba r : suite.ejecutar()) {
                total++;
                if (r.exitosa()) {
                    System.out.println("  [OK]    " + r.nombre());
                } else {
                    fallidas++;
                    System.out.println("  [FALLO] " + r.nombre() + " -> " + r.detalle());
                }
            }
        }
        System.out.println();
        System.out.println("Resultado: " + total + " pruebas, " + (total - fallidas) + " exitosas, "
                + fallidas + " fallidas.");
        System.exit(fallidas == 0 ? 0 : 1);
    }
}
