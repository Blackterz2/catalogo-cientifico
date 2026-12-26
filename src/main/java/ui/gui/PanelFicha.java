package ui.gui;

import exception.CatalogoException;
import model.AporteCientifico;
import model.Cientifico;
import model.UrlReferencia;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextArea;
import javax.swing.Scrollable;
import javax.swing.SwingConstants;
import javax.swing.SwingWorker;
import javax.swing.border.EmptyBorder;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Desktop;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.LayoutManager;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.net.URI;
import java.time.LocalDate;
import java.util.function.Consumer;

/**
 * Ficha biográfica del científico seleccionado con el tema Fluent oscuro:
 * cabecera con avatar, tres tarjetas de datos, biografía, aportes y línea de
 * tiempo. La capa translúcida se pinta en {@link #paintComponent} sobre el
 * degradado de fondo.
 */
public class PanelFicha extends JPanel implements Scrollable {

    private static final String CARD_VACIO = "vacio";
    private static final String CARD_FICHA = "ficha";
    private static final int TAMANO_AVATAR = TemaFluent.DIAMETRO_AVATAR_FICHA;

    private final Consumer<String> alEstado;
    private final CardLayout tarjetas = new CardLayout();
    private final JPanel vistaVacia;
    private final JPanel tarjetaFicha = new JPanel();

    private final AvatarTipografico avatar = new AvatarTipografico(TAMANO_AVATAR, true);
    private final JLabel nombre = new JLabel();
    private final JLabel area = new JLabel();
    private final JButton botonBiografia = new JButton("Ver biografía completa");
    private final TarjetaMeta metaNacimiento = new TarjetaMeta("Nacimiento");
    private final TarjetaMeta metaFallecimiento = new TarjetaMeta("Fallecimiento");
    private final TarjetaMeta metaEstado = new TarjetaMeta("Estado");
    private final TextoEnvuelto sintesis = new TextoEnvuelto();
    private final JPanel aportes = new JPanel();
    private final JLabel tituloAportes = new JLabel();
    private final PanelLineaTiempo lineaTiempo = new PanelLineaTiempo();

    private Cientifico seleccionado;
    private boolean haySeleccion;

    public PanelFicha(Consumer<String> alEstado) {
        this.alEstado = alEstado;
        setLayout(tarjetas);
        setOpaque(false);
        setBorder(new EmptyBorder(TemaFluent.ESPACIO_XL, TemaFluent.ESPACIO_XXL,
                TemaFluent.ESPACIO_XL, TemaFluent.ESPACIO_XXL));
        vistaVacia = crearVistaVacia();
        construirTarjetaFicha();
        add(vistaVacia, CARD_VACIO);
        add(tarjetaFicha, CARD_FICHA);
        addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                refrescarDisposicion();
            }
        });
        setCientifico(null);
    }

    /**
     * Recalcula y repinta la ficha tras cambios de rol o de tamaño de la
     * ventana, para que las secciones conserven su altura y la ficha haga
     * scroll en lugar de comprimirse.
     */
    public void refrescarDisposicion() {
        revalidate();
        repaint();
    }

    private JPanel crearVistaVacia() {
        JPanel vacio = new JPanel(new GridBagLayout());
        vacio.setOpaque(false);
        vacio.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel mensaje = new JPanel();
        mensaje.setLayout(new BoxLayout(mensaje, BoxLayout.Y_AXIS));
        mensaje.setOpaque(false);
        JLabel titulo = new JLabel("Sin selección");
        titulo.setFont(TemaFluent.fuenteSeminegrita(20));
        titulo.setForeground(TemaFluent.TEXTO_SECUNDARIO);
        titulo.setAlignmentX(Component.CENTER_ALIGNMENT);
        JLabel detalle = new JLabel("Seleccione un científico del archivo para ver su ficha biográfica.");
        detalle.setFont(TemaFluent.fuenteCuerpo(14));
        detalle.setForeground(TemaFluent.TEXTO_ATENUADO);
        detalle.setAlignmentX(Component.CENTER_ALIGNMENT);
        mensaje.add(titulo);
        mensaje.add(Box.createVerticalStrut(6));
        mensaje.add(detalle);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.anchor = GridBagConstraints.CENTER;
        vacio.add(mensaje, gbc);
        return vacio;
    }

    private void construirTarjetaFicha() {
        tarjetaFicha.setLayout(new GridBagLayout());
        tarjetaFicha.setOpaque(false);
        tarjetaFicha.setAlignmentX(Component.LEFT_ALIGNMENT);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.weightx = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.NORTHWEST;

        int fila = 0;
        gbc.gridy = fila++;
        gbc.insets = new Insets(0, 0, TemaFluent.ESPACIO_L, 0);
        tarjetaFicha.add(crearCabecera(), gbc);

        gbc.gridy = fila++;
        tarjetaFicha.add(crearFilaMetadatos(), gbc);

        gbc.gridy = fila++;
        tarjetaFicha.add(crearBloqueSintesis(), gbc);

        gbc.gridy = fila++;
        tarjetaFicha.add(crearBloqueAportes(), gbc);

        gbc.gridy = fila;
        gbc.insets = new Insets(0, 0, 0, 0);
        tarjetaFicha.add(crearBloqueLineaTiempo(), gbc);
    }

    private JComponent crearCabecera() {
        JPanel cabecera = new JPanel(new BorderLayout(16, 0));
        cabecera.setOpaque(false);
        cabecera.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel contenedorAvatar = new JPanel(new GridBagLayout());
        contenedorAvatar.setOpaque(false);
        Dimension dimAvatar = new Dimension(TAMANO_AVATAR, TAMANO_AVATAR);
        contenedorAvatar.setPreferredSize(dimAvatar);
        contenedorAvatar.setMinimumSize(dimAvatar);
        contenedorAvatar.setMaximumSize(dimAvatar);
        contenedorAvatar.setAlignmentX(Component.LEFT_ALIGNMENT);
        GridBagConstraints gbcAvatar = new GridBagConstraints();
        gbcAvatar.anchor = GridBagConstraints.NORTHWEST;
        gbcAvatar.weightx = 1;
        gbcAvatar.weighty = 1;
        contenedorAvatar.add(avatar, gbcAvatar);
        cabecera.add(contenedorAvatar, BorderLayout.WEST);

        JPanel datos = new JPanel();
        datos.setLayout(new BoxLayout(datos, BoxLayout.Y_AXIS));
        datos.setOpaque(false);
        datos.setAlignmentX(Component.LEFT_ALIGNMENT);

        nombre.setFont(TemaFluent.fuenteSeminegrita(28));
        nombre.setForeground(TemaFluent.TEXTO_PRIMARIO);
        nombre.setAlignmentX(Component.LEFT_ALIGNMENT);
        area.setFont(TemaFluent.fuenteCuerpo(14));
        area.setForeground(TemaFluent.TEXTO_SECUNDARIO);
        area.setAlignmentX(Component.LEFT_ALIGNMENT);

        botonBiografia.setFont(TemaFluent.fuenteCuerpo(14));
        botonBiografia.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        TemaFluent.aplicarEstilo(botonBiografia, TemaFluent.estiloBotonSecundario());
        botonBiografia.setAlignmentX(Component.LEFT_ALIGNMENT);
        Dimension tamBoton = botonBiografia.getPreferredSize();
        botonBiografia.setPreferredSize(new Dimension(tamBoton.width, 32));
        botonBiografia.setMaximumSize(new Dimension(tamBoton.width, 32));
        botonBiografia.setVisible(false);
        botonBiografia.addActionListener(e -> abrirBiografia());

        datos.add(nombre);
        datos.add(Box.createVerticalStrut(4));
        datos.add(area);
        datos.add(Box.createVerticalStrut(8));
        datos.add(botonBiografia);
        cabecera.add(datos, BorderLayout.CENTER);
        return cabecera;
    }

    private JComponent crearFilaMetadatos() {
        JPanel grilla = new JPanel(new GridBagLayout());
        grilla.setOpaque(false);
        grilla.setAlignmentX(Component.LEFT_ALIGNMENT);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridy = 0;
        gbc.fill = GridBagConstraints.BOTH;
        gbc.weightx = 1;
        gbc.weighty = 0;

        gbc.gridx = 0;
        gbc.insets = new Insets(0, 0, 0, TemaFluent.ESPACIO_S);
        grilla.add(metaNacimiento, gbc);
        gbc.gridx = 1;
        grilla.add(metaFallecimiento, gbc);
        gbc.gridx = 2;
        gbc.insets = new Insets(0, 0, 0, 0);
        grilla.add(metaEstado, gbc);
        return grilla;
    }

    private JComponent crearBloqueSintesis() {
        JPanel bloque = new JPanel(new BorderLayout(0, TemaFluent.ESPACIO_S));
        bloque.setOpaque(false);
        bloque.setAlignmentX(Component.LEFT_ALIGNMENT);
        bloque.add(tituloSeccion("Biografía"), BorderLayout.NORTH);

        sintesis.setFont(TemaFluent.fuenteCuerpo(14));
        sintesis.setForeground(TemaFluent.TEXTO_BIOGRAFIA);
        sintesis.setAlignmentX(Component.LEFT_ALIGNMENT);
        bloque.add(sintesis, BorderLayout.CENTER);
        return bloque;
    }

    private JComponent crearBloqueAportes() {
        JPanel bloque = new JPanel(new BorderLayout(0, TemaFluent.ESPACIO_S));
        bloque.setOpaque(false);
        bloque.setAlignmentX(Component.LEFT_ALIGNMENT);
        configurarTituloSeccion(tituloAportes);
        bloque.add(tituloAportes, BorderLayout.NORTH);

        aportes.setLayout(new BoxLayout(aportes, BoxLayout.Y_AXIS));
        aportes.setOpaque(false);
        aportes.setAlignmentX(Component.LEFT_ALIGNMENT);
        bloque.add(aportes, BorderLayout.CENTER);
        return bloque;
    }

    private JComponent crearBloqueLineaTiempo() {
        JPanel bloque = new JPanel(new BorderLayout(0, TemaFluent.ESPACIO_S));
        bloque.setOpaque(false);
        bloque.setAlignmentX(Component.LEFT_ALIGNMENT);
        bloque.add(tituloSeccion("Línea de tiempo"), BorderLayout.NORTH);

        PanelTranslucido caja = new PanelTranslucido(new BorderLayout(),
                TemaFluent.CAPA_TARJETA, TemaFluent.BORDE_SUBTIL, TemaFluent.RADIO_TARJETA);
        caja.setBorder(new EmptyBorder(10, 16, 10, 16));
        caja.add(lineaTiempo, BorderLayout.CENTER);
        bloque.add(caja, BorderLayout.CENTER);
        return bloque;
    }

    public void setCientifico(Cientifico cientifico) {
        this.seleccionado = cientifico;
        if (cientifico == null) {
            haySeleccion = false;
            botonBiografia.setVisible(false);
            tarjetas.show(this, CARD_VACIO);
            revalidate();
            repaint();
            return;
        }
        haySeleccion = true;
        nombre.setText(cientifico.getNombreCompleto());
        area.setText(cientifico.getAreaPrincipal().getDescripcion()
                + " · " + cientifico.getNacionalidad());
        botonBiografia.setVisible(UrlReferencia.esValida(cientifico.getUrlReferencia()));
        avatar.actualizar(PerfilVisualHelper.extraerIniciales(cientifico.getNombreCompleto()),
                TemaFluent.AVATAR);

        PerfilVisualHelper.EstadoYEdad estadoYEdad = PerfilVisualHelper.formatearEstadoYEdad(
                cientifico.getFechaNacimiento(), cientifico.getFechaDefuncion(), LocalDate.now());
        boolean vigente = cientifico.getFechaDefuncion() == null;
        metaNacimiento.setTexto(cientifico.getFechaNacimiento().toString());
        if (vigente) {
            metaFallecimiento.setTexto("—");
            metaEstado.setComponentes(new Pildora("Vigente", TemaFluent.VIGENTE,
                            TemaFluent.VIGENTE_FONDO),
                    valor(estadoYEdad.edad() + " años"));
        } else {
            metaFallecimiento.setTexto(cientifico.getFechaDefuncion().toString());
            metaEstado.setComponentes(new Pildora("Fallecido", TemaFluent.FALLECIDO,
                            TemaFluent.FALLECIDO_FONDO),
                    valor(estadoYEdad.edad() + " años"));
        }

        sintesis.setText(cientifico.getSintesisBiografica());
        aportes.removeAll();
        tituloAportes.setText("Aportes científicos (" + cientifico.getAportes().size() + ")");
        for (AporteCientifico aporte : cientifico.getAportes()) {
            aportes.add(tarjetaAporte(aporte));
            aportes.add(Box.createVerticalStrut(TemaFluent.ESPACIO_XS));
        }
        lineaTiempo.setHitos(PerfilVisualHelper.construirHitosCronologicos(cientifico));
        tarjetas.show(this, CARD_FICHA);
        revalidate();
        repaint();
    }

    private void abrirBiografia() {
        Cientifico cientifico = seleccionado;
        if (cientifico == null) {
            return;
        }
        final String url;
        try {
            url = UrlReferencia.normalizarYValidar(cientifico.getUrlReferencia());
        } catch (CatalogoException e) {
            alEstado.accept("[AVISO] Enlace de referencia inválido.");
            return;
        }
        if (url == null) {
            return;
        }
        new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() throws Exception {
                if (Desktop.isDesktopSupported()
                        && Desktop.getDesktop().isSupported(Desktop.Action.BROWSE)) {
                    Desktop.getDesktop().browse(new URI(url));
                } else {
                    throw new UnsupportedOperationException("Navegador no disponible");
                }
                return null;
            }

            @Override
            protected void done() {
                try {
                    get();
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    alEstado.accept("[AVISO] Apertura del navegador interrumpida.");
                } catch (Exception e) {
                    alEstado.accept("[AVISO] No se pudo abrir el navegador en este entorno.");
                }
            }
        }.execute();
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
        g2.setColor(TemaFluent.CAPA_FICHA);
        g2.fillRoundRect(0, 0, ancho, alto, TemaFluent.RADIO_TARJETA, TemaFluent.RADIO_TARJETA);
        g2.setColor(TemaFluent.BORDE_SUBTIL);
        g2.drawRoundRect(0, 0, ancho - 1, alto - 1, TemaFluent.RADIO_TARJETA, TemaFluent.RADIO_TARJETA);
        g2.dispose();
    }

    @Override
    public Dimension getPreferredScrollableViewportSize() {
        return getPreferredSize();
    }

    @Override
    public int getScrollableUnitIncrement(Rectangle visibleRect, int orientation, int direction) {
        return 16;
    }

    @Override
    public int getScrollableBlockIncrement(Rectangle visibleRect, int orientation, int direction) {
        int base = orientation == SwingConstants.VERTICAL
                ? visibleRect.height : visibleRect.width;
        return Math.max(32, base - 32);
    }

    @Override
    public boolean getScrollableTracksViewportWidth() {
        return true;
    }

    @Override
    public boolean getScrollableTracksViewportHeight() {
        return !haySeleccion;
    }

    private static JPanel tarjetaAporte(AporteCientifico aporte) {
        PanelTranslucido tarjeta = new PanelTranslucido(new BorderLayout(16, 0),
                TemaFluent.CAPA_TARJETA, TemaFluent.BORDE_SUBTIL, TemaFluent.RADIO_TARJETA);
        tarjeta.setBorder(new EmptyBorder(10, 16, 10, 16));
        tarjeta.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel anio = new JLabel(String.valueOf(aporte.getAnio()));
        anio.setFont(TemaFluent.fuenteCuerpoNegrita(14));
        anio.setForeground(TemaFluent.ACENTO);
        anio.setPreferredSize(new Dimension(40, 18));
        anio.setVerticalAlignment(SwingConstants.TOP);
        tarjeta.add(anio, BorderLayout.WEST);

        JPanel centro = new JPanel();
        centro.setLayout(new BoxLayout(centro, BoxLayout.Y_AXIS));
        centro.setOpaque(false);
        JLabel titulo = new JLabel(aporte.getTitulo());
        titulo.setFont(TemaFluent.fuenteCuerpo(14));
        titulo.setForeground(TemaFluent.TEXTO_PRIMARIO);
        titulo.setAlignmentX(Component.LEFT_ALIGNMENT);
        TextoEnvuelto descripcion = new TextoEnvuelto(aporte.getDescripcion());
        descripcion.setFont(TemaFluent.fuenteCuerpo(12));
        descripcion.setForeground(TemaFluent.TEXTO_SECUNDARIO);
        descripcion.setAlignmentX(Component.LEFT_ALIGNMENT);
        centro.add(titulo);
        centro.add(Box.createVerticalStrut(2));
        centro.add(descripcion);
        tarjeta.add(centro, BorderLayout.CENTER);

        JLabel tipo = new JLabel(aporte.getTipo().getDescripcion());
        tipo.setFont(TemaFluent.fuenteCuerpo(12));
        tipo.setForeground(TemaFluent.TEXTO_SECUNDARIO);
        tipo.setVerticalAlignment(SwingConstants.TOP);
        tarjeta.add(tipo, BorderLayout.EAST);
        return tarjeta;
    }

    private static JLabel tituloSeccion(String texto) {
        JLabel etiqueta = new JLabel(texto);
        configurarTituloSeccion(etiqueta);
        return etiqueta;
    }

    private static void configurarTituloSeccion(JLabel etiqueta) {
        etiqueta.setFont(TemaFluent.fuenteSeminegrita(16));
        etiqueta.setForeground(TemaFluent.TEXTO_PRIMARIO);
        etiqueta.setAlignmentX(Component.LEFT_ALIGNMENT);
    }

    private static JLabel valor(String texto) {
        JLabel etiqueta = new JLabel(texto);
        etiqueta.setFont(TemaFluent.fuenteCuerpo(14));
        etiqueta.setForeground(TemaFluent.TEXTO_PRIMARIO);
        return etiqueta;
    }

    /**
     * Tarjeta compacta de metadatos con título secundario y contenido
     * intercambiable.
     */
    private static final class TarjetaMeta extends PanelTranslucido {

        private final JPanel contenido = new JPanel();

        TarjetaMeta(String titulo) {
            super((LayoutManager) null, TemaFluent.CAPA_TARJETA,
                    TemaFluent.BORDE_SUBTIL, TemaFluent.RADIO_TARJETA);
            setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
            setBorder(new EmptyBorder(12, 16, 12, 16));
            setAlignmentX(Component.LEFT_ALIGNMENT);

            JLabel etiqueta = new JLabel(titulo);
            etiqueta.setFont(TemaFluent.fuenteCuerpo(12));
            etiqueta.setForeground(TemaFluent.TEXTO_SECUNDARIO);
            etiqueta.setAlignmentX(Component.LEFT_ALIGNMENT);
            add(etiqueta);
            add(Box.createVerticalStrut(6));

            contenido.setLayout(new BoxLayout(contenido, BoxLayout.X_AXIS));
            contenido.setOpaque(false);
            contenido.setAlignmentX(Component.LEFT_ALIGNMENT);
            add(contenido);
        }

        void setTexto(String texto) {
            contenido.removeAll();
            contenido.add(valor(texto));
            contenido.add(Box.createHorizontalGlue());
            contenido.revalidate();
            contenido.repaint();
        }

        void setComponentes(JComponent... componentes) {
            contenido.removeAll();
            for (JComponent componente : componentes) {
                contenido.add(componente);
                contenido.add(Box.createHorizontalStrut(6));
            }
            contenido.add(Box.createHorizontalGlue());
            contenido.revalidate();
            contenido.repaint();
        }
    }
}
