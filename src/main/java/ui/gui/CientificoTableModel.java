package ui.gui;

import model.Cientifico;

import javax.swing.table.AbstractTableModel;
import java.util.List;

/**
 * Modelo de tabla de solo lectura para los científicos visibles.
 */
public class CientificoTableModel extends AbstractTableModel {

    private static final String[] COLUMNAS = {
            "ID", "Nombre", "Nacionalidad", "Área", "Nacimiento", "Aportes"
    };

    private List<Cientifico> cientificos = List.of();

    public void setCientificos(List<Cientifico> cientificos) {
        this.cientificos = List.copyOf(cientificos);
        fireTableDataChanged();
    }

    public Cientifico getCientificoAt(int fila) {
        return cientificos.get(fila);
    }

    @Override
    public int getRowCount() {
        return cientificos.size();
    }

    @Override
    public int getColumnCount() {
        return COLUMNAS.length;
    }

    @Override
    public String getColumnName(int column) {
        return COLUMNAS[column];
    }

    @Override
    public boolean isCellEditable(int rowIndex, int columnIndex) {
        return false;
    }

    @Override
    public Class<?> getColumnClass(int columnIndex) {
        return switch (columnIndex) {
            case 4 -> java.time.LocalDate.class;
            case 5 -> Integer.class;
            default -> String.class;
        };
    }

    @Override
    public Object getValueAt(int rowIndex, int columnIndex) {
        Cientifico cientifico = cientificos.get(rowIndex);
        return switch (columnIndex) {
            case 0 -> cientifico.getId();
            case 1 -> cientifico.getNombreCompleto();
            case 2 -> cientifico.getNacionalidad();
            case 3 -> cientifico.getAreaPrincipal().getDescripcion();
            case 4 -> cientifico.getFechaNacimiento();
            case 5 -> cientifico.getAportes().size();
            default -> "";
        };
    }
}
