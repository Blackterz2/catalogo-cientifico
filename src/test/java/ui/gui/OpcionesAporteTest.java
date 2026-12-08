package ui.gui;

import model.AporteCientifico;
import model.TipoAporte;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class OpcionesAporteTest {

    private static AporteCientifico aporte(String id, String titulo, int anio) {
        return new AporteCientifico(id, titulo, "Descripción", anio, TipoAporte.TEORIA);
    }

    @Test
    void etiquetas_incluyenIndiceYDistinguenAportesConMismoTituloYAnio() {
        List<AporteCientifico> aportes = List.of(
                aporte("a-1", "Misma", 1905),
                aporte("a-2", "Misma", 1905));

        String[] etiquetas = OpcionesAporte.etiquetas(aportes);

        assertEquals(2, etiquetas.length);
        assertNotEquals(etiquetas[0], etiquetas[1]);
        assertTrue(etiquetas[0].startsWith("1)"));
        assertTrue(etiquetas[1].startsWith("2)"));
    }

    @Test
    void indiceDe_devuelveElAporteCorrectoAunqueTituloYAnioCoincidan() {
        List<AporteCientifico> aportes = List.of(
                aporte("a-1", "Misma", 1905),
                aporte("a-2", "Misma", 1905));
        String[] etiquetas = OpcionesAporte.etiquetas(aportes);

        assertEquals(0, OpcionesAporte.indiceDe(aportes, etiquetas[0]));
        assertEquals(1, OpcionesAporte.indiceDe(aportes, etiquetas[1]));
    }

    @Test
    void indiceDe_etiquetaDesconocida_devuelveMenosUno() {
        assertEquals(-1, OpcionesAporte.indiceDe(List.of(), "no-existe"));
    }
}
