package ui;

import com.formdev.flatlaf.FlatDarkLaf;
import exception.CatalogoException;
import repository.ExportadorFicha;
import repository.JsonCientificoRepository;
import service.CatalogoService;
import ui.gui.TemaFluent;
import ui.gui.VentanaPrincipal;

import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import java.nio.file.Path;
import java.util.function.Supplier;

/**
 * Punto de entrada: sin argumentos abre la interfaz gráfica; con
 * {@code --cli} arranca la interfaz de consola.
 */
public final class Main {

    private Main() {
    }

    public static void main(String[] args) {
        JsonCientificoRepository repositorio = new JsonCientificoRepository(Path.of("catalogo.json"));
        CatalogoService service = new CatalogoService(repositorio);
        ExportadorFicha exportador = new ExportadorFicha();

        if (args.length > 0 && "--cli".equalsIgnoreCase(args[0])) {
            iniciarCli(service, exportador, repositorio);
            return;
        }
        SwingUtilities.invokeLater(() -> {
            configurarLookAndFeel();
            new VentanaPrincipal(service, exportador).setVisible(true);
        });
    }

    private static void iniciarCli(CatalogoService service, ExportadorFicha exportador,
                                   JsonCientificoRepository repositorio) {
        Consola consola = new Consola(System.in, System.out);
        Supplier<String> respaldo = () -> {
            try {
                Path destino = repositorio.respaldar(Path.of("backup"));
                return "Respaldo generado en: " + destino.toAbsolutePath();
            } catch (CatalogoException e) {
                return "No se pudo respaldar: " + e.getMessage();
            }
        };
        new MenuPrincipal(service, exportador, consola, respaldo).iniciar();
    }

    /**
     * Aplica FlatLaf Dark con decoraciones unificadas y, si no está
     * disponible, cae silenciosamente al Look & Feel del sistema.
     */
    private static void configurarLookAndFeel() {
        try {
            FlatDarkLaf.setup();
            UIManager.put("defaultFont", TemaFluent.fuenteCuerpo(14));
            UIManager.put("TitlePane.unifiedBackground", true);
            JFrame.setDefaultLookAndFeelDecorated(true);
            JDialog.setDefaultLookAndFeelDecorated(true);
            return;
        } catch (RuntimeException e) {
            // Se intenta el fallback del sistema.
        }
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            // Se mantiene el Look & Feel por defecto de la JVM.
        }
    }
}
