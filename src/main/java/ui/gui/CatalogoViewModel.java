package ui.gui;

import model.AreaConocimiento;
import model.Cientifico;
import service.CatalogoService;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Estado de la vista master-detail independiente de Swing: mantiene el rol,
 * los filtros, la selección y la habilitación de acciones. Es testeable en
 * modo headless.
 */
public class CatalogoViewModel {

    private final CatalogoService service;
    private final CientificoTableModel tableModel = new CientificoTableModel();
    private final List<Cientifico> todos = new ArrayList<>();

    private String textoFiltro = "";
    private AreaConocimiento areaFiltro;
    private RolUsuario rol = RolUsuario.ADMINISTRADOR;
    private Cientifico seleccionado;
    private boolean ocupado;

    public CatalogoViewModel(CatalogoService service) {
        this.service = service;
        recargar();
    }

    public void recargar() {
        todos.clear();
        todos.addAll(service.listarTodos());
        aplicarFiltros();
    }

    public void setTextoFiltro(String texto) {
        this.textoFiltro = texto == null ? "" : texto.trim();
        aplicarFiltros();
    }

    public void setAreaFiltro(AreaConocimiento area) {
        this.areaFiltro = area;
        aplicarFiltros();
    }

    public void setRol(RolUsuario rol) {
        this.rol = rol == null ? RolUsuario.INVESTIGADOR : rol;
    }

    /**
     * Marca que hay una operación en curso: mientras esté ocupado ninguna
     * acción puede habilitarse, aunque cambie la selección, el rol o los
     * filtros.
     */
    public void setOcupado(boolean ocupado) {
        this.ocupado = ocupado;
    }

    public boolean estaOcupado() {
        return ocupado;
    }

    public void seleccionar(int fila) {
        this.seleccionado = (fila >= 0 && fila < tableModel.getRowCount())
                ? tableModel.getCientificoAt(fila)
                : null;
    }

    /**
     * Selecciona el primer científico visible según los filtros activos, o
     * limpia la selección si no hay visibles.
     */
    public void seleccionarPrimero() {
        seleccionar(tableModel.getRowCount() > 0 ? 0 : -1);
    }

    private void aplicarFiltros() {
        String consulta = textoFiltro.toLowerCase(Locale.ROOT);
        List<Cientifico> visibles = todos.stream()
                .filter(c -> consulta.isEmpty() || coincide(c, consulta))
                .filter(c -> areaFiltro == null || c.getAreaPrincipal() == areaFiltro)
                .toList();
        tableModel.setCientificos(visibles);
        if (seleccionado != null) {
            seleccionado = visibles.stream()
                    .filter(c -> c.equals(seleccionado))
                    .findFirst()
                    .orElse(null);
        }
    }

    /**
     * Búsqueda sobre datos reales: nombre, ID, área o título de algún aporte.
     */
    private static boolean coincide(Cientifico cientifico, String consulta) {
        return cientifico.getNombreCompleto().toLowerCase(Locale.ROOT).contains(consulta)
                || cientifico.getId().toLowerCase(Locale.ROOT).contains(consulta)
                || cientifico.getAreaPrincipal().getDescripcion().toLowerCase(Locale.ROOT)
                        .contains(consulta)
                || cientifico.getAportes().stream()
                        .anyMatch(a -> a.getTitulo().toLowerCase(Locale.ROOT).contains(consulta));
    }

    public CientificoTableModel getTableModel() {
        return tableModel;
    }

    public RolUsuario getRol() {
        return rol;
    }

    public Cientifico getSeleccionado() {
        return seleccionado;
    }

    public int total() {
        return todos.size();
    }

    public int visibles() {
        return tableModel.getRowCount();
    }

    public boolean puedeCrear() {
        return !ocupado && rol.permiteEscritura();
    }

    public boolean puedeActualizar() {
        return !ocupado && rol.permiteEscritura() && seleccionado != null;
    }

    public boolean puedeEliminar() {
        return !ocupado && rol.permiteEscritura() && seleccionado != null;
    }

    public boolean puedeAgregarAporte() {
        return !ocupado && rol.permiteEscritura() && seleccionado != null;
    }

    public boolean puedeRemoverAporte() {
        return !ocupado && rol.permiteEscritura() && seleccionado != null
                && !seleccionado.getAportes().isEmpty();
    }

    public boolean puedeExportar() {
        return !ocupado && seleccionado != null;
    }
}
