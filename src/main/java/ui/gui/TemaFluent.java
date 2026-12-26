package ui.gui;

import com.formdev.flatlaf.FlatClientProperties;
import model.AreaConocimiento;

import javax.swing.JComponent;
import java.awt.Color;
import java.awt.Font;

/**
 * Tema visual "Fluent oscuro" del catálogo: degradado de fondo, capas
 * translúcidas, tipografía Segoe UI y estilos FlatLaf centralizados para toda
 * la capa {@code ui.gui}.
 */
public final class TemaFluent {

    public static final Color FONDO_INICIO = new Color(0x202024);
    public static final Color FONDO_FIN = new Color(0x182848);
    public static final Color FONDO_VENTANA = FONDO_INICIO;

    public static final Color TEXTO_PRIMARIO = Color.WHITE;
    public static final Color TEXTO_SECUNDARIO = new Color(0xBDBDBD);
    public static final Color TEXTO_BIOGRAFIA = new Color(0xE4E4E4);
    public static final Color TEXTO_ATENUADO = new Color(0x9A9A9E);
    public static final Color ACENTO = new Color(0x60CDFF);
    public static final Color ACENTO_HOVER = new Color(0x83DAFF);
    public static final Color ACENTO_PRESIONADO = new Color(0x4FBCEC);
    public static final Color AVATAR = new Color(0x1F4E66);
    public static final Color PELIGRO = new Color(0xFF8A8A);
    public static final Color VIGENTE = new Color(0x6EE7B7);
    public static final Color VIGENTE_FONDO = new Color(110, 231, 183, 40);
    public static final Color FALLECIDO = new Color(0xBDBDBD);
    public static final Color FALLECIDO_FONDO = new Color(255, 255, 255, 26);

    public static final Color CAPA_FICHA = new Color(255, 255, 255, 9);
    public static final Color CAPA_TARJETA = new Color(255, 255, 255, 13);
    public static final Color CAPA_BOTON = new Color(255, 255, 255, 18);
    public static final Color CAPA_SELECCION = new Color(255, 255, 255, 23);
    public static final Color BORDE_SUBTIL = new Color(255, 255, 255, 26);
    public static final Color BORDE_CONTROL = new Color(255, 255, 255, 31);
    public static final Color TRANSPARENTE = new Color(255, 255, 255, 0);

    public static final int RADIO_CONTROL = 4;
    public static final int RADIO_TARJETA = 8;
    public static final int ANCHO_NAVEGACION = 184;
    public static final int ANCHO_LISTA = 288;
    public static final int ALTO_BARRA_SUPERIOR = 32;
    public static final int ALTO_TARJETA_LISTA = 60;
    public static final int DIAMETRO_AVATAR_FICHA = 72;
    public static final int DIAMETRO_AVATAR_LISTA = 36;

    public static final int ESPACIO_XS = 4;
    public static final int ESPACIO_S = 8;
    public static final int ESPACIO_M = 12;
    public static final int ESPACIO_L = 16;
    public static final int ESPACIO_XL = 24;
    public static final int ESPACIO_XXL = 32;

    private TemaFluent() {
    }

    public static Font fuenteCuerpo(int tamano) {
        Font fuente = new Font("Segoe UI", Font.PLAIN, tamano);
        return "Segoe UI".equalsIgnoreCase(fuente.getFamily())
                ? fuente : new Font(Font.SANS_SERIF, Font.PLAIN, tamano);
    }

    public static Font fuenteSeminegrita(int tamano) {
        Font fuente = new Font("Segoe UI Semibold", Font.PLAIN, tamano);
        if ("Segoe UI Semibold".equalsIgnoreCase(fuente.getFamily())) {
            return fuente;
        }
        return fuenteCuerpoNegrita(tamano);
    }

    public static Font fuenteCuerpoNegrita(int tamano) {
        Font fuente = new Font("Segoe UI", Font.BOLD, tamano);
        return "Segoe UI".equalsIgnoreCase(fuente.getFamily())
                ? fuente : new Font(Font.SANS_SERIF, Font.BOLD, tamano);
    }

    public static String nombreAreaNavegacion(AreaConocimiento area) {
        return switch (area) {
            case FISICA -> "Física";
            case QUIMICA -> "Química";
            case BIOLOGIA -> "Biología";
            case MATEMATICAS -> "Matemáticas";
            case CIENCIAS_COMPUTACION -> "Computación";
            case OTRA -> "Otra";
        };
    }

    public static void aplicarEstilo(JComponent componente, String estilo) {
        componente.putClientProperty(FlatClientProperties.STYLE, estilo);
    }

    public static String estiloBotonPrimario() {
        return "arc: 4; background: #60CDFF; foreground: #000000; borderColor: #60CDFF;"
                + " hoverBackground: #83DAFF; pressedBackground: #4FBCEC;"
                + " focusColor: #FFFFFF; borderWidth: 1; focusWidth: 1; minimumHeight: 32;";
    }

    public static String estiloBotonSecundario() {
        return "arc: 4; background: rgba(255,255,255,18); foreground: #FFFFFF;"
                + " borderColor: rgba(255,255,255,31); hoverBackground: rgba(255,255,255,26);"
                + " pressedBackground: rgba(255,255,255,31);"
                + " focusColor: #60CDFF; borderWidth: 1; focusWidth: 1; minimumHeight: 32;";
    }

    public static String estiloBotonPeligro() {
        return "arc: 4; background: rgba(255,255,255,18); foreground: #FF8A8A;"
                + " borderColor: rgba(255,255,255,31); hoverBackground: rgba(255,90,90,40);"
                + " pressedBackground: rgba(255,90,90,56);"
                + " focusColor: #FF8A8A; borderWidth: 1; focusWidth: 1; minimumHeight: 32;";
    }

    public static String estiloCampoTexto() {
        return "arc: 4; background: rgba(255,255,255,18); foreground: #FFFFFF;"
                + " borderColor: rgba(255,255,255,31); focusColor: #60CDFF;"
                + " placeholderForeground: #BDBDBD; borderWidth: 1; focusWidth: 1;";
    }

    public static String estiloCombo() {
        return "arc: 4; background: rgba(255,255,255,18); foreground: #FFFFFF;"
                + " borderColor: rgba(255,255,255,31); focusColor: #60CDFF;"
                + " buttonBackground: rgba(255,255,255,13); borderWidth: 1; focusWidth: 1;";
    }

    public static String estiloScrollTexto() {
        return "arc: 4; borderColor: rgba(255,255,255,31); focusColor: #60CDFF;"
                + " borderWidth: 1; focusWidth: 1;";
    }

    public static String estiloConmutador() {
        return "arc: 4; background: rgba(255,255,255,18); foreground: #FFFFFF;"
                + " borderColor: rgba(255,255,255,31); selectedBackground: rgba(255,255,255,26);"
                + " selectedForeground: #FFFFFF; hoverBackground: rgba(255,255,255,26);"
                + " pressedBackground: rgba(255,255,255,31); focusColor: #60CDFF;"
                + " borderWidth: 1; focusWidth: 1; minimumHeight: 32;";
    }

    public static String estiloNavegacion() {
        return "arc: 4; background: rgba(255,255,255,0); foreground: #FFFFFF;"
                + " borderColor: rgba(255,255,255,0); selectedBackground: rgba(255,255,255,18);"
                + " selectedForeground: #FFFFFF; hoverBackground: rgba(255,255,255,13);"
                + " pressedBackground: rgba(255,255,255,18); focusColor: #60CDFF;"
                + " borderWidth: 0; focusWidth: 1; minimumHeight: 36;";
    }

    public static String estiloTabla() {
        return "selectionBackground: rgba(255,255,255,23); selectionForeground: #FFFFFF;"
                + " selectionInactiveBackground: rgba(255,255,255,23);"
                + " selectionInactiveForeground: #FFFFFF; showCellFocusIndicator: false;";
    }
}
