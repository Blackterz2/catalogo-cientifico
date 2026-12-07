package ui;

import exception.CatalogoException;
import model.AreaConocimiento;
import model.Cientifico;
import model.TipoAporte;
import repository.ExportadorFicha;
import service.CatalogoService;

import java.nio.file.InvalidPathException;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;

/**
 * Menú del rol investigador: búsqueda por texto, filtros y exportación de
 * fichas.
 */
public class MenuInvestigador {

    private final CatalogoService service;
    private final ExportadorFicha exportador;
    private final Consola consola;

    public MenuInvestigador(CatalogoService service, ExportadorFicha exportador, Consola consola) {
        this.service = service;
        this.exportador = exportador;
        this.consola = consola;
    }

    public void iniciar() {
        boolean volver = false;
        while (!volver) {
            consola.imprimir("");
            consola.imprimir("--- Investigador ---");
            consola.imprimir("1. Buscar por texto");
            consola.imprimir("2. Filtrar por área");
            consola.imprimir("3. Filtrar por tipo de aporte");
            consola.imprimir("4. Filtrar por rango de fechas");
            consola.imprimir("5. Exportar ficha");
            consola.imprimir("0. Volver");
            Integer opcion = consola.leerEntero("Opción: ");
            if (opcion == null) {
                return;
            }
            switch (opcion) {
                case 1 -> buscar();
                case 2 -> filtrarPorArea();
                case 3 -> filtrarPorTipoAporte();
                case 4 -> filtrarPorRangoFechas();
                case 5 -> exportarFicha();
                case 0 -> volver = true;
                default -> consola.imprimir("Opción inválida.");
            }
        }
    }

    private void buscar() {
        String texto = consola.leerTexto("Texto a buscar (nombre/apellido): ");
        if (texto == null) {
            return;
        }
        mostrar(service.buscarPorTexto(texto));
    }

    private void filtrarPorArea() {
        AreaConocimiento area = consola.elegirEnum("Área a filtrar:", AreaConocimiento.values());
        if (area == null) {
            return;
        }
        mostrar(service.filtrarPorArea(area));
    }

    private void filtrarPorTipoAporte() {
        TipoAporte tipo = consola.elegirEnum("Tipo de aporte a filtrar:", TipoAporte.values());
        if (tipo == null) {
            return;
        }
        mostrar(service.filtrarPorTipoAporte(tipo));
    }

    private void filtrarPorRangoFechas() {
        LocalDate desde = consola.leerFecha("Desde (yyyy-MM-dd): ", true);
        if (desde == null) {
            return;
        }
        LocalDate hasta = consola.leerFecha("Hasta (yyyy-MM-dd): ", true);
        if (hasta == null) {
            return;
        }
        try {
            mostrar(service.filtrarPorRangoFechas(desde, hasta));
        } catch (CatalogoException e) {
            consola.imprimir("Error: " + e.getMessage());
        }
    }

    private void exportarFicha() {
        String id = consola.leerTextoObligatorio("ID del científico: ");
        if (id == null) {
            return;
        }
        String directorio = consola.leerTexto("Directorio de salida (vacío = fichas): ");
        if (directorio == null) {
            return;
        }
        try {
            Path destino = directorio.isBlank() ? Path.of("fichas") : Path.of(directorio);
            Cientifico cientifico = service.obtenerPorId(id);
            List<Path> generados = exportador.exportar(cientifico, destino);
            consola.imprimir("Ficha exportada:");
            for (Path ruta : generados) {
                consola.imprimir(" - " + ruta.toAbsolutePath());
            }
        } catch (CatalogoException | InvalidPathException e) {
            consola.imprimir("Error: " + e.getMessage());
        }
    }

    private void mostrar(List<Cientifico> cientificos) {
        if (cientificos.isEmpty()) {
            consola.imprimir("Sin resultados.");
            return;
        }
        for (Cientifico cientifico : cientificos) {
            consola.imprimir(VistaConsola.resumen(cientifico));
        }
    }
}
