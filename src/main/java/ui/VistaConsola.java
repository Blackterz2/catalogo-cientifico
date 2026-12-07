package ui;

import model.AporteCientifico;
import model.Cientifico;

/**
 * Formato de tablas de ancho fijo para mostrar entidades en consola. El
 * truncado seguro evita descuadres con nombres o títulos largos.
 */
final class VistaConsola {

    static final int ANCHO_ID_CIENTIFICO = 36;
    static final int ANCHO_NOMBRE = 32;
    static final int ANCHO_AREA = 22;
    static final int ANCHO_APORTES = 7;
    static final int ANCHO_TABLA_CIENTIFICOS = ANCHO_ID_CIENTIFICO + 1 + ANCHO_NOMBRE + 1
            + ANCHO_AREA + 1 + ANCHO_APORTES;

    static final int ANCHO_NUMERO = 3;
    static final int ANCHO_TIPO = 12;
    static final int ANCHO_TITULO = 36;
    static final int ANCHO_ANIO = 4;
    static final int ANCHO_TABLA_APORTES = ANCHO_NUMERO + 1 + ANCHO_TIPO + 1 + ANCHO_TITULO + 1
            + ANCHO_ANIO;

    private VistaConsola() {
    }

    static String truncar(String texto, int max) {
        if (texto == null || max <= 0) {
            return "";
        }
        if (texto.length() <= max) {
            return texto;
        }
        if (max <= 3) {
            return ".".repeat(max);
        }
        return texto.substring(0, max - 3) + "...";
    }

    static String encabezadoCientificos() {
        return String.format("%-36s %-32s %-22s %7s", "ID", "NOMBRE", "ÁREA", "APORTES");
    }

    static String filaCientifico(Cientifico cientifico) {
        return String.format("%-36s %-32s %-22s %7d",
                truncar(cientifico.getId(), ANCHO_ID_CIENTIFICO),
                truncar(cientifico.getNombreCompleto(), ANCHO_NOMBRE),
                truncar(cientifico.getAreaPrincipal().getDescripcion(), ANCHO_AREA),
                cientifico.getAportes().size());
    }

    static String encabezadoAportes() {
        return String.format("%3s %-12s %-36s %4s", "N°", "TIPO", "TÍTULO", "AÑO");
    }

    static String filaAporte(int numero, AporteCientifico aporte) {
        return String.format("%3d %-12s %-36s %4d", numero,
                truncar(aporte.getTipo().getDescripcion(), ANCHO_TIPO),
                truncar(aporte.getTitulo(), ANCHO_TITULO),
                aporte.getAnio());
    }
}
