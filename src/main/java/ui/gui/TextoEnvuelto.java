package ui.gui;

import javax.swing.JTextArea;
import javax.swing.text.Document;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.Insets;

/**
 * Área de texto de solo lectura que envuelve palabras y calcula su altura
 * preferida según el ancho disponible, para usarse dentro de layouts
 * verticales (BoxLayout) sin recortar el texto.
 */
public class TextoEnvuelto extends JTextArea {

    private int anchoPreferido;
    private boolean calculandoPreferido;

    public TextoEnvuelto() {
        configurar();
    }

    public TextoEnvuelto(String texto) {
        super(texto);
        configurar();
    }

    public TextoEnvuelto(Document documento) {
        super(documento);
        configurar();
    }

    private void configurar() {
        setEditable(false);
        setFocusable(false);
        setLineWrap(true);
        setWrapStyleWord(true);
        setOpaque(false);
        setBorder(null);
        setMargin(new Insets(0, 0, 0, 0));
    }

    /**
     * Fija el ancho de referencia para calcular la altura; si es menor o igual
     * a cero se deduce del contenedor padre.
     */
    public void setAnchoPreferido(int anchoPreferido) {
        int nuevo = Math.max(0, anchoPreferido);
        if (this.anchoPreferido != nuevo) {
            this.anchoPreferido = nuevo;
            revalidate();
            repaint();
        }
    }

    @Override
    public Dimension getPreferredSize() {
        int ancho = anchoParaTexto();
        if (ancho > 0 && getWidth() != ancho) {
            boolean anterior = calculandoPreferido;
            calculandoPreferido = true;
            try {
                setSize(ancho, Short.MAX_VALUE);
            } finally {
                calculandoPreferido = anterior;
            }
        }
        Dimension preferida = super.getPreferredSize();
        if (ancho > 0) {
            return new Dimension(Math.min(preferida.width, ancho), preferida.height);
        }
        return preferida;
    }

    @Override
    public void setBounds(int x, int y, int width, int height) {
        int anchoAnterior = getWidth();
        super.setBounds(x, y, width, height);
        if (!calculandoPreferido && width > 0 && width != anchoAnterior) {
            revalidate();
            repaint();
        }
    }

    private int anchoParaTexto() {
        if (anchoPreferido > 0) {
            return anchoPreferido;
        }
        if (getWidth() > 0) {
            return getWidth();
        }
        return anchoDisponible();
    }

    @Override
    public Dimension getMaximumSize() {
        Dimension preferida = getPreferredSize();
        return new Dimension(Integer.MAX_VALUE, preferida.height);
    }

    @Override
    public Dimension getMinimumSize() {
        return new Dimension(0, getPreferredSize().height);
    }

    private int anchoDisponible() {
        Container padre = getParent();
        if (padre == null) {
            return 0;
        }
        int ancho = padre.getWidth();
        if (ancho <= 0) {
            return 0;
        }
        Insets margenes = padre.getInsets();
        return Math.max(1, ancho - margenes.left - margenes.right);
    }
}
