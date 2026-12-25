package ui.gui;

import exception.CatalogoException;
import model.AporteCientifico;
import model.Cientifico;
import model.UrlReferencia;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextArea;
import javax.swing.Scrollable;
import javax.swing.SwingWorker;
import javax.swing.border.EmptyBorder;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Desktop;
import java.awt.Dimension;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.Rectangle;
import java.awt.Toolkit;
import java.awt.datatransfer.StringSelection;
import java.net.URI;
import java.time.LocalDate;
import java.util.Locale;
import java.util.function.Consumer;

/**
 * Ficha biográfica editorial del científico seleccionado: encabezado de
 * perfil, metadatos reales, síntesis, aportes y línea de tiempo. Usa un
 * {@link CardLayout} para mostrar una vista vacía limpia cuando no hay
 * selección y una tarjeta blanca con padding uniforme cuando existe perfil.
 */
public class PanelFicha extends JPanel implements Scrollable {

    private static final String CARD_VACIO = "vacio";
    private static final String CARD_FICHA = "ficha";
    private static final int TAMANO_AVATAR = 80;

    private final Consumer<String> alEstado;
    private final CardLayout tarjetas = new CardLayout();
    private final JPanel vistaVacia;
    private final JPanel tarjetaFicha = new JPanel();

    private final AvatarTipografico avatar = new AvatarTipografico(TAMANO_AVATAR, false);
    private final JLabel nombre = new JLabel();
    private final JLabel area = new JLabel();
    private final JLabel idCompleto = new JLabel(" ");
    private final JButton copiarId = new JButton("Copiar ID");
    private final JButton botonBiografia = new JButton("Ver biografía completa ↗");
    private final TarjetaMeta metaNacionalidad = new TarjetaMeta("Nacionalidad");
    private final TarjetaMeta metaNacimiento = new TarjetaMeta("Nacimiento");
    private final TarjetaMeta metaEstado = new TarjetaMeta("Estado");
    private final TarjetaMeta metaArea = new TarjetaMeta("Área de Ciencia");
    private final JTextArea sintesis = new JTextArea(3, 20);
    private final JPanel aportes = new JPanel();
    private final JLabel tituloAportes = new JLabel();
    private final PanelLineaTiempo lineaTiempo = new PanelLineaTiempo();

    private Cientifico seleccionado;
    private boolean haySeleccion;

    public PanelFicha(Consumer<String> alEstado) {
        this.alEstado = alEstado;
        setLayout(tarjetas);
        setBackground(TemaEditorial.FONDO_VENTANA);
        setBorder(new EmptyBorder(TemaEditorial.ESPACIO_M, TemaEditorial.ESPACIO_M,
                TemaEditorial.ESPACIO_M, TemaEditorial.ESPACIO_M));
        vistaVacia = crearVistaVacia();
        construirTarjetaFicha();
        add(vistaVacia, CARD_VACIO);
        add(tarjetaFicha, CARD_FICHA);
        setCientifico(null);
    }

    private JPanel crearVistaVacia() {
        JPanel vacio = new JPanel(new GridBagLayout());
        vacio.setOpaque(false);
        vacio.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel mensaje = new JPanel();
        mensaje.setLayout(new BoxLayout(mensaje, BoxLayout.Y_AXIS));
        mensaje.setOpaque(false);
        JLabel titulo = new JLabel("Sin selección");
        titulo.setFont(TemaEditorial.fuenteTitulo(20));
        titulo.setForeground(TemaEditorial.TEXTO_SECUNDARIO);
        titulo.setAlignmentX(Component.CENTER_ALIGNMENT);
        JLabel detalle = new JLabel("Seleccione un científico del archivo para ver su ficha biográfica.");
        detalle.setFont(TemaEditorial.fuenteCuerpo(12));
        detalle.setForeground(TemaEditorial.TEXTO_ATENUADO);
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
        tarjetaFicha.setLayout(new BoxLayout(tarjetaFicha, BoxLayout.Y_AXIS));
        tarjetaFicha.setBackground(TemaEditorial.SUPERFICIE);
        tarjetaFicha.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(TemaEditorial.BORDE_SUBTIL),
                new EmptyBorder(TemaEditorial.ESPACIO_L, TemaEditorial.ESPACIO_L,
                        TemaEditorial.ESPACIO_L, TemaEditorial.ESPACIO_L)));
        tarjetaFicha.setAlignmentX(Component.LEFT_ALIGNMENT);

        tarjetaFicha.add(crearCabecera());
        tarjetaFicha.add(Box.createVerticalStrut(TemaEditorial.ESPACIO_M));
        tarjetaFicha.add(crearCuadriculaMetadatos());
        tarjetaFicha.add(Box.createVerticalStrut(TemaEditorial.ESPACIO_M));
        tarjetaFicha.add(crearBloqueSintesis());
        tarjetaFicha.add(Box.createVerticalStrut(TemaEditorial.ESPACIO_M));
        tarjetaFicha.add(crearColumnasInferiores());
    }

    private JComponent crearCabecera() {
        JPanel cabecera = new JPanel(new BorderLayout(16, 0));
        cabecera.setOpaque(false);
        cabecera.setAlignmentX(Component.LEFT_ALIGNMENT);
        JPanel contenedorAvatar = new JPanel(new GridBagLayout());
        contenedorAvatar.setOpaque(false);
        contenedorAvatar.setPreferredSize(new Dimension(TAMANO_AVATAR, TAMANO_AVATAR));
        contenedorAvatar.setMinimumSize(new Dimension(TAMANO_AVATAR, TAMANO_AVATAR));
        contenedorAvatar.setMaximumSize(new Dimension(TAMANO_AVATAR, TAMANO_AVATAR));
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
        nombre.setFont(TemaEditorial.fuenteTitulo(22));
        nombre.setForeground(TemaEditorial.TEXTO_PRIMARIO);
        nombre.setAlignmentX(Component.LEFT_ALIGNMENT);
        area.setFont(TemaEditorial.fuenteCuerpo(13));
        area.setForeground(TemaEditorial.TEXTO_SECUNDARIO);
        area.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel filaId = new JPanel();
        filaId.setLayout(new BoxLayout(filaId, BoxLayout.X_AXIS));
        filaId.setOpaque(false);
        filaId.setAlignmentX(Component.LEFT_ALIGNMENT);
        idCompleto.setFont(TemaEditorial.fuenteCuerpo(10));
        idCompleto.setForeground(TemaEditorial.TEXTO_ATENUADO);
        copiarId.setFont(TemaEditorial.fuenteCuerpo(10));
        copiarId.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        TemaEditorial.aplicarEstilo(copiarId, TemaEditorial.estiloBotonSecundario());
        copiarId.addActionListener(e -> copiarId());
        filaId.add(idCompleto);
        filaId.add(Box.createHorizontalStrut(8));
        filaId.add(copiarId);
        filaId.add(Box.createHorizontalGlue());

        botonBiografia.setFont(TemaEditorial.fuenteCuerpoNegrita(12));
        botonBiografia.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        botonBiografia.setFocusPainted(false);
        botonBiografia.setBorderPainted(false);
        botonBiografia.setContentAreaFilled(false);
        botonBiografia.setBorder(new EmptyBorder(2, 0, 2, 0));
        botonBiografia.setAlignmentX(Component.LEFT_ALIGNMENT);
        TemaEditorial.aplicarEstilo(botonBiografia, TemaEditorial.estiloEnlace());
        botonBiografia.setVisible(false);
        botonBiografia.addActionListener(e -> abrirBiografia());

        datos.add(nombre);
        datos.add(Box.createVerticalStrut(2));
        datos.add(area);
        datos.add(Box.createVerticalStrut(6));
        datos.add(filaId);
        datos.add(Box.createVerticalStrut(4));
        datos.add(botonBiografia);
        cabecera.add(datos, BorderLayout.CENTER);
        return cabecera;
    }

    private JComponent crearCuadriculaMetadatos() {
        JPanel grilla = new JPanel(new GridBagLayout());
        grilla.setOpaque(false);
        grilla.setAlignmentX(Component.LEFT_ALIGNMENT);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 4, 4, 4);
        gbc.fill = GridBagConstraints.BOTH;
        gbc.weightx = 1;
        gbc.weighty = 1;
        gbc.gridx = 0;
        gbc.gridy = 0;
        grilla.add(metaNacionalidad, gbc);
        gbc.gridx = 1;
        grilla.add(metaNacimiento, gbc);
        gbc.gridx = 0;
        gbc.gridy = 1;
        grilla.add(metaEstado, gbc);
        gbc.gridx = 1;
        grilla.add(metaArea, gbc);
        return grilla;
    }

    private JComponent crearBloqueSintesis() {
        JPanel bloque = new JPanel();
        bloque.setLayout(new BoxLayout(bloque, BoxLayout.Y_AXIS));
        bloque.setOpaque(false);
        bloque.setAlignmentX(Component.LEFT_ALIGNMENT);
        bloque.add(tituloSeccion("SÍNTESIS BIOGRÁFICA"));
        bloque.add(Box.createVerticalStrut(6));

        sintesis.setEditable(false);
        sintesis.setFocusable(false);
        sintesis.setLineWrap(true);
        sintesis.setWrapStyleWord(true);
        sintesis.setOpaque(false);
        sintesis.setFont(TemaEditorial.fuenteCuerpo(13));
        sintesis.setForeground(TemaEditorial.TEXTO_SECUNDARIO);
        sintesis.setBorder(new EmptyBorder(10, 14, 10, 14));

        JPanel caja = new JPanel(new BorderLayout());
        caja.setBackground(TemaEditorial.SUPERFICIE_SECUNDARIA);
        caja.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(TemaEditorial.BORDE_SUBTIL),
                new EmptyBorder(0, 0, 0, 0)));
        caja.setAlignmentX(Component.LEFT_ALIGNMENT);
        caja.add(sintesis);
        bloque.add(caja);
        return bloque;
    }

    private JComponent crearColumnasInferiores() {
        JPanel inferior = new JPanel(new GridBagLayout());
        inferior.setOpaque(false);
        inferior.setAlignmentX(Component.LEFT_ALIGNMENT);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.BOTH;
        gbc.weighty = 1;
        gbc.gridy = 0;

        JPanel bloqueAportes = new JPanel();
        bloqueAportes.setLayout(new BoxLayout(bloqueAportes, BoxLayout.Y_AXIS));
        bloqueAportes.setOpaque(false);
        bloqueAportes.setAlignmentX(Component.LEFT_ALIGNMENT);
        configurarTituloSeccion(tituloAportes);
        bloqueAportes.add(tituloAportes);
        bloqueAportes.add(Box.createVerticalStrut(6));
        aportes.setLayout(new BoxLayout(aportes, BoxLayout.Y_AXIS));
        aportes.setOpaque(false);
        aportes.setAlignmentX(Component.LEFT_ALIGNMENT);
        bloqueAportes.add(aportes);

        gbc.gridx = 0;
        gbc.weightx = 1;
        gbc.insets = new Insets(0, 0, 0, 12);
        inferior.add(bloqueAportes, gbc);

        JPanel bloqueTiempo = new JPanel();
        bloqueTiempo.setLayout(new BoxLayout(bloqueTiempo, BoxLayout.Y_AXIS));
        bloqueTiempo.setOpaque(false);
        bloqueTiempo.setAlignmentX(Component.LEFT_ALIGNMENT);
        bloqueTiempo.add(tituloSeccion("LÍNEA DE TIEMPO"));
        bloqueTiempo.add(Box.createVerticalStrut(6));
        JPanel cajaTiempo = new JPanel(new BorderLayout());
        cajaTiempo.setBackground(TemaEditorial.SUPERFICIE_SECUNDARIA);
        cajaTiempo.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(TemaEditorial.BORDE_SUBTIL),
                new EmptyBorder(6, 6, 6, 6)));
        cajaTiempo.setAlignmentX(Component.LEFT_ALIGNMENT);
        cajaTiempo.add(lineaTiempo);
        bloqueTiempo.add(cajaTiempo);

        gbc.gridx = 1;
        gbc.insets = new Insets(0, 0, 0, 0);
        inferior.add(bloqueTiempo, gbc);
        return inferior;
    }

    public void setCientifico(Cientifico cientifico) {
        this.seleccionado = cientifico;
        if (cientifico == null) {
            haySeleccion = false;
            botonBiografia.setVisible(false);
            copiarId.setEnabled(false);
            tarjetas.show(this, CARD_VACIO);
            revalidate();
            repaint();
            return;
        }
        haySeleccion = true;
        nombre.setText(cientifico.getNombreCompleto());
        area.setText(cientifico.getAreaPrincipal().getDescripcion());
        idCompleto.setText(cientifico.getId());
        copiarId.setEnabled(true);
        botonBiografia.setVisible(UrlReferencia.esValida(cientifico.getUrlReferencia()));
        avatar.actualizar(PerfilVisualHelper.extraerIniciales(cientifico.getNombreCompleto()),
                TemaEditorial.colorArea(cientifico.getAreaPrincipal()));

        PerfilVisualHelper.EstadoYEdad estadoYEdad = PerfilVisualHelper.formatearEstadoYEdad(
                cientifico.getFechaNacimiento(), cientifico.getFechaDefuncion(), LocalDate.now());
        boolean vigente = cientifico.getFechaDefuncion() == null;
        metaNacionalidad.setTexto(cientifico.getNacionalidad());
        metaNacimiento.setTexto(cientifico.getFechaNacimiento() + " · "
                + estadoYEdad.edad() + " años");
        metaArea.setTexto(cientifico.getAreaPrincipal().getDescripcion());
        if (vigente) {
            metaEstado.setComponentes(new Pildora("Vigente", TemaEditorial.VIGENTE,
                    TemaEditorial.VIGENTE_FONDO));
        } else {
            metaEstado.setComponentes(new Pildora("Fallecido", TemaEditorial.FALLECIDO,
                            TemaEditorial.FALLECIDO_FONDO),
                    valor(cientifico.getFechaDefuncion().toString()));
        }

        sintesis.setText(cientifico.getSintesisBiografica());
        aportes.removeAll();
        tituloAportes.setText("APORTES CIENTÍFICOS (" + cientifico.getAportes().size() + ")");
        for (AporteCientifico aporte : cientifico.getAportes()) {
            aportes.add(tarjetaAporte(aporte));
            aportes.add(Box.createVerticalStrut(6));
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

    private void copiarId() {
        if (seleccionado == null) {
            return;
        }
        Toolkit.getDefaultToolkit().getSystemClipboard()
                .setContents(new StringSelection(seleccionado.getId()), null);
        alEstado.accept("[OK] ID copiado");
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
        int base = orientation == javax.swing.SwingConstants.VERTICAL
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
        JPanel tarjeta = new JPanel(new BorderLayout(10, 0));
        tarjeta.setBackground(TemaEditorial.SUPERFICIE_SECUNDARIA);
        tarjeta.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(TemaEditorial.BORDE_SUBTIL),
                new EmptyBorder(8, 10, 8, 10)));
        tarjeta.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel barra = new JPanel();
        barra.setPreferredSize(new Dimension(4, 10));
        barra.setBackground(TemaEditorial.colorTipoAporte(aporte.getTipo()));
        tarjeta.add(barra, BorderLayout.WEST);

        JPanel contenido = new JPanel();
        contenido.setLayout(new BoxLayout(contenido, BoxLayout.Y_AXIS));
        contenido.setOpaque(false);
        JLabel tipo = new JLabel(aporte.getTipo().getDescripcion().toUpperCase(Locale.ROOT));
        tipo.setFont(TemaEditorial.fuenteCuerpoNegrita(10));
        tipo.setForeground(TemaEditorial.colorTipoAporte(aporte.getTipo()));
        JLabel titulo = new JLabel(aporte.getTitulo());
        titulo.setFont(TemaEditorial.fuenteCuerpoNegrita(13));
        titulo.setForeground(TemaEditorial.TEXTO_PRIMARIO);
        JLabel anio = new JLabel(String.valueOf(aporte.getAnio()));
        anio.setFont(TemaEditorial.fuenteCuerpo(11));
        anio.setForeground(TemaEditorial.TEXTO_ATENUADO);
        contenido.add(tipo);
        contenido.add(titulo);
        contenido.add(anio);
        tarjeta.add(contenido, BorderLayout.CENTER);
        return tarjeta;
    }

    private static JLabel tituloSeccion(String texto) {
        JLabel etiqueta = new JLabel(texto);
        configurarTituloSeccion(etiqueta);
        return etiqueta;
    }

    private static void configurarTituloSeccion(JLabel etiqueta) {
        etiqueta.setFont(TemaEditorial.fuenteCuerpoNegrita(11));
        etiqueta.setForeground(TemaEditorial.TEXTO_ATENUADO);
        etiqueta.setAlignmentX(Component.LEFT_ALIGNMENT);
    }

    private static JLabel valor(String texto) {
        JLabel etiqueta = new JLabel(texto);
        etiqueta.setFont(TemaEditorial.fuenteCuerpo(12));
        etiqueta.setForeground(TemaEditorial.TEXTO_PRIMARIO);
        return etiqueta;
    }

    /**
     * Tarjeta compacta de metadatos con un título atenuado y contenido
     * intercambiable.
     */
    private static final class TarjetaMeta extends JPanel {

        private final JPanel contenido = new JPanel();

        TarjetaMeta(String titulo) {
            setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
            setBackground(TemaEditorial.SUPERFICIE_SECUNDARIA);
            setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(TemaEditorial.BORDE_SUBTIL),
                    new EmptyBorder(10, 12, 10, 12)));
            setAlignmentX(Component.LEFT_ALIGNMENT);
            JLabel etiqueta = new JLabel(titulo.toUpperCase(Locale.ROOT));
            etiqueta.setFont(TemaEditorial.fuenteCuerpoNegrita(10));
            etiqueta.setForeground(TemaEditorial.TEXTO_ATENUADO);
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
                contenido.add(Box.createHorizontalStrut(4));
            }
            contenido.add(Box.createHorizontalGlue());
            contenido.revalidate();
            contenido.repaint();
        }
    }
}
