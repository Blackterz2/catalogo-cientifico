package ui.gui;

import exception.CatalogoException;
import model.AporteCientifico;
import model.AreaConocimiento;
import model.Cientifico;
import repository.ExportadorFicha;
import service.CatalogoService;

import javax.swing.Box;
import javax.swing.BoxLayout;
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
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.JToolBar;
import javax.swing.ListSelectionModel;
import javax.swing.SwingWorker;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.TableRowSorter;
import javax.swing.border.EmptyBorder;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.nio.file.Path;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Supplier;
import java.util.concurrent.ExecutionException;

/**
 * Ventana principal master-detail: tabla de científicos, panel de detalle,
 * filtros en vivo, selector de rol y acciones según permisos.
 */
public class VentanaPrincipal extends JFrame {

    private final CatalogoService service;
    private final ExportadorFicha exportador;
    private final CatalogoViewModel modelo;

    private final JComboBox<RolUsuario> comboRol = new JComboBox<>(RolUsuario.values());
    private final JTextField campoBusqueda = new JTextField(20);
    private final JComboBox<Object> comboArea = new JComboBox<>();

    private final JLabel etiquetaNombre = new JLabel("Sin selección");
    private final JLabel etiquetaId = new JLabel(" ");
    private final JLabel etiquetaNacionalidad = new JLabel(" ");
    private final JLabel etiquetaNacimiento = new JLabel(" ");
    private final JLabel etiquetaDefuncion = new JLabel(" ");
    private final JLabel etiquetaArea = new JLabel(" ");
    private final JTextArea etiquetaSintesis = new JTextArea(4, 30);
    private final DefaultListModel<String> modeloAportes = new DefaultListModel<>();
    private final JList<String> listaAportes = new JList<>(modeloAportes);

    private final JLabel estadoConteo = new JLabel();
    private final JLabel estadoMensaje = new JLabel("[OK] Listo.");

    private final JButton botonCrear = new JButton("Nuevo");
    private final JButton botonActualizar = new JButton("Actualizar");
    private final JButton botonEliminar = new JButton("Eliminar");
    private final JButton botonAgregarAporte = new JButton("Agregar aporte");
    private final JButton botonRemoverAporte = new JButton("Remover aporte");
    private final JButton botonExportar = new JButton("Exportar ficha");

    private JTable tabla;

    public VentanaPrincipal(CatalogoService service, ExportadorFicha exportador) {
        this.service = service;
        this.exportador = exportador;
        this.modelo = new CatalogoViewModel(service);

        setTitle("Catálogo Biográfico Científico");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        construirUi();
        actualizarDetalle();
        actualizarBotones();
        pack();
        setMinimumSize(new Dimension(980, 600));
        setLocationRelativeTo(null);
    }

    private void construirUi() {
        JPanel raiz = new JPanel(new BorderLayout(8, 8));
        raiz.setBorder(new EmptyBorder(10, 10, 10, 10));
        setContentPane(raiz);

        raiz.add(crearZonaSuperior(), BorderLayout.NORTH);
        raiz.add(crearZonaCentral(), BorderLayout.CENTER);
        raiz.add(crearBarraEstado(), BorderLayout.SOUTH);

        comboArea.addItem("Todas las áreas");
        for (AreaConocimiento area : AreaConocimiento.values()) {
            comboArea.addItem(area);
        }

        comboRol.addActionListener(e -> {
            modelo.setRol((RolUsuario) comboRol.getSelectedItem());
            estado("[AVISO] Rol activo: " + comboRol.getSelectedItem() + ".");
            actualizarBotones();
        });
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
    }

    private JComponent crearZonaSuperior() {
        JPanel contenedor = new JPanel();
        contenedor.setLayout(new BoxLayout(contenedor, BoxLayout.Y_AXIS));
        contenedor.add(crearBarraFiltros());
        contenedor.add(crearToolbar());
        return contenedor;
    }

    private JComponent crearBarraFiltros() {
        JPanel filtros = new JPanel(new GridBagLayout());
        filtros.setBorder(new EmptyBorder(0, 0, 6, 0));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(2, 4, 2, 4);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.gridy = 0;

        gbc.gridx = 0;
        gbc.weightx = 0;
        gbc.fill = GridBagConstraints.NONE;
        filtros.add(new JLabel("Rol:"), gbc);
        gbc.gridx = 1;
        filtros.add(comboRol, gbc);
        gbc.gridx = 2;
        filtros.add(new JLabel("Buscar:"), gbc);
        gbc.gridx = 3;
        gbc.weightx = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        filtros.add(campoBusqueda, gbc);
        gbc.gridx = 4;
        gbc.weightx = 0;
        gbc.fill = GridBagConstraints.NONE;
        filtros.add(new JLabel("Área:"), gbc);
        gbc.gridx = 5;
        filtros.add(comboArea, gbc);

        return filtros;
    }

    private JComponent crearToolbar() {
        JToolBar barra = new JToolBar();
        barra.setFloatable(false);
        barra.setBorder(new EmptyBorder(2, 0, 2, 0));
        barra.add(botonCrear);
        barra.addSeparator();
        barra.add(botonActualizar);
        barra.add(botonEliminar);
        barra.addSeparator();
        barra.add(botonAgregarAporte);
        barra.add(botonRemoverAporte);
        barra.addSeparator();
        barra.add(botonExportar);
        return barra;
    }

    private JComponent crearZonaCentral() {
        tabla = new JTable(modelo.getTableModel());
        tabla.setRowSorter(new TableRowSorter<>(modelo.getTableModel()));
        tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabla.setFillsViewportHeight(true);
        tabla.getColumnModel().getColumn(0).setPreferredWidth(280);
        tabla.getColumnModel().getColumn(1).setPreferredWidth(180);
        tabla.getColumnModel().getColumn(2).setPreferredWidth(110);
        tabla.getColumnModel().getColumn(3).setPreferredWidth(120);
        tabla.getColumnModel().getColumn(4).setPreferredWidth(90);
        tabla.getColumnModel().getColumn(5).setPreferredWidth(60);
        tabla.getSelectionModel().addListSelectionListener(e -> {
            if (e.getValueIsAdjusting()) {
                return;
            }
            int filaVista = tabla.getSelectedRow();
            if (filaVista >= 0) {
                modelo.seleccionar(tabla.convertRowIndexToModel(filaVista));
            } else {
                modelo.seleccionar(-1);
            }
            actualizarDetalle();
            actualizarBotones();
        });

        JScrollPane scrollTabla = new JScrollPane(tabla);
        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, scrollTabla,
                crearPanelDetalle());
        split.setResizeWeight(0.62);
        split.setBorder(null);
        return split;
    }

    private JComponent crearPanelDetalle() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(new EmptyBorder(4, 10, 4, 4));

        etiquetaNombre.setFont(etiquetaNombre.getFont().deriveFont(Font.BOLD, 16f));
        panel.add(etiquetaNombre);
        panel.add(etiquetaId);
        panel.add(Box.createVerticalStrut(8));
        panel.add(etiquetaNacionalidad);
        panel.add(etiquetaNacimiento);
        panel.add(etiquetaDefuncion);
        panel.add(etiquetaArea);
        panel.add(Box.createVerticalStrut(8));
        panel.add(new JLabel("Síntesis:"));
        etiquetaSintesis.setLineWrap(true);
        etiquetaSintesis.setWrapStyleWord(true);
        etiquetaSintesis.setEditable(false);
        JScrollPane scrollSintesis = new JScrollPane(etiquetaSintesis);
        scrollSintesis.setPreferredSize(new Dimension(340, 90));
        panel.add(scrollSintesis);
        panel.add(Box.createVerticalStrut(8));
        panel.add(new JLabel("Aportes:"));
        listaAportes.setVisibleRowCount(7);
        panel.add(new JScrollPane(listaAportes));
        return panel;
    }

    private JComponent crearBarraEstado() {
        JPanel barra = new JPanel(new BorderLayout(8, 0));
        barra.setBorder(new EmptyBorder(4, 0, 0, 0));
        barra.add(estadoConteo, BorderLayout.WEST);
        barra.add(estadoMensaje, BorderLayout.CENTER);
        return barra;
    }

    private void trasCambioDeFiltro() {
        modelo.setTextoFiltro(campoBusqueda.getText());
        tabla.clearSelection();
        modelo.seleccionar(-1);
        actualizarDetalle();
        actualizarBotones();
    }

    private void actualizarTablaYSeleccion(String idSeleccionado) {
        modelo.recargar();
        if (idSeleccionado == null || !seleccionarEnTabla(idSeleccionado)) {
            tabla.clearSelection();
            modelo.seleccionar(-1);
        }
        actualizarDetalle();
        actualizarBotones();
    }

    private boolean seleccionarEnTabla(String id) {
        for (int fila = 0; fila < tabla.getRowCount(); fila++) {
            int filaModelo = tabla.convertRowIndexToModel(fila);
            if (modelo.getTableModel().getCientificoAt(filaModelo).getId().equals(id)) {
                tabla.setRowSelectionInterval(fila, fila);
                return true;
            }
        }
        return false;
    }

    private void actualizarDetalle() {
        Cientifico cientifico = modelo.getSeleccionado();
        if (cientifico == null) {
            etiquetaNombre.setText("Sin selección");
            etiquetaId.setText(" ");
            etiquetaNacionalidad.setText(" ");
            etiquetaNacimiento.setText(" ");
            etiquetaDefuncion.setText(" ");
            etiquetaArea.setText(" ");
            etiquetaSintesis.setText("");
            modeloAportes.clear();
            return;
        }
        etiquetaNombre.setText(cientifico.getNombreCompleto());
        etiquetaId.setText("ID: " + cientifico.getId());
        etiquetaNacionalidad.setText("Nacionalidad: " + cientifico.getNacionalidad());
        etiquetaNacimiento.setText("Nacimiento: " + cientifico.getFechaNacimiento());
        etiquetaDefuncion.setText("Defunción: " + (cientifico.getFechaDefuncion() == null
                ? "N/A" : cientifico.getFechaDefuncion()));
        etiquetaArea.setText("Área: " + cientifico.getAreaPrincipal());
        etiquetaSintesis.setText(cientifico.getSintesisBiografica());
        modeloAportes.clear();
        for (AporteCientifico aporte : cientifico.getAportes()) {
            modeloAportes.addElement(aporte.getTipo() + " | " + aporte.getTitulo()
                    + " (" + aporte.getAnio() + ")");
        }
    }

    private void actualizarBotones() {
        botonCrear.setEnabled(modelo.puedeCrear());
        botonActualizar.setEnabled(modelo.puedeActualizar());
        botonEliminar.setEnabled(modelo.puedeEliminar());
        botonAgregarAporte.setEnabled(modelo.puedeAgregarAporte());
        botonRemoverAporte.setEnabled(modelo.puedeRemoverAporte());
        botonExportar.setEnabled(modelo.puedeExportar());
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

    private boolean confirmar(String mensaje) {
        int respuesta = JOptionPane.showConfirmDialog(this, mensaje, "Confirmar",
                JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (respuesta != JOptionPane.YES_OPTION) {
            estado("[AVISO] Operación cancelada.");
            return false;
        }
        return true;
    }

    private void ejecutarEnSegundoPlano(String mensajeOcupado, Supplier<String> tarea,
                                        Consumer<String> alExito) {
        deshabilitarAcciones();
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
                    actualizarBotones();
                }
            }
        }.execute();
    }

    private void deshabilitarAcciones() {
        botonCrear.setEnabled(false);
        botonActualizar.setEnabled(false);
        botonEliminar.setEnabled(false);
        botonAgregarAporte.setEnabled(false);
        botonRemoverAporte.setEnabled(false);
        botonExportar.setEnabled(false);
    }

    private void estado(String mensaje) {
        estadoMensaje.setText(mensaje);
    }
}
