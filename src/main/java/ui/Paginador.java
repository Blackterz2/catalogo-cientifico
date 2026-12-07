package ui;

import java.util.List;
import java.util.Locale;

/**
 * Muestra listados largos en páginas de tamaño fijo con controles de
 * navegación. El encabezado se repite en cada página y el total refleja la
 * cantidad de registros, no de líneas.
 */
final class Paginador {

    static final int TAMANO_PAGINA = 10;

    private Paginador() {
    }

    static void mostrar(Consola consola, String encabezado, List<String> filas) {
        if (filas == null || filas.isEmpty()) {
            consola.aviso("No hay registros para mostrar.");
            return;
        }
        int totalPaginas = (filas.size() + TAMANO_PAGINA - 1) / TAMANO_PAGINA;
        int pagina = 1;
        while (true) {
            int desde = (pagina - 1) * TAMANO_PAGINA;
            int hasta = Math.min(desde + TAMANO_PAGINA, filas.size());
            consola.imprimir("Página " + pagina + " de " + totalPaginas
                    + " | Total: " + filas.size());
            consola.imprimir(encabezado);
            for (int i = desde; i < hasta; i++) {
                consola.imprimir(filas.get(i));
            }
            if (totalPaginas == 1) {
                return;
            }
            consola.imprimir("[N] Siguiente | [P] Anterior | [S] Salir");
            String opcion = consola.leerTexto("Opción: ");
            if (opcion == null) {
                return;
            }
            switch (opcion.toLowerCase(Locale.ROOT)) {
                case "n" -> {
                    if (pagina < totalPaginas) {
                        pagina++;
                    } else {
                        consola.aviso("Ya está en la última página.");
                    }
                }
                case "p" -> {
                    if (pagina > 1) {
                        pagina--;
                    } else {
                        consola.aviso("Ya está en la primera página.");
                    }
                }
                case "s" -> {
                    return;
                }
                default -> consola.aviso("Opción inválida. Use N, P o S.");
            }
        }
    }
}
