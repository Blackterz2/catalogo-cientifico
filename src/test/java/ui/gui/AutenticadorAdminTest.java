package ui.gui;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.function.Function;

import static org.junit.jupiter.api.Assertions.*;

class AutenticadorAdminTest {

    private static final String VARIABLE = "CATALOGO_ADMIN_HASH";

    @Test
    void claveDemoCorrecta_autentica() {
        AutenticadorAdmin autenticador = new AutenticadorAdmin(clave -> null);

        assertTrue(autenticador.autenticar("admin2026"));
    }

    @Test
    void claveIncorrecta_noAutentica() {
        AutenticadorAdmin autenticador = new AutenticadorAdmin(clave -> null);

        assertFalse(autenticador.autenticar("admin2027"));
        assertFalse(autenticador.autenticar("admin"));
        assertFalse(autenticador.autenticar("ADMIN2026"));
    }

    @ParameterizedTest
    @NullAndEmptySource
    void claveNulaOVacia_noAutentica(String clave) {
        AutenticadorAdmin autenticador = new AutenticadorAdmin(valor -> null);

        assertFalse(autenticador.autenticar(clave));
    }

    @Test
    void overridePorVariableDeEntorno_usaElHashConfigurado() {
        String hashEsperado = sha256Hex("clave-secreta-propia");
        Function<String, String> entorno = nombre -> VARIABLE.equals(nombre) ? hashEsperado : null;
        AutenticadorAdmin autenticador = new AutenticadorAdmin(entorno);

        assertTrue(autenticador.autenticar("clave-secreta-propia"));
        assertFalse(autenticador.autenticar("admin2026"));
    }

    @Test
    void overrideConHashEnMayusculasOTildes_autentica() {
        String hashEsperado = "  " + sha256Hex("otra-clave").toUpperCase() + "  ";
        AutenticadorAdmin autenticador = new AutenticadorAdmin(nombre -> hashEsperado);

        assertTrue(autenticador.autenticar("otra-clave"));
    }

    @Test
    void overrideInvalidoOVacio_fallaCerrado() {
        AutenticadorAdmin vacio = new AutenticadorAdmin(nombre -> "   ");
        AutenticadorAdmin invalido = new AutenticadorAdmin(nombre -> "no-es-un-sha256");

        assertFalse(vacio.autenticar("admin2026"));
        assertFalse(invalido.autenticar("admin2026"));
    }

    private static String sha256Hex(String texto) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256")
                    .digest(texto.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(digest);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }
}
