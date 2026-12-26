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
import javax.swing.SwingWorker;
import javax.swing.border.EmptyBorder;
import java.awt.BorderLayout;
import java.awt.Cursor;
import java.awt.Frame;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.concurrent.ExecutionException;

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
    private final JButton botonGuardar = new JButton("Guardar");
    private final JButton botonCancelar = new JButton("Cancelar");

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
        for (JTextField campo : new JTextField[]{campoTitulo, campoDescripcion, campoAnio}) {
            campo.setFont(TemaFluent.fuenteCuerpo(14));
            TemaFluent.aplicarEstilo(campo, TemaFluent.estiloCampoTexto());
        }
        campoTipo.setFont(TemaFluent.fuenteCuerpo(14));
        TemaFluent.aplicarEstilo(campoTipo, TemaFluent.estiloCampoTexto());
        botonGuardar.setFont(TemaFluent.fuenteCuerpo(14));
        botonCancelar.setFont(TemaFluent.fuenteCuerpo(14));
        TemaFluent.aplicarEstilo(botonGuardar, TemaFluent.estiloBotonPrimario());
        TemaFluent.aplicarEstilo(botonCancelar, TemaFluent.estiloBotonSecundario());
        botonGuardar.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        botonCancelar.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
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

    private void guardar() {
        final AporteCientifico aporte;
        try {
            int anio = Integer.parseInt(campoAnio.getText().trim());
            aporte = new AporteCientifico(campoTitulo.getText().trim(),
                    campoDescripcion.getText().trim(), anio,
                    (TipoAporte) campoTipo.getSelectedItem());
        } catch (NumberFormatException e) {
            mostrarError("El año debe ser un número entero.");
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
                service.agregarAporte(cientificoId, aporte);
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
