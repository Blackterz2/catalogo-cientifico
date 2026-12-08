package ui.gui;

import javax.swing.JComponent;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

/**
 * Avatar tipográfico dibujado con {@link Graphics2D}: circular para tarjetas o
 * cuadrado redondeado para la ficha del perfil.
 */
public class AvatarTipografico extends JComponent {

    private String iniciales = "";
    private Color color = TemaEditorial.ACENTO;
    private final boolean circular;

    public AvatarTipografico(int diametro, boolean circular) {
        this.circular = circular;
        setPreferredSize(new Dimension(diametro, diametro));
        setMinimumSize(new Dimension(diametro, diametro));
        setMaximumSize(new Dimension(diametro, diametro));
        setOpaque(false);
    }

    public void actualizar(String iniciales, Color color) {
        this.iniciales = iniciales == null ? "" : iniciales;
        this.color = color == null ? TemaEditorial.ACENTO : color;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int ancho = getWidth();
        int alto = getHeight();
        g2.setColor(color);
        if (circular) {
            g2.fillOval(0, 0, ancho - 1, alto - 1);
        } else {
            g2.fillRoundRect(0, 0, ancho - 1, alto - 1, 20, 20);
        }

        String texto = iniciales.isEmpty() ? "?" : iniciales;
        int tamano = Math.max(10, Math.min(ancho, alto) * 2 / 5);
        g2.setFont(TemaEditorial.fuenteCuerpoNegrita(tamano));
        g2.setColor(Color.WHITE);
        FontMetrics fm = g2.getFontMetrics();
        int x = (ancho - fm.stringWidth(texto)) / 2;
        int y = (alto - fm.getHeight()) / 2 + fm.getAscent();
        g2.drawString(texto, x, y);
        g2.dispose();
    }
}
