package ui.gui;

import model.AporteCientifico;

import java.util.Arrays;
import java.util.List;

/**
 * Construye etiquetas inequívocas para elegir un aporte: cada una incluye su
 * índice, de modo que aportes con el mismo título y año sigan siendo
 * distinguibles.
 */
final class OpcionesAporte {

    private OpcionesAporte() {
    }

    static String[] etiquetas(List<AporteCientifico> aportes) {
        String[] etiquetas = new String[aportes.size()];
        for (int i = 0; i < aportes.size(); i++) {
            AporteCientifico aporte = aportes.get(i);
            etiquetas[i] = (i + 1) + ") " + aporte.getTitulo() + " (" + aporte.getAnio() + ")";
        }
        return etiquetas;
    }

    static int indiceDe(List<AporteCientifico> aportes, String etiqueta) {
        return Arrays.asList(etiquetas(aportes)).indexOf(etiqueta);
    }
}
