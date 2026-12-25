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
import javax.swing.SwingWorker;
import javax.swing.border.EmptyBorder;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Desktop;
import java.awt.Dimension;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.Toolkit;
import java.awt.datatransfer.StringSelection;
import java.net.URI;
import java.time.LocalDate;
import java.util.Locale;
import java.util.function.Consumer;

/**
 * Ficha biográfica editorial del científico seleccionado: encabezado de
 * perfil, metadatos reales, síntesis, aportes y línea de tiempo.
 */
public class PanelFicha extends JPanel {

    private final Consumer<String> alEstado;

    private final AvatarTipografico avatar = new AvatarTipografico(88, false);
    private final JLabel nombre = new JLabel("Sin selección");
    private final JLabel area = new JLabel("Seleccione un científico del archivo");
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

    public PanelFicha(Consumer<String> alEstado) {
        this.alEstado = alEstado;
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setBackground(TemaEditorial.FONDO_VENTANA);
        setBorder(new EmptyBorder(0, TemaEditorial.ESPACIO_M, TemaEditorial.ESPACIO_M,
                TemaEditorial.ESPACIO_M));
        construirUi();
        setCientifico(null);
    }

    private void construirUi() {
        add(crearCabecera());
        add(Box.createVerticalStrut(TemaEditorial.ESPACIO_M));
        add(crearCuadriculaMetadatos());
        add(Box.createVerticalStrut(TemaEditorial.ESPACIO_M));
        add(crearBloqueSintesis());
        add(Box.createVerticalStrut(TemaEditorial.ESPACIO_M));
        add(crearColumnasInferiores());
    }

    private JComponent crearCabecera() {
        JPanel cabecera = new JPanel(new BorderLayout(16, 0));
        cabecera.setOpaque(false);
        cabecera.add(avatar, BorderLayout.WEST);

        JPanel datos = new JPanel();
        datos.setLayout(new BoxLayout(datos, BoxLayout.Y_AXIS));
        datos.setOpaque(false);
        nombre.setFont(TemaEditorial.fuenteTitulo(22));
        nombre.setForeground(TemaEditorial.TEXTO_PRIMARIO);
        area.setFont(TemaEditorial.fuenteCuerpo(13));
        area.setForeground(TemaEditorial.TEXTO_SECUNDARIO);

        JPanel filaId = new JPanel();
        filaId.setLayout(new BoxLayout(filaId, BoxLayout.X_AXIS));
        filaId.setOpaque(false);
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
        grilla.setAlignmentX(LEFT_ALIGNMENT);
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
        bloque.setAlignmentX(LEFT_ALIGNMENT);
        bloque.add(tituloSeccion("SÍNTESIS BIOGRÁFICA"));
        bloque.add(Box.createVerticalStrut(6));

        sintesis.setEditable(false);
        sintesis.setLineWrap(true);
        sintesis.setWrapStyleWord(true);
        sintesis.setOpaque(false);
        sintesis.setFont(TemaEditorial.fuenteCuerpo(13));
        sintesis.setForeground(TemaEditorial.TEXTO_SECUNDARIO);
        sintesis.setBorder(new EmptyBorder(10, 14, 10, 14));

        JPanel caja = new JPanel(new BorderLayout());
        caja.setBackground(TemaEditorial.SUPERFICIE);
        caja.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(TemaEditorial.BORDE_SUBTIL),
                new EmptyBorder(0, 0, 0, 0)));
        caja.add(sintesis);
        caja.setAlignmentX(LEFT_ALIGNMENT);
        bloque.add(caja);
        return bloque;
    }

    private JComponent crearColumnasInferiores() {
        JPanel inferior = new JPanel(new GridBagLayout());
        inferior.setOpaque(false);
        inferior.setAlignmentX(LEFT_ALIGNMENT);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.BOTH;
        gbc.weighty = 1;
        gbc.gridy = 0;

        JPanel bloqueAportes = new JPanel();
        bloqueAportes.setLayout(new BoxLayout(bloqueAportes, BoxLayout.Y_AXIS));
        bloqueAportes.setOpaque(false);
        bloqueAportes.add(tituloAportes);
        bloqueAportes.add(Box.createVerticalStrut(6));
        aportes.setLayout(new BoxLayout(aportes, BoxLayout.Y_AXIS));
        aportes.setOpaque(false);
        bloqueAportes.add(aportes);

        gbc.gridx = 0;
        gbc.weightx = 1;
        gbc.insets = new Insets(0, 0, 0, 12);
        inferior.add(bloqueAportes, gbc);

        JPanel bloqueTiempo = new JPanel();
        bloqueTiempo.setLayout(new BoxLayout(bloqueTiempo, BoxLayout.Y_AXIS));
        bloqueTiempo.setOpaque(false);
        bloqueTiempo.add(tituloSeccion("LÍNEA DE TIEMPO"));
        bloqueTiempo.add(Box.createVerticalStrut(6));
        JPanel cajaTiempo = new JPanel(new BorderLayout());
        cajaTiempo.setBackground(TemaEditorial.SUPERFICIE);
        cajaTiempo.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(TemaEditorial.BORDE_SUBTIL),
                new EmptyBorder(6, 6, 6, 6)));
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
            nombre.setText("Sin selección");
            area.setText("Seleccione un científico del archivo");
            idCompleto.setText(" ");
            copiarId.setEnabled(false);
            botonBiografia.setVisible(false);
            avatar.actualizar("", TemaEditorial.TEXTO_ATENUADO);
            metaNacionalidad.setTexto(" ");
            metaNacimiento.setTexto(" ");
            metaArea.setTexto(" ");
            metaEstado.setComponentes(new Pildora("Sin datos", TemaEditorial.TEXTO_ATENUADO,
                    TemaEditorial.SUPERFICIE_METADATOS));
            sintesis.setText("");
            aportes.removeAll();
            tituloAportes.setText("APORTES CIENTÍFICOS");
            lineaTiempo.setHitos(java.util.List.of());
        } else {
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
        }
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

    private static JPanel tarjetaAporte(AporteCientifico aporte) {
        JPanel tarjeta = new JPanel(new BorderLayout(10, 0));
        tarjeta.setBackground(TemaEditorial.SUPERFICIE);
        tarjeta.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(TemaEditorial.BORDE_SUBTIL),
                new EmptyBorder(8, 10, 8, 10)));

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
        etiqueta.setFont(TemaEditorial.fuenteCuerpoNegrita(11));
        etiqueta.setForeground(TemaEditorial.TEXTO_ATENUADO);
        return etiqueta;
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
            JLabel etiqueta = new JLabel(titulo.toUpperCase(Locale.ROOT));
            etiqueta.setFont(TemaEditorial.fuenteCuerpoNegrita(10));
            etiqueta.setForeground(TemaEditorial.TEXTO_ATENUADO);
            etiqueta.setAlignmentX(LEFT_ALIGNMENT);
            add(etiqueta);
            add(Box.createVerticalStrut(6));
            contenido.setLayout(new BoxLayout(contenido, BoxLayout.X_AXIS));
            contenido.setOpaque(false);
            contenido.setAlignmentX(LEFT_ALIGNMENT);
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
