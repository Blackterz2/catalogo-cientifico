package ui.gui;

import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.table.TableCellRenderer;
import javax.swing.table.TableModel;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseMotionAdapter;

/**
 * Tabla editorial con hover reactivo sobre la fila bajo el cursor.
 */
public class TablaConHover extends JTable {

    private int filaHover = -1;

    public TablaConHover(TableModel modelo) {
        super(modelo);
        setRowHeight(30);
        setShowVerticalLines(false);
        setShowHorizontalLines(true);
        setGridColor(TemaEditorial.BORDE_SUBTIL);
        setIntercellSpacing(new Dimension(0, 1));
        setFillsViewportHeight(true);
        setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        setBackground(TemaEditorial.SUPERFICIE);
        setSelectionBackground(TemaEditorial.TARJETA_SELECCIONADA);
        setSelectionForeground(TemaEditorial.TEXTO_PRIMARIO);
        setFont(TemaEditorial.fuenteCuerpo(12));
        setForeground(TemaEditorial.TEXTO_PRIMARIO);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        getTableHeader().setBackground(TemaEditorial.SUPERFICIE_SECUNDARIA);
        getTableHeader().setFont(TemaEditorial.fuenteCuerpoNegrita(11));
        getTableHeader().setForeground(TemaEditorial.TEXTO_SECUNDARIO);
        getTableHeader().setReorderingAllowed(false);

        addMouseMotionListener(new MouseMotionAdapter() {
            @Override
            public void mouseMoved(MouseEvent e) {
                int fila = rowAtPoint(e.getPoint());
                if (fila != filaHover) {
                    filaHover = fila;
                    repaint();
                }
            }
        });
        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseExited(MouseEvent e) {
                filaHover = -1;
                repaint();
            }
        });
    }

    @Override
    public Component prepareRenderer(TableCellRenderer renderer, int row, int column) {
        Component componente = super.prepareRenderer(renderer, row, column);
        if (!isRowSelected(row)) {
            componente.setBackground(row == filaHover
                    ? TemaEditorial.SUPERFICIE_SECUNDARIA : TemaEditorial.SUPERFICIE);
            componente.setForeground(TemaEditorial.TEXTO_PRIMARIO);
        }
        return componente;
    }
}
