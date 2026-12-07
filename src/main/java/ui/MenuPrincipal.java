package ui;

import repository.ExportadorFicha;
import service.CatalogoService;

import java.util.function.Supplier;

/**
 * Punto de entrada de la interfaz de consola: selección de rol y despacho a
 * los menús de administrador e investigador.
 */
public class MenuPrincipal {

    private final CatalogoService service;
    private final ExportadorFicha exportador;
    private final Consola consola;
    private final Supplier<String> respaldo;

    public MenuPrincipal(CatalogoService service, ExportadorFicha exportador, Consola consola,
                         Supplier<String> respaldo) {
        this.service = service;
        this.exportador = exportador;
        this.consola = consola;
        this.respaldo = respaldo;
    }

    public void iniciar() {
        boolean salir = false;
        while (!salir) {
            consola.imprimir("");
            consola.imprimir("=== Catálogo Biográfico Científico ===");
            consola.imprimir("1. Administrador");
            consola.imprimir("2. Investigador");
            consola.imprimir("0. Salir");
            Integer opcion = consola.leerEntero("Seleccione rol: ");
            if (opcion == null) {
                break;
            }
            switch (opcion) {
                case 1 -> new MenuAdministrador(service, respaldo, consola).iniciar();
                case 2 -> new MenuInvestigador(service, exportador, consola).iniciar();
                case 0 -> salir = true;
                default -> consola.imprimir("Opción inválida.");
            }
        }
        consola.imprimir("Hasta luego.");
    }
}
