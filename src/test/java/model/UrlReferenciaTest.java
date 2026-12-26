package model;

import exception.ValidacionException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

class UrlReferenciaTest {

    @Test
    void normalizarYValidar_httpYHttpsValidas_lasConservaSinEspacios() {
        assertEquals("http://example.com",
                UrlReferencia.normalizarYValidar("  http://example.com  "));
        assertEquals("https://es.wikipedia.org/wiki/Albert_Einstein",
                UrlReferencia.normalizarYValidar("https://es.wikipedia.org/wiki/Albert_Einstein"));
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   ", "\t"})
    void normalizarYValidar_nulaOVacia_devuelveNull(String url) {
        assertNull(UrlReferencia.normalizarYValidar(url));
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "file:///etc/passwd",
            "javascript:alert(1)",
            "ftp://example.com/biografia",
            "data:text/html,<h1>x</h1>",
            "http://",
            "https:///sin-host",
            "http:sin-autoridad",
            "no es una uri",
            "www.example.com"
    })
    void normalizarYValidar_urlInseguraOInvalida_lanzaValidacionException(String url) {
        assertThrows(ValidacionException.class, () -> UrlReferencia.normalizarYValidar(url));
    }

    @Test
    void esValida_aceptaUrlHttpsYRechazaEsquemasPeligrosos() {
        assertTrue(UrlReferencia.esValida("https://es.wikipedia.org/wiki/Marie_Curie"));
        assertFalse(UrlReferencia.esValida("file:///C:/Windows/win.ini"));
        assertFalse(UrlReferencia.esValida("javascript:alert(1)"));
        assertFalse(UrlReferencia.esValida(null));
        assertFalse(UrlReferencia.esValida("   "));
    }
}
