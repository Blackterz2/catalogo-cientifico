package ui.gui;

import javax.swing.JPanel;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.LayoutManager;
import java.awt.RenderingHints;

/**
 * Panel no opaco que pinta su capa translúcida en {@link #paintComponent},
 * pensado para superponerse al degradado de fondo sin artefactos.
 */
public class PanelTranslucido extends JPanel {

    private final Color fondo;
    private final Color borde;
    private final int radio;

    public PanelTranslucido(LayoutManager layout, Color fondo, Color borde, int radio) {
        super(layout);
        this.fondo = fondo;
        this.borde = borde;
        this.radio = radio;
        setOpaque(false);
    }

    @Override
    public Dimension getMaximumSize() {
        Dimension preferido = getPreferredSize();
        return new Dimension(Integer.MAX_VALUE, preferido.height);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        int ancho = getWidth();
        int alto = getHeight();
        if (ancho <= 0 || alto <= 0) {
            return;
        }
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        if (fondo != null) {
            g2.setColor(fondo);
            g2.fillRoundRect(0, 0, ancho - 1, alto - 1, radio, radio);
        }
        if (borde != null) {
            g2.setColor(borde);
            g2.drawRoundRect(0, 0, ancho - 1, alto - 1, radio, radio);
        }
        g2.dispose();
    }
}
