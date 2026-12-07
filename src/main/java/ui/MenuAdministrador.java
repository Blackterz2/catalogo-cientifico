package ui;

import exception.CatalogoException;
import model.AporteCientifico;
import model.AreaConocimiento;
import model.Cientifico;
import model.TipoAporte;
import service.CatalogoService;

import java.time.LocalDate;
import java.util.List;
import java.util.function.Supplier;

/**
 * Menú del rol administrador: CRUD de científicos, gestión de aportes y
 * respaldo manual.
 */
public class MenuAdministrador {

    private final CatalogoService service;
    private final Supplier<String> respaldo;
    private final Consola consola;

    public MenuAdministrador(CatalogoService service, Supplier<String> respaldo, Consola consola) {
        this.service = service;
        this.respaldo = respaldo;
        this.consola = consola;
    }

    public void iniciar() {
        boolean volver = false;
        while (!volver) {
            consola.imprimir("");
            consola.imprimir("--- Administrador ---");
            consola.imprimir("1. Registrar científico");
            consola.imprimir("2. Listar científicos");
            consola.imprimir("3. Actualizar científico");
            consola.imprimir("4. Eliminar científico");
            consola.imprimir("5. Agregar aporte");
            consola.imprimir("6. Remover aporte");
            consola.imprimir("7. Respaldo manual");
            consola.imprimir("0. Volver");
            Integer opcion = consola.leerEntero("Opción: ");
            if (opcion == null) {
                return;
            }
            switch (opcion) {
                case 1 -> registrar();
                case 2 -> listar();
                case 3 -> actualizar();
                case 4 -> eliminar();
                case 5 -> agregarAporte();
                case 6 -> removerAporte();
                case 7 -> consola.imprimir(respaldo.get());
                case 0 -> volver = true;
                default -> consola.imprimir("Opción inválida.");
            }
        }
    }

    private void registrar() {
        try {
            String nombre = consola.leerTextoObligatorio("Nombre completo: ");
            if (nombre == null) {
                return;
            }
            String nacionalidad = consola.leerTextoObligatorio("Nacionalidad: ");
            if (nacionalidad == null) {
                return;
            }
            LocalDate nacimiento = consola.leerFecha("Fecha de nacimiento (yyyy-MM-dd): ", true);
            if (nacimiento == null) {
                return;
            }
            LocalDate defuncion = consola.leerFecha(
                    "Fecha de defunción (yyyy-MM-dd, vacío si vive): ", false);
            AreaConocimiento area = consola.elegirEnum("Área principal:", AreaConocimiento.values());
            if (area == null) {
                return;
            }
            String sintesis = consola.leerTextoObligatorio("Síntesis biográfica: ");
            if (sintesis == null) {
                return;
            }

            Cientifico cientifico = new Cientifico(nombre, nacionalidad, nacimiento, defuncion,
                    area, sintesis);
            service.registrar(cientifico);
            consola.imprimir("Científico registrado: " + cientifico.getNombreCompleto()
                    + " (ID: " + cientifico.getId() + ")");
        } catch (CatalogoException e) {
            consola.imprimir("Error: " + e.getMessage());
        }
    }

    private void listar() {
        List<Cientifico> todos = service.listarTodos();
        if (todos.isEmpty()) {
            consola.imprimir("No hay científicos registrados.");
            return;
        }
        for (Cientifico cientifico : todos) {
            consola.imprimir(VistaConsola.resumen(cientifico));
        }
    }

    private void actualizar() {
        String id = consola.leerTextoObligatorio("ID del científico a actualizar: ");
        if (id == null) {
            return;
        }
        try {
            Cientifico actual = service.obtenerPorId(id);
            consola.imprimir("Actualizando: " + actual.getNombreCompleto()
                    + " (los aportes se conservan)");
            String nombre = consola.leerTextoObligatorio("Nuevo nombre completo: ");
            if (nombre == null) {
                return;
            }
            String nacionalidad = consola.leerTextoObligatorio("Nueva nacionalidad: ");
            if (nacionalidad == null) {
                return;
            }
            LocalDate nacimiento = consola.leerFecha("Nueva fecha de nacimiento (yyyy-MM-dd): ", true);
            if (nacimiento == null) {
                return;
            }
            LocalDate defuncion = consola.leerFecha(
                    "Nueva fecha de defunción (yyyy-MM-dd, vacío si vive): ", false);
            AreaConocimiento area = consola.elegirEnum("Nueva área principal:",
                    AreaConocimiento.values());
            if (area == null) {
                return;
            }
            String sintesis = consola.leerTextoObligatorio("Nueva síntesis biográfica: ");
            if (sintesis == null) {
                return;
            }

            if (!consola.confirmar("¿Guardar los cambios de " + actual.getNombreCompleto() + "?")) {
                consola.imprimir("Operación cancelada.");
                return;
            }
            service.actualizar(new Cientifico(id, nombre, nacionalidad, nacimiento, defuncion,
                    area, sintesis, actual.getAportes()));
            consola.imprimir("Científico actualizado.");
        } catch (CatalogoException e) {
            consola.imprimir("Error: " + e.getMessage());
        }
    }

    private void eliminar() {
        String id = consola.leerTextoObligatorio("ID del científico a eliminar: ");
        if (id == null) {
            return;
        }
        try {
            Cientifico cientifico = service.obtenerPorId(id);
            if (!consola.confirmar("¿Eliminar a " + cientifico.getNombreCompleto() + "?")) {
                consola.imprimir("Operación cancelada.");
                return;
            }
            service.eliminar(id);
            consola.imprimir("Científico eliminado.");
        } catch (CatalogoException e) {
            consola.imprimir("Error: " + e.getMessage());
        }
    }

    private void agregarAporte() {
        String id = consola.leerTextoObligatorio("ID del científico: ");
        if (id == null) {
            return;
        }
        try {
            Cientifico cientifico = service.obtenerPorId(id);
            consola.imprimir("Agregando aporte a: " + cientifico.getNombreCompleto());
            String titulo = consola.leerTextoObligatorio("Título del aporte: ");
            if (titulo == null) {
                return;
            }
            String descripcion = consola.leerTextoObligatorio("Descripción: ");
            if (descripcion == null) {
                return;
            }
            Integer anio = consola.leerEntero("Año: ");
            if (anio == null) {
                return;
            }
            TipoAporte tipo = consola.elegirEnum("Tipo de aporte:", TipoAporte.values());
            if (tipo == null) {
                return;
            }

            service.agregarAporte(id, new AporteCientifico(titulo, descripcion, anio, tipo));
            consola.imprimir("Aporte agregado.");
        } catch (CatalogoException e) {
            consola.imprimir("Error: " + e.getMessage());
        }
    }

    private void removerAporte() {
        String id = consola.leerTextoObligatorio("ID del científico: ");
        if (id == null) {
            return;
        }
        try {
            Cientifico cientifico = service.obtenerPorId(id);
            if (cientifico.getAportes().isEmpty()) {
                consola.imprimir("El científico no tiene aportes.");
                return;
            }
            consola.imprimir("Aportes de " + cientifico.getNombreCompleto() + ":");
            for (int i = 0; i < cientifico.getAportes().size(); i++) {
                consola.imprimir((i + 1) + ". " + VistaConsola.aporte(cientifico.getAportes().get(i)));
            }
            Integer opcion = consola.leerEntero("Número de aporte a remover: ");
            if (opcion == null) {
                return;
            }
            if (opcion < 1 || opcion > cientifico.getAportes().size()) {
                consola.imprimir("Opción fuera de rango.");
                return;
            }
            AporteCientifico aporte = cientifico.getAportes().get(opcion - 1);
            if (!consola.confirmar("¿Remover el aporte \"" + aporte.getTitulo() + "\"?")) {
                consola.imprimir("Operación cancelada.");
                return;
            }
            service.removerAporte(id, aporte.getId());
            consola.imprimir("Aporte eliminado.");
        } catch (CatalogoException e) {
            consola.imprimir("Error: " + e.getMessage());
        }
    }
}
