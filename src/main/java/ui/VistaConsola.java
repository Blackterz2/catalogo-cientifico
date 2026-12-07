package ui;

import model.AporteCientifico;
import model.Cientifico;

/**
 * Formato de una línea para mostrar entidades en consola.
 */
final class VistaConsola {

    private VistaConsola() {
    }

    static String resumen(Cientifico cientifico) {
        return "[" + cientifico.getId() + "] " + cientifico.getNombreCompleto()
                + " | " + cientifico.getAreaPrincipal()
                + " | " + cientifico.getAportes().size() + " aporte(s)";
    }

    static String aporte(AporteCientifico aporte) {
        return "[" + aporte.getTipo() + "] " + aporte.getTitulo() + " (" + aporte.getAnio() + ")";
    }
}
