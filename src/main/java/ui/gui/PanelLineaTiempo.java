package ui.gui;

import javax.swing.JComponent;
import javax.swing.ToolTipManager;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseEvent;
import java.util.List;

/**
 * Línea de tiempo real dibujada con {@link Graphics2D}: nodos generados solo a
 * partir de los hitos del científico, con tooltip por nodo.
 */
public class PanelLineaTiempo extends JComponent {

    private static final int MARGEN = 18;
    private static final int RADIO_NODO = 5;
    private static final int TOLERANCIA = 10;

    private List<PerfilVisualHelper.Hito> hitos = List.of();

    public PanelLineaTiempo() {
        setPreferredSize(new Dimension(320, 96));
        setOpaque(false);
        ToolTipManager.sharedInstance().registerComponent(this);
    }

    public void setHitos(List<PerfilVisualHelper.Hito> hitos) {
        this.hitos = hitos == null ? List.of() : hitos;
        repaint();
    }

    @Override
    public Dimension getMinimumSize() {
        return new Dimension(0, getPreferredSize().height);
    }

    @Override
    public String getToolTipText(MouseEvent evento) {
        int indice = indiceNodoEn(evento.getX());
        if (indice < 0) {
            return null;
        }
        PerfilVisualHelper.Hito hito = hitos.get(indice);
        return hito.anio() + " · " + hito.titulo() + " (" + hito.detalle() + ")";
    }

    private int indiceNodoEn(int x) {
        int cantidad = hitos.size();
        if (cantidad == 0 || getWidth() <= 2 * MARGEN) {
            return -1;
        }
        int anchoUtil = getWidth() - 2 * MARGEN;
        for (int i = 0; i < cantidad; i++) {
            int nodoX = xDeNodo(i, cantidad, anchoUtil);
            if (Math.abs(nodoX - x) <= TOLERANCIA) {
                return i;
            }
        }
        return -1;
    }

    private static int xDeNodo(int indice, int cantidad, int anchoUtil) {
        return MARGEN + (cantidad == 1 ? anchoUtil / 2 : anchoUtil * indice / (cantidad - 1));
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int ancho = getWidth();
        int y = getHeight() / 2;

        g2.setColor(TemaFluent.BORDE_SUBTIL);
        g2.drawLine(MARGEN, y, Math.max(MARGEN, ancho - MARGEN), y);

        if (hitos.isEmpty()) {
            g2.setColor(TemaFluent.TEXTO_SECUNDARIO);
            g2.setFont(TemaFluent.fuenteCuerpo(11));
            g2.drawString("Sin hitos registrados", MARGEN, y - 10);
            g2.dispose();
            return;
        }

        int anchoUtil = Math.max(1, ancho - 2 * MARGEN);
        int cantidad = hitos.size();
        int separacion = cantidad == 1 ? anchoUtil : anchoUtil / (cantidad - 1);
        g2.setFont(TemaFluent.fuenteCuerpo(10));

        for (int i = 0; i < cantidad; i++) {
            PerfilVisualHelper.Hito hito = hitos.get(i);
            int x = xDeNodo(i, cantidad, anchoUtil);
            g2.setColor(colorNodo(hito));
            g2.fillOval(x - RADIO_NODO, y - RADIO_NODO, RADIO_NODO * 2, RADIO_NODO * 2);
            if (separacion >= 32 || cantidad == 1) {
                g2.setColor(TemaFluent.TEXTO_SECUNDARIO);
                String anio = String.valueOf(hito.anio());
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString(anio, x - fm.stringWidth(anio) / 2, y + 20);
            }
        }
        g2.dispose();
    }

    private static Color colorNodo(PerfilVisualHelper.Hito hito) {
        return switch (hito.tipo()) {
            case NACIMIENTO -> TemaFluent.ACENTO;
            case APORTE -> TemaFluent.ACENTO_HOVER;
            case DEFUNCION -> TemaFluent.TEXTO_SECUNDARIO;
        };
    }
}
