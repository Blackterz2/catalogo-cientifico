package ui.gui;

import model.AreaConocimiento;
import model.Cientifico;
import org.junit.jupiter.api.Test;

import javax.swing.JButton;
import javax.swing.JScrollPane;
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

    private static void layout(Component componente) {
        if (componente instanceof Container contenedor) {
            contenedor.doLayout();
            for (Component hijo : contenedor.getComponents()) {
                layout(hijo);
            }
        }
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
        assertFalse(botonConTexto(panel, "Ver biografía completa").isVisible());
    }

    @Test
    void avatarFijoEnSetentaYDosPorSetentaYDos() {
        PanelFicha panel = new PanelFicha(mensaje -> {
        });

        List<AvatarTipografico> avatares = buscar(panel, AvatarTipografico.class);
        assertEquals(1, avatares.size());
        AvatarTipografico avatar = avatares.get(0);
        assertEquals(new Dimension(72, 72), avatar.getPreferredSize());
        assertEquals(new Dimension(72, 72), avatar.getMinimumSize());
        assertEquals(new Dimension(72, 72), avatar.getMaximumSize());
    }

    @Test
    void avatarMantieneSetentaYDosPorSetentaYDosAlMostrarElEnlaceDeBiografia() {
        PanelFicha panel = new PanelFicha(mensaje -> {
        });
        panel.setCientifico(cientifico("https://es.wikipedia.org/wiki/Marie_Curie"));
        panel.setSize(800, 600);

        layout(panel);

        AvatarTipografico avatar = buscar(panel, AvatarTipografico.class).get(0);
        assertEquals(72, avatar.getWidth());
        assertEquals(72, avatar.getHeight());
    }

    @Test
    void conSeleccion_dejaDeTrackearAlturaYSoloMuestraEnlaceSiLaUrlEsValida() {
        PanelFicha panel = new PanelFicha(mensaje -> {
        });
        JButton enlace = botonConTexto(panel, "Ver biografía completa");

        panel.setCientifico(cientifico(null));
        assertFalse(panel.getScrollableTracksViewportHeight());
        assertFalse(enlace.isVisible());

        panel.setCientifico(cientifico("https://es.wikipedia.org/wiki/Marie_Curie"));
        assertFalse(panel.getScrollableTracksViewportHeight());
        assertTrue(enlace.isVisible());
    }

    @Test
    void lineaTiempoMantieneAlturaMinimaEnFichaConPocoAlto() {
        PanelFicha panel = new PanelFicha(mensaje -> {
        });
        panel.setCientifico(cientifico("https://es.wikipedia.org/wiki/Marie_Curie"));

        JScrollPane scroll = new JScrollPane(panel);
        scroll.setSize(700, 300);
        layout(scroll);

        List<PanelLineaTiempo> lineas = buscar(panel, PanelLineaTiempo.class);
        assertEquals(1, lineas.size());
        PanelLineaTiempo lineaTiempo = lineas.get(0);

        int altoPreferido = lineaTiempo.getPreferredSize().height;
        assertTrue(altoPreferido > 0);
        assertEquals(altoPreferido, lineaTiempo.getMinimumSize().height);
        assertTrue(lineaTiempo.getHeight() >= altoPreferido,
                "La línea de tiempo se comprimió a " + lineaTiempo.getHeight()
                        + " px (esperado >= " + altoPreferido + " px)");
    }
}