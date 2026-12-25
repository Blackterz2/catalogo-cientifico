package ui.gui;

import com.formdev.flatlaf.FlatClientProperties;
import model.AreaConocimiento;
import model.TipoAporte;

import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.border.Border;
import java.awt.Color;
import java.awt.Font;

/**
 * Dirección de arte "Editorial Cálido (Archivo Histórico)": paleta, tipografía
 * y estilos FlatLaf centralizados para toda la capa {@code ui.gui}.
 */
public final class TemaEditorial {

    public static final Color FONDO_VENTANA = new Color(0xF6F4EF);
    public static final Color SUPERFICIE = Color.WHITE;
    public static final Color SUPERFICIE_SECUNDARIA = new Color(0xFAF8F4);
    public static final Color SUPERFICIE_METADATOS = new Color(0xEFECE4);
    public static final Color TARJETA_SELECCIONADA = new Color(0xFDF6F2);
    public static final Color BORDE_SELECCION = new Color(0xC25934);
    public static final Color BORDE_SUBTIL = new Color(0xE5E0D5);
    public static final Color TEXTO_PRIMARIO = new Color(0x1F2421);
    public static final Color TEXTO_SECUNDARIO = new Color(0x5C615E);
    public static final Color TEXTO_ATENUADO = new Color(0x8A8F8C);
    public static final Color ACENTO = new Color(0xC25934);
    public static final Color ACENTO_HOVER = new Color(0xA84927);
    public static final Color VIGENTE = new Color(0x2E7D5B);
    public static final Color VIGENTE_FONDO = new Color(0xEAF5EF);
    public static final Color FALLECIDO = new Color(0x64748B);
    public static final Color FALLECIDO_FONDO = new Color(0xF1F5F9);
    public static final Color PELIGRO = new Color(0xB91C1C);
    public static final Color PELIGRO_FONDO = new Color(0xFDECEC);

    public static final int ESPACIO_XS = 8;
    public static final int ESPACIO_S = 12;
    public static final int ESPACIO_M = 16;
    public static final int ESPACIO_L = 20;

    private TemaEditorial() {
    }

    public static Font fuenteTitulo(int tamano) {
        Font fuente = new Font("Georgia", Font.BOLD, tamano);
        return "Georgia".equalsIgnoreCase(fuente.getFamily())
                ? fuente : new Font(Font.SERIF, Font.BOLD, tamano);
    }

    public static Font fuenteCuerpo(int tamano) {
        Font fuente = new Font("Segoe UI", Font.PLAIN, tamano);
        return "Segoe UI".equalsIgnoreCase(fuente.getFamily())
                ? fuente : new Font(Font.SANS_SERIF, Font.PLAIN, tamano);
    }

    public static Font fuenteCuerpoNegrita(int tamano) {
        Font fuente = new Font("Segoe UI", Font.BOLD, tamano);
        return "Segoe UI".equalsIgnoreCase(fuente.getFamily())
                ? fuente : new Font(Font.SANS_SERIF, Font.BOLD, tamano);
    }

    public static Color colorArea(AreaConocimiento area) {
        return switch (area) {
            case FISICA -> new Color(0x3B6EA5);
            case QUIMICA -> new Color(0x2E7D5B);
            case BIOLOGIA -> new Color(0x6B8E23);
            case MATEMATICAS -> new Color(0x8A5BA5);
            case CIENCIAS_COMPUTACION -> new Color(0x31708E);
            case OTRA -> TEXTO_ATENUADO;
        };
    }

    public static Color colorTipoAporte(TipoAporte tipo) {
        return switch (tipo) {
            case INVENTO -> ACENTO;
            case TEORIA -> new Color(0x3B6EA5);
            case POSTULADO -> new Color(0x8A5BA5);
            case PUBLICACION -> VIGENTE;
        };
    }

    public static Border bordeTarjeta() {
        return BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDE_SUBTIL),
                BorderFactory.createEmptyBorder(ESPACIO_S, ESPACIO_M, ESPACIO_S, ESPACIO_M));
    }

    public static void aplicarEstilo(JComponent componente, String estilo) {
        componente.putClientProperty(FlatClientProperties.STYLE, estilo);
    }

    public static String estiloBotonPrimario() {
        return "arc: 12; background: #C25934; foreground: #FFFFFF; hoverBackground: #A84927;"
                + " borderWidth: 0; focusWidth: 0;";
    }

    public static String estiloBotonSecundario() {
        return "arc: 12; background: #FFFFFF; foreground: #1F2421; borderColor: #E5E0D5;"
                + " hoverBackground: #FAF8F4; focusColor: #C25934;";
    }

    public static String estiloBotonPeligro() {
        return "arc: 12; background: #FFFFFF; foreground: #B91C1C; borderColor: #E5E0D5;"
                + " hoverBackground: #FDECEC; focusColor: #B91C1C;";
    }

    public static String estiloCampoTexto() {
        return "arc: 12; focusColor: #C25934; borderColor: #E5E0D5;";
    }

    public static String estiloConmutador() {
        return "arc: 10; selectedBackground: #C25934; selectedForeground: #FFFFFF;"
                + " background: #FFFFFF; foreground: #5C615E; borderColor: #E5E0D5;";
    }

    public static String estiloEnlace() {
        return "background: #FFFFFF; foreground: #C25934; borderWidth: 0; focusWidth: 0;"
                + " hoverBackground: #FDF6F2; hoverForeground: #A84927;";
    }
}
