package model;

import exception.ValidacionException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import java.time.Year;

import static org.junit.jupiter.api.Assertions.*;

class AporteCientificoTest {

    @Test
    void constructor_valido_creaAporteConIdGenerado() {
        AporteCientifico aporte = new AporteCientifico("Teoría de la Relatividad",
                "Descripción de la teoría", 1905, TipoAporte.TEORIA);

        assertNotNull(aporte.getId());
        assertEquals("Teoría de la Relatividad", aporte.getTitulo());
        assertEquals("Descripción de la teoría", aporte.getDescripcion());
        assertEquals(1905, aporte.getAnio());
        assertEquals(TipoAporte.TEORIA, aporte.getTipo());
    }

    @Test
    void constructor_conIdExplicito_usaIdDado() {
        String idPersonalizado = "aporte-123";
        AporteCientifico aporte = new AporteCientifico(idPersonalizado, "Título", "Desc", 1900, TipoAporte.INVENTO);

        assertEquals(idPersonalizado, aporte.getId());
    }

    @ParameterizedTest
    @NullAndEmptySource
    void constructor_tituloNuloOVacio_lanzaValidacionException(String tituloInvalido) {
        assertThrows(ValidacionException.class, () ->
                new AporteCientifico(tituloInvalido, "Desc", 1900, TipoAporte.INVENTO));
    }

    @ParameterizedTest
    @NullAndEmptySource
    void constructor_descripcionNulaOVacia_lanzaValidacionException(String descInvalida) {
        assertThrows(ValidacionException.class, () ->
                new AporteCientifico("Título", descInvalida, 1900, TipoAporte.INVENTO));
    }

    @Test
    void constructor_tipoNulo_lanzaValidacionException() {
        assertThrows(ValidacionException.class, () ->
                new AporteCientifico("Título", "Desc", 1900, null));
    }

    @Test
    void constructor_anioNegativo_lanzaValidacionException() {
        assertThrows(ValidacionException.class, () ->
                new AporteCientifico("Título", "Desc", -1, TipoAporte.INVENTO));
    }

    @Test
    void constructor_anioFuturo_lanzaValidacionException() {
        int anioFuturo = Year.now().getValue() + 1;
        assertThrows(ValidacionException.class, () ->
                new AporteCientifico("Título", "Desc", anioFuturo, TipoAporte.INVENTO));
    }

    @Test
    void constructor_idNuloOVacio_lanzaValidacionException() {
        assertThrows(ValidacionException.class, () ->
                new AporteCientifico("", "Título", "Desc", 1900, TipoAporte.INVENTO));
        assertThrows(ValidacionException.class, () ->
                new AporteCientifico(null, "Título", "Desc", 1900, TipoAporte.INVENTO));
    }

    @Test
    void equals_y_hashCode_basadosEnId() {
        String id = "mismo-id";
        AporteCientifico a1 = new AporteCientifico(id, "Título 1", "Desc 1", 1900, TipoAporte.INVENTO);
        AporteCientifico a2 = new AporteCientifico(id, "Título 2", "Desc 2", 1901, TipoAporte.TEORIA);

        assertEquals(a1, a2);
        assertEquals(a1.hashCode(), a2.hashCode());
    }
}