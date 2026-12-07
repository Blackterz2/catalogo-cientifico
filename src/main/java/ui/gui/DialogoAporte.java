package ui.gui;

import exception.CatalogoException;
import model.AporteCientifico;
import model.TipoAporte;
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
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;
import java.awt.BorderLayout;
import java.awt.Frame;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;

/**
 * Formulario modal para agregar un aporte científico a un científico
 * existente.
 */
public class DialogoAporte extends JDialog {

    private final CatalogoService service;
    private final String cientificoId;

    private final JTextField campoTitulo = new JTextField(24);
    private final JTextField campoDescripcion = new JTextField(24);
    private final JTextField campoAnio = new JTextField(6);
    private final JComboBox<TipoAporte> campoTipo = new JComboBox<>(TipoAporte.values());

    private boolean guardado;

    private DialogoAporte(Frame padre, CatalogoService service, String cientificoId) {
        super(padre, "Nuevo aporte científico", true);
        this.service = service;
        this.cientificoId = cientificoId;
        construirUi();
        pack();
        setLocationRelativeTo(padre);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
    }

    public static boolean mostrar(Frame padre, CatalogoService service, String cientificoId) {
        DialogoAporte dialogo = new DialogoAporte(padre, service, cientificoId);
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
        agregarCampo(formulario, gbc, fila++, "Título:", campoTitulo);
        agregarCampo(formulario, gbc, fila++, "Descripción:", campoDescripcion);
        agregarCampo(formulario, gbc, fila++, "Año:", campoAnio);
        agregarCampo(formulario, gbc, fila, "Tipo:", campoTipo);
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

    private void guardar() {
        try {
            int anio = Integer.parseInt(campoAnio.getText().trim());
            AporteCientifico aporte = new AporteCientifico(campoTitulo.getText().trim(),
                    campoDescripcion.getText().trim(), anio,
                    (TipoAporte) campoTipo.getSelectedItem());
            service.agregarAporte(cientificoId, aporte);
            guardado = true;
            dispose();
        } catch (NumberFormatException e) {
            mostrarError("El año debe ser un número entero.");
        } catch (CatalogoException e) {
            mostrarError(e.getMessage());
        }
    }

    private void mostrarError(String mensaje) {
        JOptionPane.showMessageDialog(this, mensaje, "Error", JOptionPane.ERROR_MESSAGE);
    }
}
