package ui.gui;

import model.Cientifico;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.ListCellRenderer;
import javax.swing.border.EmptyBorder;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.RenderingHints;

/**
 * Tarjeta de científico para la vista de lista: avatar circular, nombre y
 * área sobre el degradado de fondo.
 */
public class TarjetaCientificoRenderer extends JPanel implements ListCellRenderer<Cientifico> {

    private final AvatarTipografico avatar =
            new AvatarTipografico(TemaFluent.DIAMETRO_AVATAR_LISTA, true);
    private final JLabel nombre = new JLabel();
    private final JLabel area = new JLabel();

    private int indiceHover = -1;
    private boolean seleccionada;
    private boolean hover;

    public TarjetaCientificoRenderer() {
        setLayout(new BorderLayout(12, 0));
        setBorder(new EmptyBorder(0, 12, 0, 12));
        setOpaque(false);

        JPanel contenedorAvatar = new JPanel(new GridBagLayout());
        contenedorAvatar.setOpaque(false);
        contenedorAvatar.add(avatar, new GridBagConstraints());
        add(contenedorAvatar, BorderLayout.WEST);

        JPanel textos = new JPanel();
        textos.setLayout(new BoxLayout(textos, BoxLayout.Y_AXIS));
        textos.setOpaque(false);
        nombre.setFont(TemaFluent.fuenteSeminegrita(14));
        nombre.setForeground(TemaFluent.TEXTO_PRIMARIO);
        nombre.setAlignmentX(Component.LEFT_ALIGNMENT);
        area.setFont(TemaFluent.fuenteCuerpo(12));
        area.setForeground(TemaFluent.TEXTO_SECUNDARIO);
        area.setAlignmentX(Component.LEFT_ALIGNMENT);
        textos.add(Box.createVerticalGlue());
        textos.add(nombre);
        textos.add(Box.createVerticalStrut(2));
        textos.add(area);
        textos.add(Box.createVerticalGlue());
        add(textos, BorderLayout.CENTER);
    }

    public void setIndiceHover(int indiceHover) {
        this.indiceHover = indiceHover;
    }

    public int getIndiceHover() {
        return indiceHover;
    }

    @Override
    public Component getListCellRendererComponent(JList<? extends Cientifico> list, Cientifico value,
                                                  int index, boolean isSelected, boolean cellHasFocus) {
        nombre.setText(value.getNombreCompleto());
        area.setText(value.getAreaPrincipal().getDescripcion());
        avatar.actualizar(PerfilVisualHelper.extraerIniciales(value.getNombreCompleto()),
                TemaFluent.AVATAR);
        this.seleccionada = isSelected;
        this.hover = index == indiceHover;
        return this;
    }

    @Override
    protected void paintComponent(Graphics g) {
        Color fondo = seleccionada ? TemaFluent.CAPA_SELECCION
                : hover ? TemaFluent.CAPA_TARJETA : null;
        if (fondo != null) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(fondo);
            g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1,
                    TemaFluent.RADIO_CONTROL, TemaFluent.RADIO_CONTROL);
            g2.dispose();
        }
        super.paintComponent(g);
    }
}
