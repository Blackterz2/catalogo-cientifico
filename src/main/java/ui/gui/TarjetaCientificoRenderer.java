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
import java.awt.RenderingHints;
import java.time.LocalDate;

/**
 * Tarjeta de científico para la vista de lista: avatar tipográfico, nombre,
 * área, ID abreviado y píldoras con datos reales.
 */
public class TarjetaCientificoRenderer extends JPanel implements ListCellRenderer<Cientifico> {

    private final AvatarTipografico avatar = new AvatarTipografico(36, true);
    private final JLabel nombre = new JLabel();
    private final JLabel area = new JLabel();
    private final JLabel id = new JLabel();
    private final JPanel pildoras = new JPanel();

    private int indiceHover = -1;
    private boolean seleccionada;
    private boolean hover;

    public TarjetaCientificoRenderer() {
        setLayout(new BorderLayout(10, 6));
        setBorder(new EmptyBorder(10, 12, 10, 12));
        setOpaque(false);

        JPanel cabecera = new JPanel();
        cabecera.setLayout(new BoxLayout(cabecera, BoxLayout.X_AXIS));
        cabecera.setOpaque(false);
        cabecera.add(avatar);
        cabecera.add(Box.createHorizontalStrut(10));

        JPanel textos = new JPanel();
        textos.setLayout(new BoxLayout(textos, BoxLayout.Y_AXIS));
        textos.setOpaque(false);
        nombre.setFont(TemaEditorial.fuenteCuerpoNegrita(13));
        nombre.setForeground(TemaEditorial.TEXTO_PRIMARIO);
        area.setFont(TemaEditorial.fuenteCuerpo(11));
        area.setForeground(TemaEditorial.TEXTO_SECUNDARIO);
        id.setFont(TemaEditorial.fuenteCuerpo(10));
        id.setForeground(TemaEditorial.TEXTO_ATENUADO);
        textos.add(nombre);
        textos.add(area);
        textos.add(id);
        cabecera.add(textos);
        add(cabecera, BorderLayout.NORTH);

        pildoras.setLayout(new BoxLayout(pildoras, BoxLayout.X_AXIS));
        pildoras.setOpaque(false);
        add(pildoras, BorderLayout.CENTER);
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
        id.setText(PerfilVisualHelper.abreviarId(value.getId()));
        avatar.actualizar(PerfilVisualHelper.extraerIniciales(value.getNombreCompleto()),
                TemaEditorial.colorArea(value.getAreaPrincipal()));

        pildoras.removeAll();
        agregarPildora(value.getNacionalidad(), TemaEditorial.TEXTO_SECUNDARIO,
                TemaEditorial.SUPERFICIE_METADATOS);

        PerfilVisualHelper.EstadoYEdad estadoYEdad = PerfilVisualHelper.formatearEstadoYEdad(
                value.getFechaNacimiento(), value.getFechaDefuncion(), LocalDate.now());
        boolean vigente = "Vigente".equals(estadoYEdad.estado());
        agregarPildora(estadoYEdad.estado(),
                vigente ? TemaEditorial.VIGENTE : TemaEditorial.FALLECIDO,
                vigente ? TemaEditorial.VIGENTE_FONDO : TemaEditorial.FALLECIDO_FONDO);

        agregarPildora(PerfilVisualHelper.formatearCantidadAportes(value.getAportes().size()),
                TemaEditorial.TEXTO_SECUNDARIO, TemaEditorial.SUPERFICIE_SECUNDARIA);
        pildoras.add(Box.createHorizontalGlue());

        this.seleccionada = isSelected;
        this.hover = index == indiceHover;
        return this;
    }

    private void agregarPildora(String texto, Color colorTexto, Color fondo) {
        pildoras.add(new Pildora(texto, colorTexto, fondo));
        pildoras.add(Box.createHorizontalStrut(6));
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        Color fondo = seleccionada ? TemaEditorial.TARJETA_SELECCIONADA
                : hover ? TemaEditorial.SUPERFICIE_SECUNDARIA : TemaEditorial.SUPERFICIE;
        g2.setColor(fondo);
        g2.fillRoundRect(1, 1, getWidth() - 3, getHeight() - 3, 14, 14);
        g2.setColor(seleccionada ? TemaEditorial.BORDE_SELECCION : TemaEditorial.BORDE_SUBTIL);
        g2.drawRoundRect(1, 1, getWidth() - 3, getHeight() - 3, 14, 14);
        g2.dispose();
        super.paintComponent(g);
    }
}
