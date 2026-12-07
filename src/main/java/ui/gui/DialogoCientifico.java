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
import javax.swing.border.EmptyBorder;
import java.awt.BorderLayout;
import java.awt.Frame;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;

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
    private final JTextArea campoSintesis = new JTextArea(4, 24);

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
        campoSintesis.setLineWrap(true);
        campoSintesis.setWrapStyleWord(true);
        agregarCampo(formulario, gbc, fila, "Síntesis biográfica:",
                new JScrollPane(campoSintesis));

        raiz.add(formulario, BorderLayout.CENTER);

        JButton botonGuardar = new JButton("Guardar");
        JButton botonCancelar = new JButton("Cancelar");
        botonGuardar.addActionListener(e -> guardar());
        botonCancelar.addActionListener(e -> dispose());

        JPanel botones = new JPanel();
        botones.setLayout(new BoxLayout(botones, BoxLayout.X_AXIS));
        botones.setBorder(new EmptyBorder(8, 0, 0, 0));
        botones.add(Box.createHorizontalGlue());
        botones.add(botonCancelar);
        botones.add(Box.createHorizontalStrut(8));
        botones.add(botonGuardar);
        raiz.add(botones, BorderLayout.SOUTH);
    }

    private void agregarCampo(JPanel panel, GridBagConstraints gbc, int fila, String etiqueta,
                              JComponent campo) {
        gbc.gridx = 0;
        gbc.gridy = fila;
        gbc.weightx = 0;
        gbc.fill = GridBagConstraints.NONE;
        panel.add(new JLabel(etiqueta), gbc);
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
    }

    private void guardar() {
        try {
            String nombre = campoNombre.getText().trim();
            String nacionalidad = campoNacionalidad.getText().trim();
            LocalDate nacimiento = LocalDate.parse(campoNacimiento.getText().trim());
            String textoDefuncion = campoDefuncion.getText().trim();
            LocalDate defuncion = textoDefuncion.isEmpty() ? null : LocalDate.parse(textoDefuncion);
            AreaConocimiento area = (AreaConocimiento) campoArea.getSelectedItem();
            String sintesis = campoSintesis.getText().trim();

            Cientifico cientifico = existente == null
                    ? new Cientifico(nombre, nacionalidad, nacimiento, defuncion, area, sintesis)
                    : new Cientifico(existente.getId(), nombre, nacionalidad, nacimiento, defuncion,
                            area, sintesis, existente.getAportes());

            if (existente == null) {
                service.registrar(cientifico);
            } else {
                service.actualizar(cientifico);
            }
            guardado = true;
            dispose();
        } catch (DateTimeParseException e) {
            mostrarError("Fecha inválida. Use el formato yyyy-MM-dd.");
        } catch (CatalogoException e) {
            mostrarError(e.getMessage());
        }
    }

    private void mostrarError(String mensaje) {
        JOptionPane.showMessageDialog(this, mensaje, "Error", JOptionPane.ERROR_MESSAGE);
    }
}
