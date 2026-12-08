package ui.gui;

import javax.swing.JLabel;
import javax.swing.border.EmptyBorder;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

/**
 * Etiqueta con forma de píldora redondeada para metadatos y estados.
 */
public class Pildora extends JLabel {

    private final Color fondo;

    public Pildora(String texto, Color colorTexto, Color fondo) {
        super(texto);
        this.fondo = fondo;
        setForeground(colorTexto);
        setFont(TemaEditorial.fuenteCuerpoNegrita(11));
        setBorder(new EmptyBorder(3, 8, 3, 8));
        setOpaque(false);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(fondo);
        g2.fillRoundRect(0, 0, getWidth(), getHeight(), getHeight(), getHeight());
        g2.dispose();
        super.paintComponent(g);
    }
}
