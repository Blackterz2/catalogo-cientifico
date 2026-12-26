package ui.gui;

import exception.CatalogoException;
import model.AreaConocimiento;
import model.Cientifico;
import service.CatalogoService;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.JViewport;
import javax.swing.ScrollPaneConstants;
import javax.swing.SwingWorker;
import javax.swing.border.EmptyBorder;
import java.awt.BorderLayout;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Frame;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.concurrent.ExecutionException;

/**
 * Formulario modal para registrar o actualizar un científico. Solo se cierra
 * cuando la operación de negocio termina con éxito.
 */
public class DialogoCientifico extends JDialog {

    private final CatalogoService service;
    private final Cientifico existente;

    private final JTextField campoNombre = new JTextField(24);
    private final JTextField campoNacionalidad = new JTextField(24);
    private final JTextField campoNacimiento = new JTextField(10);
    private final JTextField campoDefuncion = new JTextField(10);
    private final JComboBox<AreaConocimiento> campoArea = new JComboBox<>(AreaConocimiento.values());
    private final JTextField campoUrlReferencia = new JTextField(24);
    private final JTextArea campoSintesis = new JTextArea(4, 24);
    private final JButton botonGuardar = new JButton("Guardar");
    private final JButton botonCancelar = new JButton("Cancelar");

    private boolean guardado;

    private DialogoCientifico(Frame padre, CatalogoService service, Cientifico existente) {
        super(padre, existente == null ? "Nuevo científico" : "Actualizar científico", true);
        this.service = service;
        this.existente = existente;
        construirUi();
        if (existente != null) {
            rellenarCampos();
        }
        pack();
        setLocationRelativeTo(padre);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
    }

    public static boolean mostrar(Frame padre, CatalogoService service, Cientifico existente) {
        DialogoCientifico dialogo = new DialogoCientifico(padre, service, existente);
        dialogo.setVisible(true);
        return dialogo.guardado;
    }

    private void construirUi() {
        JPanel raiz = new JPanel(new BorderLayout(8, 8));
        raiz.setBorder(new EmptyBorder(12, 12, 12, 12));
        setContentPane(raiz);

        JPanel formulario = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(3, 3, 3, 3);
        gbc.anchor = GridBagConstraints.WEST;

        int fila = 0;
        agregarCampo(formulario, gbc, fila++, "Nombre completo:", campoNombre);
        agregarCampo(formulario, gbc, fila++, "Nacionalidad:", campoNacionalidad);
        agregarCampo(formulario, gbc, fila++, "Nacimiento (yyyy-MM-dd):", campoNacimiento);
        agregarCampo(formulario, gbc, fila++, "Defunción (opcional):", campoDefuncion);
        agregarCampo(formulario, gbc, fila++, "Área principal:", campoArea);
        agregarCampo(formulario, gbc, fila++, "Síntesis biográfica:",
                crearScrollSintesis(campoSintesis));
        agregarCampo(formulario, gbc, fila, "Enlace de referencia (Wikipedia / biografía):",
                campoUrlReferencia);

        raiz.add(formulario, BorderLayout.CENTER);

        botonGuardar.addActionListener(e -> guardar());
        botonCancelar.addActionListener(e -> dispose());

        JPanel botones = new JPanel();
        botones.setLayout(new BoxLayout(botones, BoxLayout.X_AXIS));
        botones.setBorder(new EmptyBorder(8, 0, 0, 0));
        botones.add(Box.createHorizontalGlue());
        botones.add(botonCancelar);
        botones.add(Box.createHorizontalStrut(8));
        botones.add(botonGuardar);
        botones.setOpaque(false);
        raiz.add(botones, BorderLayout.SOUTH);

        raiz.setBackground(TemaFluent.FONDO_INICIO);
        formulario.setBackground(TemaFluent.FONDO_INICIO);
        for (JTextField campo : new JTextField[]{campoNombre, campoNacionalidad,
                campoNacimiento, campoDefuncion, campoUrlReferencia}) {
            campo.setFont(TemaFluent.fuenteCuerpo(14));
            TemaFluent.aplicarEstilo(campo, TemaFluent.estiloCampoTexto());
        }
        campoArea.setFont(TemaFluent.fuenteCuerpo(14));
        TemaFluent.aplicarEstilo(campoArea, TemaFluent.estiloCampoTexto());
        campoSintesis.setFont(TemaFluent.fuenteCuerpo(14));
        campoSintesis.setForeground(TemaFluent.TEXTO_PRIMARIO);
        campoSintesis.setCaretColor(TemaFluent.TEXTO_PRIMARIO);
        botonGuardar.setFont(TemaFluent.fuenteCuerpo(14));
        botonCancelar.setFont(TemaFluent.fuenteCuerpo(14));
        TemaFluent.aplicarEstilo(botonGuardar, TemaFluent.estiloBotonPrimario());
        TemaFluent.aplicarEstilo(botonCancelar, TemaFluent.estiloBotonSecundario());
        botonGuardar.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        botonCancelar.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    }

    static JScrollPane crearScrollSintesis(JTextArea area) {
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setFont(TemaFluent.fuenteCuerpo(14));
        JScrollPane scroll = new JScrollPane(area);
        scroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        scroll.setVerticalScrollBarPolicy(ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED);
        scroll.getViewport().setScrollMode(JViewport.SIMPLE_SCROLL_MODE);
        TemaFluent.aplicarEstilo(scroll, TemaFluent.estiloScrollTexto());

        int alturaLinea = area.getFontMetrics(area.getFont()).getHeight();
        int altura = Math.max(96, area.getRows() * alturaLinea + 16);
        Dimension preferido = scroll.getPreferredSize();
        scroll.setPreferredSize(new Dimension(preferido.width, altura));
        scroll.setMinimumSize(new Dimension(preferido.width, altura));
        return scroll;
    }

    private void agregarCampo(JPanel panel, GridBagConstraints gbc, int fila, String etiqueta,
                              JComponent campo) {
        gbc.gridx = 0;
        gbc.gridy = fila;
        gbc.weightx = 0;
        gbc.fill = GridBagConstraints.NONE;
        JLabel label = new JLabel(etiqueta);
        label.setFont(TemaFluent.fuenteCuerpo(12));
        label.setForeground(TemaFluent.TEXTO_SECUNDARIO);
        panel.add(label, gbc);
        gbc.gridx = 1;
        gbc.weightx = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        panel.add(campo, gbc);
    }

    private void rellenarCampos() {
        campoNombre.setText(existente.getNombreCompleto());
        campoNacionalidad.setText(existente.getNacionalidad());
        campoNacimiento.setText(existente.getFechaNacimiento().toString());
        campoDefuncion.setText(existente.getFechaDefuncion() == null
                ? "" : existente.getFechaDefuncion().toString());
        campoArea.setSelectedItem(existente.getAreaPrincipal());
        campoSintesis.setText(existente.getSintesisBiografica());
        campoUrlReferencia.setText(existente.getUrlReferencia() == null
                ? "" : existente.getUrlReferencia());
    }

    private void guardar() {
        final Cientifico cientifico;
        try {
            String nombre = campoNombre.getText().trim();
            String nacionalidad = campoNacionalidad.getText().trim();
            LocalDate nacimiento = LocalDate.parse(campoNacimiento.getText().trim());
            String textoDefuncion = campoDefuncion.getText().trim();
            LocalDate defuncion = textoDefuncion.isEmpty() ? null : LocalDate.parse(textoDefuncion);
            AreaConocimiento area = (AreaConocimiento) campoArea.getSelectedItem();
            String sintesis = campoSintesis.getText().trim();
            String urlReferencia = campoUrlReferencia.getText().trim();

            cientifico = existente == null
                    ? new Cientifico(nombre, nacionalidad, nacimiento, defuncion, area, sintesis,
                            urlReferencia)
                    : new Cientifico(existente.getId(), nombre, nacionalidad, nacimiento, defuncion,
                            area, sintesis, existente.getAportes(), urlReferencia);
        } catch (DateTimeParseException e) {
            mostrarError("Fecha inválida. Use el formato yyyy-MM-dd.");
            return;
        } catch (CatalogoException e) {
            mostrarError(e.getMessage());
            return;
        }

        botonGuardar.setEnabled(false);
        botonCancelar.setEnabled(false);
        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
        new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() {
                if (existente == null) {
                    service.registrar(cientifico);
                } else {
                    service.actualizar(cientifico);
                }
                return null;
            }

            @Override
            protected void done() {
                setCursor(Cursor.getDefaultCursor());
                try {
                    get();
                    guardado = true;
                    dispose();
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    mostrarError("Operación interrumpida.");
                    restaurarBotones();
                } catch (ExecutionException e) {
                    Throwable causa = e.getCause();
                    mostrarError(causa instanceof CatalogoException
                            ? causa.getMessage() : "Error inesperado al guardar.");
                    restaurarBotones();
                }
            }
        }.execute();
    }

    private void restaurarBotones() {
        botonGuardar.setEnabled(true);
        botonCancelar.setEnabled(true);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
    }

    private void mostrarError(String mensaje) {
        JOptionPane.showMessageDialog(this, mensaje, "Error", JOptionPane.ERROR_MESSAGE);
    }
}
