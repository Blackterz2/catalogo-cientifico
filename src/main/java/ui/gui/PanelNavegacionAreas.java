package ui.gui;

import model.AreaConocimiento;

import javax.swing.Box;
import javax.swing.ButtonGroup;
import javax.swing.JPanel;
import javax.swing.JToggleButton;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.util.function.Consumer;

/**
 * Navegación lateral por área de conocimiento. Cada opción es un botón
 * alternable de 36 px de alto; la opción activa muestra la barra de acento de
 * 3 x 16 px a la izquierda.
 */
public class PanelNavegacionAreas extends JPanel {

    private final ButtonGroup grupo = new ButtonGroup();

    public PanelNavegacionAreas(Consumer<AreaConocimiento> alSeleccionar) {
        setLayout(new javax.swing.BoxLayout(this, javax.swing.BoxLayout.Y_AXIS));
        setOpaque(false);
        setBorder(new EmptyBorder(0, 12, 0, 8));
        setPreferredSize(new Dimension(TemaFluent.ANCHO_NAVEGACION, 0));
        setMinimumSize(new Dimension(TemaFluent.ANCHO_NAVEGACION, 0));
        setMaximumSize(new Dimension(TemaFluent.ANCHO_NAVEGACION, Integer.MAX_VALUE));

        BotonArea todas = crearBoton("Todas", null, alSeleccionar);
        todas.setToolTipText("Todas las áreas");
        todas.setSelected(true);
        agregar(todas);
        for (AreaConocimiento area : AreaConocimiento.values()) {
            BotonArea boton = crearBoton(TemaFluent.nombreAreaNavegacion(area), area, alSeleccionar);
            if ("Computación".equals(boton.getText())) {
                boton.setToolTipText(area.getDescripcion());
            }
            agregar(boton);
        }
        add(Box.createVerticalGlue());
    }

    private void agregar(BotonArea boton) {
        grupo.add(boton);
        add(boton);
        add(Box.createVerticalStrut(TemaFluent.ESPACIO_XS));
    }

    private BotonArea crearBoton(String texto, AreaConocimiento area,
                                 Consumer<AreaConocimiento> alSeleccionar) {
        BotonArea boton = new BotonArea(texto);
        boton.addActionListener(e -> {
            if (boton.isSelected()) {
                alSeleccionar.accept(area);
            }
        });
        return boton;
    }

    private static final class BotonArea extends JToggleButton {

        private BotonArea(String texto) {
            super(texto);
            setOpaque(false);
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setRolloverEnabled(false);
            setHorizontalAlignment(SwingConstants.LEFT);
            setBorder(new EmptyBorder(0, 12, 0, 12));
            setFont(TemaFluent.fuenteCuerpo(14));
            setForeground(TemaFluent.TEXTO_PRIMARIO);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setAlignmentX(Component.LEFT_ALIGNMENT);
            setPreferredSize(new Dimension(TemaFluent.ANCHO_NAVEGACION - 20, 36));
            setMinimumSize(new Dimension(0, 36));
            setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            if (isSelected()) {
                g2.setColor(TemaFluent.CAPA_BOTON);
                g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1,
                        TemaFluent.RADIO_CONTROL, TemaFluent.RADIO_CONTROL);
            }
            g2.setFont(getFont());
            g2.setColor(TemaFluent.TEXTO_PRIMARIO);
            java.awt.FontMetrics fm = g2.getFontMetrics();
            int y = (getHeight() - fm.getHeight()) / 2 + fm.getAscent();
            g2.drawString(getText(), getInsets().left, y);
            if (isSelected()) {
                g2.setColor(TemaFluent.ACENTO);
                int altoBarra = 16;
                int barraY = Math.max(0, (getHeight() - altoBarra) / 2);
                g2.fillRoundRect(0, barraY, 3, altoBarra, 2, 2);
            }
            g2.dispose();
        }
    }
}
