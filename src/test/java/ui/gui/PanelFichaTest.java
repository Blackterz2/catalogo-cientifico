package ui.gui;

import model.AreaConocimiento;
import model.Cientifico;
import org.junit.jupiter.api.Test;

import javax.swing.JButton;
import java.awt.Component;
import java.awt.Container;
import java.awt.Dimension;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class PanelFichaTest {

    private static Cientifico cientifico(String url) {
        return new Cientifico("cientifico-1", "Marie Curie", "Polaca",
                LocalDate.of(1867, 11, 7), null, AreaConocimiento.QUIMICA,
                "Pionera en radiactividad.", List.of(), url);
    }

    private static <T extends Component> List<T> buscar(Container raiz, Class<T> tipo) {
        List<T> encontrados = new ArrayList<>();
        for (Component componente : raiz.getComponents()) {
            if (tipo.isInstance(componente)) {
                encontrados.add(tipo.cast(componente));
            }
            if (componente instanceof Container contenedor) {
                encontrados.addAll(buscar(contenedor, tipo));
            }
        }
        return encontrados;
    }

    private static JButton botonConTexto(Container raiz, String texto) {
        return buscar(raiz, JButton.class).stream()
                .filter(b -> texto.equals(b.getText()))
                .findFirst()
                .orElseThrow(() -> new AssertionError("No se encontró el botón: " + texto));
    }

    @Test
    void estadoVacio_trackeaAlturaYNoMuestraEnlace() {
        PanelFicha panel = new PanelFicha(mensaje -> {
        });

        assertTrue(panel.getScrollableTracksViewportWidth());
        assertTrue(panel.getScrollableTracksViewportHeight());
        assertFalse(botonConTexto(panel, "Ver biografía completa ↗").isVisible());
    }

    @Test
    void avatarFijoEnOchentaPorOchenta() {
        PanelFicha panel = new PanelFicha(mensaje -> {
        });

        List<AvatarTipografico> avatares = buscar(panel, AvatarTipografico.class);
        assertEquals(1, avatares.size());
        AvatarTipografico avatar = avatares.get(0);
        assertEquals(new Dimension(80, 80), avatar.getPreferredSize());
        assertEquals(new Dimension(80, 80), avatar.getMinimumSize());
        assertEquals(new Dimension(80, 80), avatar.getMaximumSize());
    }

    @Test
    void conSeleccion_dejaDeTrackearAlturaYSoloMuestraEnlaceSiLaUrlEsValida() {
        PanelFicha panel = new PanelFicha(mensaje -> {
        });
        JButton enlace = botonConTexto(panel, "Ver biografía completa ↗");

        panel.setCientifico(cientifico(null));
        assertFalse(panel.getScrollableTracksViewportHeight());
        assertFalse(enlace.isVisible());

        panel.setCientifico(cientifico("https://es.wikipedia.org/wiki/Marie_Curie"));
        assertFalse(panel.getScrollableTracksViewportHeight());
        assertTrue(enlace.isVisible());
    }
}
