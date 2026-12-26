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
import javax.swing.JComponent;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPopupMenu;
import javax.swing.JProgressBar;
import javax.swing.JScrollPane;
import javax.swing.JToggleButton;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.JViewport;
import javax.swing.ListSelectionModel;
import javax.swing.ScrollPaneConstants;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.SwingWorker;
import javax.swing.border.EmptyBorder;
import javax.swing.border.MatteBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.TableRowSorter;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Rectangle;
import java.awt.Toolkit;
import java.awt.datatransfer.StringSelection;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseMotionAdapter;
import java.nio.file.Path;
import java.util.List;
import java.util.concurrent.ExecutionException;
import java.util.function.Consumer;
import java.util.function.Supplier;

/**
 * Ventana principal del catálogo con el tema Fluent oscuro: barra superior,
 * navegación por área (184 px), lista de científicos (288 px) y ficha
 * biográfica en el resto del ancho. Conserva roles, filtros y acciones.
 */
public class VentanaPrincipal extends JFrame {

    private final CatalogoService service;
    private final ExportadorFicha exportador;
    private final CatalogoViewModel modelo;
    private final AutenticadorAdmin autenticador = new AutenticadorAdmin();

    private final JTextField campoBusqueda = new JTextField();
    private final JButton botonAccesoAdmin = new JButton("Acceso admin");

    private final DefaultListModel<Cientifico> modeloTarjetas = new DefaultListModel<>();
    private final JList<Cientifico> listaTarjetas = new JList<>(modeloTarjetas);
    private final TarjetaCientificoRenderer rendererTarjetas = new TarjetaCientificoRenderer();
    private final CardLayout conmutador = new CardLayout();
    private final JPanel panelVistas = new JPanel(conmutador);
    private final JLabel contador = new JLabel();

    private final JLabel estadoConteo = new JLabel();
    private final JLabel estadoMensaje = new JLabel("[OK] Listo.");
    private final JProgressBar progreso = new JProgressBar();

    private final JButton botonCrear = new JButton("+ Nuevo científico");
    private final JButton botonActualizar = new JButton("Editar ficha");
    private final JButton botonEliminar = new JButton("Eliminar");
    private final JButton botonAgregarAporte = new JButton("+ Agregar aporte");
    private final JButton botonRemoverAporte = new JButton("Eliminar aporte");
    private final JButton botonExportar = new JButton("Exportar ficha");
    private JPanel panelAccionesAdmin;
    private JPanel filaAccionesAdmin;

    private final PanelFicha panelFicha = new PanelFicha(this::estado);

    private JTable tabla;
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
        setBackground(TemaFluent.FONDO_INICIO);
        construirUi();
        sincronizarListaTarjetas();
        modelo.seleccionarPrimero();
        sincronizarTarjetasDesdeModelo();
        sincronizarTablaDesdeModelo();
        aplicarEstadoSesion();
        actualizarDetalle();
        actualizarBotones();
        setLocationRelativeTo(null);
    }

    private void construirUi() {
        PanelFondoDegradado raiz = new PanelFondoDegradado();
        raiz.setLayout(new BorderLayout());
        setContentPane(raiz);

        raiz.add(crearCabecera(), BorderLayout.NORTH);
        raiz.add(crearZonaCentral(), BorderLayout.CENTER);
        raiz.add(crearBarraEstado(), BorderLayout.SOUTH);
        registrarListeners();
    }

    private JComponent crearCabecera() {
        JPanel cabecera = new JPanel();
        cabecera.setLayout(new BoxLayout(cabecera, BoxLayout.Y_AXIS));
        cabecera.setOpaque(false);
        cabecera.add(crearBarraSuperior());
        cabecera.add(crearFilaAccionesAdmin());
        return cabecera;
    }

    private JComponent crearBarraSuperior() {
        JPanel barra = new JPanel();
        barra.setLayout(new BoxLayout(barra, BoxLayout.X_AXIS));
        barra.setOpaque(false);
        barra.setBorder(new EmptyBorder(4, TemaFluent.ESPACIO_L, TemaFluent.ESPACIO_M,
                TemaFluent.ESPACIO_L));
        barra.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel marca = new JLabel("Catálogo");
        marca.setFont(TemaFluent.fuenteSeminegrita(18));
        marca.setForeground(TemaFluent.TEXTO_PRIMARIO);
        marca.setVerticalAlignment(SwingConstants.CENTER);
        fijarTamano(marca, 200, 32);
        barra.add(marca);
        barra.add(Box.createHorizontalStrut(TemaFluent.ESPACIO_S));

        campoBusqueda.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT,
                "Buscar científico, aporte o área");
        campoBusqueda.putClientProperty(FlatClientProperties.TEXT_FIELD_SHOW_CLEAR_BUTTON, true);
        TemaFluent.aplicarEstilo(campoBusqueda, TemaFluent.estiloCampoTexto());
        campoBusqueda.setFont(TemaFluent.fuenteCuerpo(14));
        fijarTamano(campoBusqueda, 360, 32);
        campoBusqueda.setAlignmentY(Component.CENTER_ALIGNMENT);
        barra.add(campoBusqueda);
        barra.add(Box.createHorizontalGlue());

        JToggleButton verTarjetas = new JToggleButton("Tarjetas", true);
        JToggleButton verTabla = new JToggleButton("Tabla");
        ButtonGroup grupoVistas = new ButtonGroup();
        grupoVistas.add(verTarjetas);
        grupoVistas.add(verTabla);
        configurarControlBarra(verTarjetas, TemaFluent.estiloConmutador(), 0, 32);
        configurarControlBarra(verTabla, TemaFluent.estiloConmutador(), 0, 32);
        verTarjetas.addActionListener(e -> conmutador.show(panelVistas, "tarjetas"));
        verTabla.addActionListener(e -> conmutador.show(panelVistas, "tabla"));
        barra.add(verTarjetas);
        barra.add(Box.createHorizontalStrut(TemaFluent.ESPACIO_S));
        barra.add(verTabla);
        barra.add(Box.createHorizontalStrut(TemaFluent.ESPACIO_S));

        configurarControlBarra(botonExportar, TemaFluent.estiloBotonSecundario(), 0, 32);
        barra.add(botonExportar);
        barra.add(Box.createHorizontalStrut(TemaFluent.ESPACIO_S));

        configurarControlBarra(botonAccesoAdmin, TemaFluent.estiloBotonPrimario(), 0, 32);
        barra.add(botonAccesoAdmin);
        return barra;
    }

    private JComponent crearFilaAccionesAdmin() {
        JPanel fila = new JPanel();
        fila.setLayout(new BoxLayout(fila, BoxLayout.X_AXIS));
        fila.setOpaque(false);
        fila.setBorder(new EmptyBorder(0, TemaFluent.ESPACIO_L, TemaFluent.ESPACIO_S,
                TemaFluent.ESPACIO_L));
        fila.setAlignmentX(Component.LEFT_ALIGNMENT);
        filaAccionesAdmin = fila;

        configurarBoton(botonCrear, TemaFluent.estiloBotonPrimario());
        configurarBoton(botonActualizar, TemaFluent.estiloBotonSecundario());
        configurarBoton(botonEliminar, TemaFluent.estiloBotonPeligro());
        configurarBoton(botonAgregarAporte, TemaFluent.estiloBotonSecundario());
        configurarBoton(botonRemoverAporte, TemaFluent.estiloBotonSecundario());

        panelAccionesAdmin = new JPanel();
        panelAccionesAdmin.setLayout(new BoxLayout(panelAccionesAdmin, BoxLayout.X_AXIS));
        panelAccionesAdmin.setOpaque(false);
        panelAccionesAdmin.add(botonCrear);
        panelAccionesAdmin.add(Box.createHorizontalStrut(TemaFluent.ESPACIO_XS));
        panelAccionesAdmin.add(botonActualizar);
        panelAccionesAdmin.add(Box.createHorizontalStrut(TemaFluent.ESPACIO_XS));
        panelAccionesAdmin.add(botonEliminar);
        panelAccionesAdmin.add(Box.createHorizontalStrut(TemaFluent.ESPACIO_XS));
        panelAccionesAdmin.add(botonAgregarAporte);
        panelAccionesAdmin.add(Box.createHorizontalStrut(TemaFluent.ESPACIO_XS));
        panelAccionesAdmin.add(botonRemoverAporte);

        fila.add(panelAccionesAdmin);
        fila.add(Box.createHorizontalGlue());
        return fila;
    }

    private JComponent crearZonaCentral() {
        JPanel zona = new JPanel(new BorderLayout());
        zona.setOpaque(false);
        zona.add(new PanelNavegacionAreas(this::aplicarFiltroArea), BorderLayout.WEST);

        JPanel centro = new JPanel(new BorderLayout());
        centro.setOpaque(false);
        centro.add(crearPanelLista(), BorderLayout.WEST);
        centro.add(crearPanelDerecho(), BorderLayout.CENTER);
        zona.add(centro, BorderLayout.CENTER);
        return zona;
    }

    private JComponent crearPanelLista() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setOpaque(false);
        panel.setPreferredSize(new Dimension(TemaFluent.ANCHO_LISTA, 0));
        panel.setMinimumSize(new Dimension(TemaFluent.ANCHO_LISTA, 0));
        panel.setMaximumSize(new Dimension(TemaFluent.ANCHO_LISTA, Integer.MAX_VALUE));

        JPanel cabecera = new JPanel(new BorderLayout());
        cabecera.setOpaque(false);
        cabecera.setBorder(new EmptyBorder(0, TemaFluent.ESPACIO_M, 6, TemaFluent.ESPACIO_M));
        contador.setFont(TemaFluent.fuenteCuerpo(12));
        contador.setForeground(TemaFluent.TEXTO_SECUNDARIO);
        cabecera.add(contador, BorderLayout.WEST);
        panel.add(cabecera, BorderLayout.NORTH);

        configurarListaTarjetas();
        tabla = crearTabla();
        panelVistas.setOpaque(false);
        panelVistas.setBorder(new EmptyBorder(0, TemaFluent.ESPACIO_S, 0, TemaFluent.ESPACIO_S));
        panelVistas.add(envolver(listaTarjetas), "tarjetas");
        panelVistas.add(envolver(tabla), "tabla");
        panel.add(panelVistas, BorderLayout.CENTER);
        return panel;
    }

    private void configurarListaTarjetas() {
        listaTarjetas.setCellRenderer(rendererTarjetas);
        listaTarjetas.setFixedCellHeight(TemaFluent.ALTO_TARJETA_LISTA);
        listaTarjetas.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        listaTarjetas.setOpaque(false);
        listaTarjetas.setBackground(TemaFluent.TRANSPARENTE);
        listaTarjetas.setBorder(new EmptyBorder(0, 0, 0, 0));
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
                int indice = indiceCeldaTarjeta(e.getPoint());
                if (indice != rendererTarjetas.getIndiceHover()) {
                    rendererTarjetas.setIndiceHover(indice);
                    listaTarjetas.repaint();
                }
            }
        });
        listaTarjetas.addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                mostrarMenuContextualLista(e);
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                mostrarMenuContextualLista(e);
            }

            @Override
            public void mouseExited(MouseEvent e) {
                rendererTarjetas.setIndiceHover(-1);
                listaTarjetas.repaint();
            }
        });
    }

    private int indiceCeldaTarjeta(java.awt.Point punto) {
        int indice = listaTarjetas.locationToIndex(punto);
        if (indice < 0) {
            return -1;
        }
        Rectangle limites = listaTarjetas.getCellBounds(indice, indice);
        return limites != null && limites.contains(punto) ? indice : -1;
    }

    private void mostrarMenuContextualLista(MouseEvent evento) {
        if (!evento.isPopupTrigger()) {
            return;
        }
        int indice = indiceCeldaTarjeta(evento.getPoint());
        if (indice < 0) {
            return;
        }
        if (!listaTarjetas.isSelectedIndex(indice)) {
            listaTarjetas.setSelectedIndex(indice);
            listaTarjetas.ensureIndexIsVisible(indice);
        }
        JPopupMenu menu = new JPopupMenu();
        JMenuItem copiarId = new JMenuItem("Copiar ID");
        copiarId.addActionListener(e -> copiarIdCientifico(modeloTarjetas.getElementAt(indice)));
        menu.add(copiarId);
        menu.show(listaTarjetas, evento.getX(), evento.getY());
    }

    private void copiarIdCientifico(Cientifico cientifico) {
        if (cientifico == null) {
            return;
        }
        Toolkit.getDefaultToolkit().getSystemClipboard()
                .setContents(new StringSelection(cientifico.getId()), null);
        estado("[OK] ID copiado");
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
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        scroll.getViewport().setScrollMode(JViewport.SIMPLE_SCROLL_MODE);
        scroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        return scroll;
    }

    private JComponent crearBarraEstado() {
        JPanel barra = new JPanel(new BorderLayout(8, 0));
        barra.setOpaque(false);
        barra.setBorder(BorderFactory.createCompoundBorder(
                new MatteBorder(1, 0, 0, 0, TemaFluent.BORDE_SUBTIL),
                new EmptyBorder(6, TemaFluent.ESPACIO_L, 6, TemaFluent.ESPACIO_L)));

        estadoConteo.setFont(TemaFluent.fuenteCuerpo(12));
        estadoConteo.setForeground(TemaFluent.TEXTO_SECUNDARIO);
        estadoMensaje.setFont(TemaFluent.fuenteCuerpo(12));
        estadoMensaje.setForeground(TemaFluent.TEXTO_SECUNDARIO);

        progreso.setIndeterminate(true);
        progreso.setVisible(false);
        progreso.setPreferredSize(new Dimension(120, 4));
        progreso.setBorderPainted(false);

        barra.add(estadoConteo, BorderLayout.WEST);
        barra.add(estadoMensaje, BorderLayout.CENTER);
        barra.add(progreso, BorderLayout.EAST);
        return barra;
    }

    private void aplicarFiltroArea(AreaConocimiento area) {
        modelo.setAreaFiltro(area);
        trasCambioDeFiltro();
    }

    private void registrarListeners() {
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
        if (filaAccionesAdmin != null) {
            filaAccionesAdmin.setVisible(esAdmin);
        }
        botonAccesoAdmin.setText(esAdmin ? "Cerrar sesión" : "Acceso admin");
        panelFicha.refrescarDisposicion();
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

    private static void configurarControlBarra(JComponent control, String estilo,
                                               int anchoFijo, int alto) {
        TemaFluent.aplicarEstilo(control, estilo);
        control.setFont(TemaFluent.fuenteCuerpo(14));
        if (control instanceof JButton boton) {
            boton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        } else if (control instanceof JToggleButton boton) {
            boton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        }
        Dimension preferido = control.getPreferredSize();
        int ancho = anchoFijo > 0 ? anchoFijo : preferido.width;
        int altura = Math.max(alto, preferido.height);
        fijarTamano(control, ancho, altura);
        control.setAlignmentY(Component.CENTER_ALIGNMENT);
    }

    private static void configurarBoton(JButton boton, String estilo) {
        TemaFluent.aplicarEstilo(boton, estilo);
        boton.setFont(TemaFluent.fuenteCuerpo(14));
        boton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    }

    private static void fijarTamano(JComponent componente, int ancho, int alto) {
        Dimension dimension = new Dimension(ancho, alto);
        componente.setPreferredSize(dimension);
        componente.setMinimumSize(dimension);
        componente.setMaximumSize(dimension);
    }

    private static JScrollPane envolver(Component componente) {
        JScrollPane scroll = new JScrollPane(componente);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        scroll.getViewport().setScrollMode(JViewport.SIMPLE_SCROLL_MODE);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        return scroll;
    }
}
