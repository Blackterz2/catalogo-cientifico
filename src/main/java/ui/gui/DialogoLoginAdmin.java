package ui.gui;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.border.EmptyBorder;
import java.awt.BorderLayout;
import java.awt.Cursor;
import java.awt.Frame;
import java.util.Arrays;

/**
 * Diálogo modal de acceso para el modo administrador. Solo devuelve
 * {@code true} cuando la contraseña se valida con {@link AutenticadorAdmin}.
 */
public class DialogoLoginAdmin extends JDialog {

    private final AutenticadorAdmin autenticador;
    private final JPasswordField campoClave = new JPasswordField(20);
    private final JButton botonIngresar = new JButton("Ingresar");
    private final JButton botonCancelar = new JButton("Cancelar");

    private boolean autenticado;

    private DialogoLoginAdmin(Frame padre, AutenticadorAdmin autenticador) {
        super(padre, "Acceso de administrador", true);
        this.autenticador = autenticador;
        construirUi();
        pack();
        setResizable(false);
        setLocationRelativeTo(padre);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
    }

    public static boolean mostrar(Frame padre, AutenticadorAdmin autenticador) {
        DialogoLoginAdmin dialogo = new DialogoLoginAdmin(padre, autenticador);
        dialogo.setVisible(true);
        return dialogo.autenticado;
    }

    private void construirUi() {
        JPanel raiz = new JPanel(new BorderLayout(0, 12));
        raiz.setBackground(TemaFluent.FONDO_INICIO);
        raiz.setBorder(new EmptyBorder(20, 20, 16, 20));
        setContentPane(raiz);

        JPanel encabezado = new JPanel();
        encabezado.setLayout(new BoxLayout(encabezado, BoxLayout.Y_AXIS));
        encabezado.setOpaque(false);
        JLabel titulo = new JLabel("Acceso de administrador");
        titulo.setFont(TemaFluent.fuenteSeminegrita(18));
        titulo.setForeground(TemaFluent.TEXTO_PRIMARIO);
        JLabel indicacion = new JLabel("Ingrese la contraseña para habilitar las acciones de gestión.");
        indicacion.setFont(TemaFluent.fuenteCuerpo(12));
        indicacion.setForeground(TemaFluent.TEXTO_SECUNDARIO);
        encabezado.add(titulo);
        encabezado.add(Box.createVerticalStrut(4));
        encabezado.add(indicacion);
        raiz.add(encabezado, BorderLayout.NORTH);

        JPanel formulario = new JPanel();
        formulario.setLayout(new BoxLayout(formulario, BoxLayout.Y_AXIS));
        formulario.setOpaque(false);
        JLabel etiqueta = new JLabel("Contraseña:");
        etiqueta.setFont(TemaFluent.fuenteCuerpoNegrita(12));
        etiqueta.setForeground(TemaFluent.TEXTO_SECUNDARIO);
        etiqueta.setAlignmentX(LEFT_ALIGNMENT);
        campoClave.setAlignmentX(LEFT_ALIGNMENT);
        campoClave.setFont(TemaFluent.fuenteCuerpo(14));
        TemaFluent.aplicarEstilo(campoClave, TemaFluent.estiloCampoTexto());
        formulario.add(etiqueta);
        formulario.add(Box.createVerticalStrut(6));
        formulario.add(campoClave);
        raiz.add(formulario, BorderLayout.CENTER);

        botonIngresar.addActionListener(e -> intentarIngresar());
        botonCancelar.addActionListener(e -> dispose());
        TemaFluent.aplicarEstilo(botonIngresar, TemaFluent.estiloBotonPrimario());
        TemaFluent.aplicarEstilo(botonCancelar, TemaFluent.estiloBotonSecundario());
        botonIngresar.setFont(TemaFluent.fuenteCuerpo(14));
        botonCancelar.setFont(TemaFluent.fuenteCuerpo(14));
        botonIngresar.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        botonCancelar.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        JPanel botones = new JPanel();
        botones.setLayout(new BoxLayout(botones, BoxLayout.X_AXIS));
        botones.setOpaque(false);
        botones.add(Box.createHorizontalGlue());
        botones.add(botonCancelar);
        botones.add(Box.createHorizontalStrut(8));
        botones.add(botonIngresar);
        raiz.add(botones, BorderLayout.SOUTH);

        getRootPane().setDefaultButton(botonIngresar);
        addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowOpened(java.awt.event.WindowEvent e) {
                campoClave.requestFocusInWindow();
            }
        });
    }

    private void intentarIngresar() {
        char[] clave = campoClave.getPassword();
        boolean valida;
        try {
            valida = autenticador.autenticar(new String(clave));
        } finally {
            Arrays.fill(clave, '\0');
        }
        if (valida) {
            autenticado = true;
            dispose();
            return;
        }
        JOptionPane.showMessageDialog(this, "Contraseña incorrecta.", "Acceso denegado",
                JOptionPane.WARNING_MESSAGE);
        campoClave.selectAll();
        campoClave.requestFocusInWindow();
    }
}
