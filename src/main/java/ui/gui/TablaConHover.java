package ui.gui;

import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.table.TableCellRenderer;
import javax.swing.table.TableModel;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseMotionAdapter;

/**
 * Tabla del tema oscuro con hover reactivo sobre la fila bajo el cursor y
 * fondos translúcidos pintados sobre el degradado.
 */
public class TablaConHover extends JTable {

    private int filaHover = -1;

    public TablaConHover(TableModel modelo) {
        super(modelo);
        setOpaque(false);
        setRowHeight(30);
        setShowVerticalLines(false);
        setShowHorizontalLines(true);
        setGridColor(TemaFluent.BORDE_SUBTIL);
        setIntercellSpacing(new Dimension(0, 1));
        setFillsViewportHeight(true);
        setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        setSelectionBackground(TemaFluent.CAPA_SELECCION);
        setSelectionForeground(TemaFluent.TEXTO_PRIMARIO);
        setFont(TemaFluent.fuenteCuerpo(12));
        setForeground(TemaFluent.TEXTO_PRIMARIO);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        TemaFluent.aplicarEstilo(this, TemaFluent.estiloTabla());
        getTableHeader().setBackground(TemaFluent.CAPA_BOTON);
        getTableHeader().setFont(TemaFluent.fuenteCuerpoNegrita(11));
        getTableHeader().setForeground(TemaFluent.TEXTO_SECUNDARIO);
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
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int ancho = getWidth();
        int alto = getHeight();
        for (int fila = 0; fila < getRowCount(); fila++) {
            Rectangle rect = getCellRect(fila, 0, true);
            if (rect.y > alto) {
                break;
            }
            if (rect.y + rect.height < 0) {
                continue;
            }
            Color fondo = isRowSelected(fila) ? TemaFluent.CAPA_SELECCION
                    : fila == filaHover ? TemaFluent.CAPA_TARJETA : null;
            if (fondo != null) {
                g2.setColor(fondo);
                g2.fillRect(0, rect.y, ancho, rect.height);
            }
        }
        g2.dispose();
        super.paintComponent(g);
    }

    @Override
    public Component prepareRenderer(TableCellRenderer renderer, int row, int column) {
        Component componente = super.prepareRenderer(renderer, row, column);
        if (componente instanceof javax.swing.JComponent jComponent) {
            jComponent.setOpaque(false);
        }
        componente.setForeground(TemaFluent.TEXTO_PRIMARIO);
        return componente;
    }
}
