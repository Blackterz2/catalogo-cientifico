package ui.gui;

import com.formdev.flatlaf.FlatClientProperties;
import exception.CatalogoException;
import model.AporteCientifico;
import model.AreaConocimiento;
import model.Cientifico;
import repository.ExportadorFicha;
import service.CatalogoService;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ButtonGroup;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JScrollPane;
import javax.swing.ScrollPaneConstants;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.JToggleButton;
import javax.swing.ListSelectionModel;
import javax.swing.SwingUtilities;
import javax.swing.SwingWorker;
import javax.swing.border.EmptyBorder;
import javax.swing.border.MatteBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.TableRowSorter;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseMotionAdapter;
import java.nio.file.Path;
import java.util.List;
import java.util.concurrent.ExecutionException;
import java.util.function.Consumer;
import java.util.function.Supplier;

/**
 * Ventana principal master-detail con dirección de arte Editorial Cálido:
 * tarjetas/tabla a la izquierda, ficha biográfica a la derecha, filtros en
 * vivo, roles y acciones según permisos.
 */
public class VentanaPrincipal extends JFrame {

    private final CatalogoService service;
    private final ExportadorFicha exportador;
    private final CatalogoViewModel modelo;
    private final AutenticadorAdmin autenticador = new AutenticadorAdmin();

    private final JTextField campoBusqueda = new JTextField();
    private final JComboBox<Object> comboArea = new JComboBox<>();
    private final JButton botonAccesoAdmin = new JButton("Acceso Admin");

    private final DefaultListModel<Cientifico> modeloTarjetas = new DefaultListModel<>();
    private final JList<Cientifico> listaTarjetas = new JList<>(modeloTarjetas);
    private final TarjetaCientificoRenderer rendererTarjetas = new TarjetaCientificoRenderer();
    private final CardLayout conmutador = new CardLayout();
    private final JPanel panelVistas = new JPanel(conmutador);
    private final JLabel contador = new JLabel();

    private final JLabel estadoConteo = new JLabel();
    private final JLabel estadoMensaje = new JLabel("[OK] Listo.");
    private final JProgressBar progreso = new JProgressBar();

    private final JButton botonCrear = new JButton("+ Nuevo Científico");
    private final JButton botonActualizar = new JButton("Editar Ficha");
    private final JButton botonEliminar = new JButton("Eliminar");
    private final JButton botonAgregarAporte = new JButton("+ Agregar Aporte");
    private final JButton botonRemoverAporte = new JButton("Eliminar Aporte");
    private final JButton botonExportar = new JButton("Exportar Ficha");
    private JPanel panelAccionesAdmin;

    private final PanelFicha panelFicha = new PanelFicha(this::estado);

    private JTable tabla;
    private JSplitPane splitPrincipal;
    private boolean actualizandoSeleccion;

    public VentanaPrincipal(CatalogoService service, ExportadorFicha exportador) {
        this.service = service;
        this.exportador = exportador;
        this.modelo = new CatalogoViewModel(service);
        this.modelo.setRol(RolUsuario.INVESTIGADOR);

        setTitle("Catálogo Biográfico Científico");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1200, 720);
        setMinimumSize(new Dimension(960, 600));
        construirUi();
        sincronizarListaTarjetas();
        modelo.seleccionarPrimero();
        sincronizarTarjetasDesdeModelo();
        sincronizarTablaDesdeModelo();
        aplicarEstadoSesion();
        actualizarDetalle();
        actualizarBotones();
        setLocationRelativeTo(null);
        SwingUtilities.invokeLater(() -> splitPrincipal.setDividerLocation(0.36));
    }

    private void construirUi() {
        JPanel raiz = new JPanel(new BorderLayout());
        raiz.setBackground(TemaEditorial.FONDO_VENTANA);
        setContentPane(raiz);

        raiz.add(crearCabecera(), BorderLayout.NORTH);
        raiz.add(crearZonaCentral(), BorderLayout.CENTER);
        raiz.add(crearBarraEstado(), BorderLayout.SOUTH);

        comboArea.addItem("Todas las áreas");
        for (AreaConocimiento area : AreaConocimiento.values()) {
            comboArea.addItem(area);
        }
        registrarListeners();
    }

    private JComponent crearCabecera() {
        JPanel cabecera = new JPanel();
        cabecera.setLayout(new BoxLayout(cabecera, BoxLayout.Y_AXIS));
        cabecera.setBackground(TemaEditorial.FONDO_VENTANA);
        cabecera.setBorder(BorderFactory.createCompoundBorder(
                new MatteBorder(0, 0, 1, 0, TemaEditorial.BORDE_SUBTIL),
                new EmptyBorder(TemaEditorial.ESPACIO_M, TemaEditorial.ESPACIO_M,
                        TemaEditorial.ESPACIO_S, TemaEditorial.ESPACIO_M)));
        cabecera.add(crearFilaMarcaYFiltros());
        cabecera.add(Box.createVerticalStrut(TemaEditorial.ESPACIO_XS));
        cabecera.add(crearFilaAcciones());
        return cabecera;
    }

    private JComponent crearFilaMarcaYFiltros() {
        JPanel fila = new JPanel(new GridBagLayout());
        fila.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.anchor = GridBagConstraints.WEST;
        gbc.gridy = 0;

        JPanel marca = new JPanel();
        marca.setLayout(new BoxLayout(marca, BoxLayout.Y_AXIS));
        marca.setOpaque(false);
        JLabel titulo = new JLabel("Catálogo Biográfico Científico");
        titulo.setFont(TemaEditorial.fuenteTitulo(20));
        titulo.setForeground(TemaEditorial.TEXTO_PRIMARIO);
        JLabel subtitulo = new JLabel("Archivo e Investigación Científica");
        subtitulo.setFont(TemaEditorial.fuenteCuerpo(11));
        subtitulo.setForeground(TemaEditorial.TEXTO_ATENUADO);
        marca.add(titulo);
        marca.add(subtitulo);

        gbc.gridx = 0;
        gbc.weightx = 0;
        gbc.fill = GridBagConstraints.NONE;
        gbc.insets = new Insets(0, 0, 0, TemaEditorial.ESPACIO_L + TemaEditorial.ESPACIO_S);
        fila.add(marca, gbc);

        campoBusqueda.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT,
                "Buscar por nombre, ID, área o aporte...");
        campoBusqueda.putClientProperty(FlatClientProperties.TEXT_FIELD_SHOW_CLEAR_BUTTON, true);
        TemaEditorial.aplicarEstilo(campoBusqueda, TemaEditorial.estiloCampoTexto());
        gbc.gridx = 1;
        gbc.weightx = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(0, 0, 0, TemaEditorial.ESPACIO_S);
        fila.add(campoBusqueda, gbc);

        gbc.weightx = 0;
        gbc.fill = GridBagConstraints.NONE;
        gbc.insets = new Insets(0, 0, 0, TemaEditorial.ESPACIO_XS);
        gbc.gridx = 2;
        fila.add(etiqueta("Área:"), gbc);
        gbc.gridx = 3;
        fila.add(comboArea, gbc);
        TemaEditorial.aplicarEstilo(botonAccesoAdmin, TemaEditorial.estiloBotonSecundario());
        botonAccesoAdmin.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        botonAccesoAdmin.setFocusPainted(false);
        gbc.gridx = 4;
        gbc.insets = new Insets(0, TemaEditorial.ESPACIO_XS, 0, 0);
        fila.add(botonAccesoAdmin, gbc);
        return fila;
    }

    private JComponent crearFilaAcciones() {
        JPanel fila = new JPanel();
        fila.setLayout(new BoxLayout(fila, BoxLayout.X_AXIS));
        fila.setOpaque(false);
        configurarBoton(botonCrear, TemaEditorial.estiloBotonPrimario());
        configurarBoton(botonActualizar, TemaEditorial.estiloBotonSecundario());
        configurarBoton(botonEliminar, TemaEditorial.estiloBotonPeligro());
        configurarBoton(botonAgregarAporte, TemaEditorial.estiloBotonSecundario());
        configurarBoton(botonRemoverAporte, TemaEditorial.estiloBotonSecundario());
        configurarBoton(botonExportar, TemaEditorial.estiloBotonSecundario());

        panelAccionesAdmin = new JPanel();
        panelAccionesAdmin.setLayout(new BoxLayout(panelAccionesAdmin, BoxLayout.X_AXIS));
        panelAccionesAdmin.setOpaque(false);
        panelAccionesAdmin.add(botonCrear);
        panelAccionesAdmin.add(Box.createHorizontalStrut(TemaEditorial.ESPACIO_XS));
        panelAccionesAdmin.add(botonActualizar);
        panelAccionesAdmin.add(Box.createHorizontalStrut(TemaEditorial.ESPACIO_XS));
        panelAccionesAdmin.add(botonEliminar);
        panelAccionesAdmin.add(Box.createHorizontalStrut(TemaEditorial.ESPACIO_XS));
        panelAccionesAdmin.add(botonAgregarAporte);
        panelAccionesAdmin.add(Box.createHorizontalStrut(TemaEditorial.ESPACIO_XS));
        panelAccionesAdmin.add(botonRemoverAporte);

        fila.add(panelAccionesAdmin);
        fila.add(Box.createHorizontalGlue());
        fila.add(botonExportar);
        return fila;
    }

    private JComponent crearZonaCentral() {
        splitPrincipal = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT,
                crearPanelIzquierdo(), crearPanelDerecho());
        splitPrincipal.setResizeWeight(0.36);
        splitPrincipal.setDividerSize(8);
        splitPrincipal.setBorder(null);
        splitPrincipal.setBackground(TemaEditorial.FONDO_VENTANA);
        return splitPrincipal;
    }

    private JComponent crearPanelIzquierdo() {
        JPanel panel = new JPanel(new BorderLayout(0, TemaEditorial.ESPACIO_XS));
        panel.setBackground(TemaEditorial.FONDO_VENTANA);
        panel.setBorder(new EmptyBorder(0, TemaEditorial.ESPACIO_M, 0, TemaEditorial.ESPACIO_XS));

        JPanel cabecera = new JPanel();
        cabecera.setLayout(new BoxLayout(cabecera, BoxLayout.X_AXIS));
        cabecera.setOpaque(false);
        contador.setFont(TemaEditorial.fuenteCuerpoNegrita(12));
        contador.setForeground(TemaEditorial.TEXTO_SECUNDARIO);
        cabecera.add(contador);
        cabecera.add(Box.createHorizontalGlue());

        JToggleButton verTarjetas = new JToggleButton("Tarjetas", true);
        JToggleButton verTabla = new JToggleButton("Tabla");
        ButtonGroup grupo = new ButtonGroup();
        grupo.add(verTarjetas);
        grupo.add(verTabla);
        TemaEditorial.aplicarEstilo(verTarjetas, TemaEditorial.estiloConmutador());
        TemaEditorial.aplicarEstilo(verTabla, TemaEditorial.estiloConmutador());
        verTarjetas.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        verTabla.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        verTarjetas.addActionListener(e -> conmutador.show(panelVistas, "tarjetas"));
        verTabla.addActionListener(e -> conmutador.show(panelVistas, "tabla"));
        cabecera.add(verTarjetas);
        cabecera.add(Box.createHorizontalStrut(4));
        cabecera.add(verTabla);
        panel.add(cabecera, BorderLayout.NORTH);

        configurarListaTarjetas();
        tabla = crearTabla();
        panelVistas.setOpaque(false);
        panelVistas.add(envolver(listaTarjetas), "tarjetas");
        panelVistas.add(envolver(tabla), "tabla");
        panel.add(panelVistas, BorderLayout.CENTER);
        return panel;
    }

    private void configurarListaTarjetas() {
        listaTarjetas.setCellRenderer(rendererTarjetas);
        listaTarjetas.setFixedCellHeight(92);
        listaTarjetas.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        listaTarjetas.setBackground(TemaEditorial.FONDO_VENTANA);
        listaTarjetas.setBorder(new EmptyBorder(4, 0, 4, 0));
        listaTarjetas.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        listaTarjetas.addListSelectionListener(e -> {
            if (e.getValueIsAdjusting() || actualizandoSeleccion) {
                return;
            }
            modelo.seleccionar(listaTarjetas.getSelectedIndex());
            sincronizarTablaDesdeModelo();
            actualizarDetalle();
            actualizarBotones();
        });
        listaTarjetas.addMouseMotionListener(new MouseMotionAdapter() {
            @Override
            public void mouseMoved(MouseEvent e) {
                int indice = listaTarjetas.locationToIndex(e.getPoint());
                if (indice != rendererTarjetas.getIndiceHover()) {
                    rendererTarjetas.setIndiceHover(indice);
                    listaTarjetas.repaint();
                }
            }
        });
        listaTarjetas.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseExited(MouseEvent e) {
                rendererTarjetas.setIndiceHover(-1);
                listaTarjetas.repaint();
            }
        });
    }

    private JTable crearTabla() {
        JTable nuevaTabla = new TablaConHover(modelo.getTableModel());
        nuevaTabla.setRowSorter(new TableRowSorter<>(modelo.getTableModel()));
        nuevaTabla.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        int[] anchos = {85, 170, 110, 120, 95, 65};
        for (int i = 0; i < anchos.length; i++) {
            nuevaTabla.getColumnModel().getColumn(i).setPreferredWidth(anchos[i]);
        }
        nuevaTabla.getSelectionModel().addListSelectionListener(e -> {
            if (e.getValueIsAdjusting() || actualizandoSeleccion) {
                return;
            }
            int filaVista = nuevaTabla.getSelectedRow();
            modelo.seleccionar(filaVista >= 0 ? nuevaTabla.convertRowIndexToModel(filaVista) : -1);
            sincronizarTarjetasDesdeModelo();
            actualizarDetalle();
            actualizarBotones();
        });
        return nuevaTabla;
    }

    private JComponent crearPanelDerecho() {
        JScrollPane scroll = new JScrollPane(panelFicha);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getViewport().setBackground(TemaEditorial.FONDO_VENTANA);
        scroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        return scroll;
    }

    private JComponent crearBarraEstado() {
        JPanel barra = new JPanel(new BorderLayout(8, 0));
        barra.setBackground(TemaEditorial.SUPERFICIE_SECUNDARIA);
        barra.setBorder(BorderFactory.createCompoundBorder(
                new MatteBorder(1, 0, 0, 0, TemaEditorial.BORDE_SUBTIL),
                new EmptyBorder(6, TemaEditorial.ESPACIO_M, 6, TemaEditorial.ESPACIO_M)));

        estadoConteo.setFont(TemaEditorial.fuenteCuerpo(11));
        estadoConteo.setForeground(TemaEditorial.TEXTO_SECUNDARIO);
        estadoMensaje.setFont(TemaEditorial.fuenteCuerpo(11));
        estadoMensaje.setForeground(TemaEditorial.TEXTO_SECUNDARIO);

        progreso.setIndeterminate(true);
        progreso.setVisible(false);
        progreso.setPreferredSize(new Dimension(120, 4));
        progreso.setBorderPainted(false);

        barra.add(estadoConteo, BorderLayout.WEST);
        barra.add(estadoMensaje, BorderLayout.CENTER);
        barra.add(progreso, BorderLayout.EAST);
        return barra;
    }

    private void registrarListeners() {
        comboArea.addActionListener(e -> {
            Object seleccion = comboArea.getSelectedItem();
            modelo.setAreaFiltro(seleccion instanceof AreaConocimiento area ? area : null);
            trasCambioDeFiltro();
        });
        campoBusqueda.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                trasCambioDeFiltro();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                trasCambioDeFiltro();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                trasCambioDeFiltro();
            }
        });
        botonCrear.addActionListener(e -> crearCientifico());
        botonActualizar.addActionListener(e -> actualizarCientifico());
        botonEliminar.addActionListener(e -> eliminarCientifico());
        botonAgregarAporte.addActionListener(e -> agregarAporte());
        botonRemoverAporte.addActionListener(e -> removerAporte());
        botonExportar.addActionListener(e -> exportarFicha());
        botonAccesoAdmin.addActionListener(e -> alternarSesion());
    }

    private void alternarSesion() {
        if (modelo.getRol() == RolUsuario.ADMINISTRADOR) {
            cerrarSesion();
            return;
        }
        if (DialogoLoginAdmin.mostrar(this, autenticador)) {
            modelo.setRol(RolUsuario.ADMINISTRADOR);
            aplicarEstadoSesion();
            actualizarBotones();
            estado("[OK] Sesión de administrador iniciada.");
        } else {
            estado("[AVISO] Acceso de administrador cancelado o denegado.");
        }
    }

    private void cerrarSesion() {
        modelo.setRol(RolUsuario.INVESTIGADOR);
        aplicarEstadoSesion();
        actualizarBotones();
        estado("[OK] Sesión cerrada. Modo consulta.");
    }

    private void aplicarEstadoSesion() {
        boolean esAdmin = modelo.getRol() == RolUsuario.ADMINISTRADOR;
        if (panelAccionesAdmin != null) {
            panelAccionesAdmin.setVisible(esAdmin);
        }
        botonAccesoAdmin.setText(esAdmin ? "Cerrar sesión" : "Acceso Admin");
        revalidate();
        repaint();
    }

    private void trasCambioDeFiltro() {
        modelo.setTextoFiltro(campoBusqueda.getText());
        sincronizarListaTarjetas();
        actualizandoSeleccion = true;
        try {
            tabla.clearSelection();
            listaTarjetas.clearSelection();
            modelo.seleccionar(-1);
        } finally {
            actualizandoSeleccion = false;
        }
        actualizarDetalle();
        actualizarBotones();
    }

    private void sincronizarListaTarjetas() {
        modeloTarjetas.clear();
        CientificoTableModel tableModel = modelo.getTableModel();
        for (int i = 0; i < tableModel.getRowCount(); i++) {
            modeloTarjetas.addElement(tableModel.getCientificoAt(i));
        }
    }

    private void sincronizarTablaDesdeModelo() {
        Cientifico seleccionado = modelo.getSeleccionado();
        actualizandoSeleccion = true;
        try {
            if (seleccionado == null) {
                tabla.clearSelection();
                return;
            }
            int indiceModelo = indiceDe(seleccionado.getId());
            if (indiceModelo >= 0) {
                int filaVista = tabla.convertRowIndexToView(indiceModelo);
                if (filaVista >= 0) {
                    tabla.setRowSelectionInterval(filaVista, filaVista);
                }
            }
        } finally {
            actualizandoSeleccion = false;
        }
    }

    private void sincronizarTarjetasDesdeModelo() {
        Cientifico seleccionado = modelo.getSeleccionado();
        actualizandoSeleccion = true;
        try {
            if (seleccionado == null) {
                listaTarjetas.clearSelection();
                return;
            }
            for (int i = 0; i < modeloTarjetas.size(); i++) {
                if (modeloTarjetas.get(i).getId().equals(seleccionado.getId())) {
                    listaTarjetas.setSelectedIndex(i);
                    return;
                }
            }
            listaTarjetas.clearSelection();
        } finally {
            actualizandoSeleccion = false;
        }
    }

    private int indiceDe(String id) {
        if (id == null) {
            return -1;
        }
        CientificoTableModel tableModel = modelo.getTableModel();
        for (int i = 0; i < tableModel.getRowCount(); i++) {
            if (tableModel.getCientificoAt(i).getId().equals(id)) {
                return i;
            }
        }
        return -1;
    }

    private void actualizarTablaYSeleccion(String idSeleccionado) {
        modelo.recargar();
        sincronizarListaTarjetas();
        actualizandoSeleccion = true;
        try {
            int indice = indiceDe(idSeleccionado);
            if (indice >= 0) {
                modelo.seleccionar(indice);
                listaTarjetas.setSelectedIndex(indice);
                int filaVista = tabla.convertRowIndexToView(indice);
                if (filaVista >= 0) {
                    tabla.setRowSelectionInterval(filaVista, filaVista);
                } else {
                    tabla.clearSelection();
                }
            } else {
                modelo.seleccionar(-1);
                listaTarjetas.clearSelection();
                tabla.clearSelection();
            }
        } finally {
            actualizandoSeleccion = false;
        }
        actualizarDetalle();
        actualizarBotones();
    }

    private void actualizarDetalle() {
        panelFicha.setCientifico(modelo.getSeleccionado());
    }

    private void actualizarBotones() {
        botonCrear.setEnabled(modelo.puedeCrear());
        botonActualizar.setEnabled(modelo.puedeActualizar());
        botonEliminar.setEnabled(modelo.puedeEliminar());
        botonAgregarAporte.setEnabled(modelo.puedeAgregarAporte());
        botonRemoverAporte.setEnabled(modelo.puedeRemoverAporte());
        botonExportar.setEnabled(modelo.puedeExportar());
        progreso.setVisible(modelo.estaOcupado());
        contador.setText(PerfilVisualHelper.formatearCantidadCientificos(modelo.visibles()));
        estadoConteo.setText("Mostrando " + modelo.visibles() + " de " + modelo.total());
    }

    private void crearCientifico() {
        if (!modelo.puedeCrear()) {
            return;
        }
        if (DialogoCientifico.mostrar(this, service, null)) {
            estado("[OK] Científico registrado.");
            actualizarTablaYSeleccion(null);
        }
    }

    private void actualizarCientifico() {
        Cientifico seleccionado = modelo.getSeleccionado();
        if (seleccionado == null || !modelo.puedeActualizar()) {
            return;
        }
        if (!confirmar("¿Actualizar a " + seleccionado.getNombreCompleto() + "?")) {
            return;
        }
        if (DialogoCientifico.mostrar(this, service, seleccionado)) {
            estado("[OK] Científico actualizado.");
            actualizarTablaYSeleccion(seleccionado.getId());
        }
    }

    private void eliminarCientifico() {
        Cientifico seleccionado = modelo.getSeleccionado();
        if (seleccionado == null || !modelo.puedeEliminar()) {
            return;
        }
        if (!confirmar("¿Eliminar a " + seleccionado.getNombreCompleto() + "?")) {
            return;
        }
        String id = seleccionado.getId();
        ejecutarEnSegundoPlano("Eliminando científico...",
                () -> {
                    service.eliminar(id);
                    return "Científico eliminado.";
                },
                mensaje -> {
                    estado("[OK] " + mensaje);
                    actualizarTablaYSeleccion(null);
                });
    }

    private void agregarAporte() {
        Cientifico seleccionado = modelo.getSeleccionado();
        if (seleccionado == null || !modelo.puedeAgregarAporte()) {
            return;
        }
        if (DialogoAporte.mostrar(this, service, seleccionado.getId())) {
            estado("[OK] Aporte agregado.");
            actualizarTablaYSeleccion(seleccionado.getId());
        }
    }

    private void removerAporte() {
        Cientifico seleccionado = modelo.getSeleccionado();
        if (seleccionado == null || !modelo.puedeRemoverAporte()) {
            return;
        }
        List<AporteCientifico> aportes = seleccionado.getAportes();
        String[] opciones = OpcionesAporte.etiquetas(aportes);
        String elegido = (String) JOptionPane.showInputDialog(this, "Aporte a remover:",
                "Remover aporte", JOptionPane.QUESTION_MESSAGE, null, opciones, opciones[0]);
        if (elegido == null) {
            return;
        }
        int indice = OpcionesAporte.indiceDe(aportes, elegido);
        if (indice < 0) {
            return;
        }
        AporteCientifico aporte = aportes.get(indice);
        if (!confirmar("¿Remover el aporte \"" + aporte.getTitulo() + "\"?")) {
            return;
        }
        String idCientifico = seleccionado.getId();
        String idAporte = aporte.getId();
        ejecutarEnSegundoPlano("Removiendo aporte...",
                () -> {
                    service.removerAporte(idCientifico, idAporte);
                    return "Aporte eliminado.";
                },
                mensaje -> {
                    estado("[OK] " + mensaje);
                    actualizarTablaYSeleccion(idCientifico);
                });
    }

    private void exportarFicha() {
        Cientifico seleccionado = modelo.getSeleccionado();
        if (seleccionado == null) {
            return;
        }
        JFileChooser selector = new JFileChooser();
        selector.setDialogTitle("Seleccione el directorio de exportación");
        selector.setFileSelectionMode(JFileChooser.DIRECTORIES_ONLY);
        if (selector.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        Path directorio = selector.getSelectedFile().toPath();
        ejecutarEnSegundoPlano("Exportando ficha...",
                () -> {
                    List<Path> generados = exportador.exportar(seleccionado, directorio);
                    return "Ficha exportada en " + generados.get(0).getParent() + ".";
                },
                mensaje -> estado("[OK] " + mensaje));
    }

    private void ejecutarEnSegundoPlano(String mensajeOcupado, Supplier<String> tarea,
                                        Consumer<String> alExito) {
        modelo.setOcupado(true);
        actualizarBotones();
        estado("[AVISO] " + mensajeOcupado);
        new SwingWorker<String, Void>() {
            @Override
            protected String doInBackground() {
                return tarea.get();
            }

            @Override
            protected void done() {
                try {
                    alExito.accept(get());
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    estado("[ERROR] Operación interrumpida.");
                } catch (ExecutionException e) {
                    Throwable causa = e.getCause();
                    String mensaje = causa instanceof CatalogoException
                            ? causa.getMessage()
                            : (causa == null ? "Error inesperado" : causa.getMessage());
                    estado("[ERROR] " + mensaje);
                } finally {
                    modelo.setOcupado(false);
                    actualizarBotones();
                }
            }
        }.execute();
    }

    private boolean confirmar(String mensaje) {
        int respuesta = JOptionPane.showConfirmDialog(this, mensaje, "Confirmar",
                JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (respuesta != JOptionPane.YES_OPTION) {
            estado("[AVISO] Operación cancelada.");
            return false;
        }
        return true;
    }

    private void estado(String mensaje) {
        estadoMensaje.setText(mensaje);
    }

    private static JLabel etiqueta(String texto) {
        JLabel etiqueta = new JLabel(texto);
        etiqueta.setFont(TemaEditorial.fuenteCuerpo(12));
        etiqueta.setForeground(TemaEditorial.TEXTO_SECUNDARIO);
        return etiqueta;
    }

    private static void configurarBoton(JButton boton, String estilo) {
        TemaEditorial.aplicarEstilo(boton, estilo);
        boton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        boton.setFocusPainted(false);
    }

    private static JScrollPane envolver(java.awt.Component componente) {
        JScrollPane scroll = new JScrollPane(componente);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getViewport().setBackground(TemaEditorial.FONDO_VENTANA);
        scroll.setBackground(TemaEditorial.FONDO_VENTANA);
        return scroll;
    }
}
