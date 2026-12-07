package ui;

import model.AporteCientifico;
import model.AreaConocimiento;
import model.Cientifico;
import model.TipoAporte;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class VistaConsolaTest {

    private static Cientifico cientifico(String id, String nombre, AreaConocimiento area,
                                         AporteCientifico... aportes) {
        return new Cientifico(id, nombre, "Nacionalidad", LocalDate.of(1900, 1, 1), null,
                area, "Síntesis", List.of(aportes));
    }

    @Test
    void truncar_textoCorto_loDevuelveIgual() {
        assertEquals("abc", VistaConsola.truncar("abc", 5));
    }

    @Test
    void truncar_textoEnElLimite_loDevuelveIgual() {
        assertEquals("abcde", VistaConsola.truncar("abcde", 5));
    }

    @Test
    void truncar_textoLargo_cortaConPuntosSuspensivos() {
        String resultado = VistaConsola.truncar("abcdefghij", 6);

        assertEquals("abc...", resultado);
        assertEquals(6, resultado.length());
    }

    @Test
    void truncar_textoNulo_devuelveVacio() {
        assertEquals("", VistaConsola.truncar(null, 10));
    }

    @Test
    void truncar_limiteNoPositivo_devuelveVacio() {
        assertEquals("", VistaConsola.truncar("abcdef", 0));
    }

    @Test
    void encabezadoYFilaCientifico_alineanAAnchoFijo() {
        String encabezado = VistaConsola.encabezadoCientificos();
        String fila = VistaConsola.filaCientifico(
                cientifico("id-1", "Marie Curie", AreaConocimiento.QUIMICA));

        assertEquals(VistaConsola.ANCHO_TABLA_CIENTIFICOS, encabezado.length());
        assertEquals(VistaConsola.ANCHO_TABLA_CIENTIFICOS, fila.length());
        assertTrue(encabezado.contains("ID"));
        assertTrue(encabezado.contains("NOMBRE"));
        assertTrue(encabezado.contains("ÁREA"));
        assertTrue(fila.contains("Marie Curie"));
        assertTrue(fila.contains("Química"));
    }

    @Test
    void filaCientifico_nombreLargoNoDescuadra() {
        String fila = VistaConsola.filaCientifico(
                cientifico("id-1", "N".repeat(80), AreaConocimiento.FISICA));

        assertEquals(VistaConsola.ANCHO_TABLA_CIENTIFICOS, fila.length());
        assertTrue(fila.contains("..."));
    }

    @Test
    void encabezadoYFilaAporte_alineanAAnchoFijo() {
        String encabezado = VistaConsola.encabezadoAportes();
        String fila = VistaConsola.filaAporte(1, new AporteCientifico("a-1",
                "Teoría de la Relatividad", "Descripción", 1905, TipoAporte.TEORIA));

        assertEquals(VistaConsola.ANCHO_TABLA_APORTES, encabezado.length());
        assertEquals(VistaConsola.ANCHO_TABLA_APORTES, fila.length());
        assertTrue(fila.contains("Teoría de la Relatividad"));
        assertTrue(fila.contains("1905"));
        assertTrue(fila.trim().startsWith("1"));
    }
}
