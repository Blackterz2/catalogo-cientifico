package ui.gui;

import javax.swing.JPanel;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;

/**
 * Panel raíz con el degradado de fondo del tema (de #202024 a #182848).
 */
public class PanelFondoDegradado extends JPanel {

    public PanelFondoDegradado() {
        setOpaque(true);
        setBackground(TemaFluent.FONDO_INICIO);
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
        g2.setPaint(new GradientPaint(0, 0, TemaFluent.FONDO_INICIO,
                ancho, alto, TemaFluent.FONDO_FIN));
        g2.fillRect(0, 0, ancho, alto);
        g2.dispose();
    }
}
