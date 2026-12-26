package ui.gui;

import org.junit.jupiter.api.Test;

import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.ScrollPaneConstants;

import static org.junit.jupiter.api.Assertions.*;

class DialogoCientificoLayoutTest {

    @Test
    void scrollSintesis_conservaAlturaComodaParaVariasLineas() {
        JTextArea area = new JTextArea(4, 24);
        JScrollPane scroll = DialogoCientifico.crearScrollSintesis(area);

        assertEquals(4, area.getRows());
        assertTrue(area.getLineWrap());
        assertTrue(area.getWrapStyleWord());
        assertTrue(scroll.getPreferredSize().height >= 96,
                "Altura preferida insuficiente: " + scroll.getPreferredSize());
        assertTrue(scroll.getMinimumSize().height >= 96,
                "Altura mínima insuficiente: " + scroll.getMinimumSize());
        assertEquals(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER,
                scroll.getHorizontalScrollBarPolicy());
        assertEquals(ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED,
                scroll.getVerticalScrollBarPolicy());
    }

    @Test
    void scrollSintesis_respetaAreaConMasFilas() {
        JTextArea area = new JTextArea(8, 24);
        JScrollPane scroll = DialogoCientifico.crearScrollSintesis(area);

        assertTrue(scroll.getPreferredSize().height >= 96);
        assertTrue(scroll.getMinimumSize().height >= 96);
        assertTrue(scroll.getPreferredSize().height > 96);
    }
}
