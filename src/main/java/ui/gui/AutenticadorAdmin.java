package ui.gui;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.Locale;
import java.util.function.Function;

/**
 * Autenticación local del modo administrador. Valida contraseñas con
 * SHA-256 y comparación en tiempo constante; el hash esperado puede
 * configurarse con la variable de entorno {@value #VARIABLE_ENTORNO}.
 */
public class AutenticadorAdmin {

    static final String VARIABLE_ENTORNO = "CATALOGO_ADMIN_HASH";

    /**
     * SHA-256 de la clave de demostración. No se almacena la contraseña en
     * texto plano en el código de producción.
     */
    private static final String HASH_DEMO =
            "6051fc84a7a0d74c225fb18a496b09952da5642e60723ecae543298edd7d82d6";

    private final Function<String, String> lectorEntorno;

    public AutenticadorAdmin() {
        this(System::getenv);
    }

    AutenticadorAdmin(Function<String, String> lectorEntorno) {
        this.lectorEntorno = lectorEntorno == null ? System::getenv : lectorEntorno;
    }

    /**
     * Verifica la contraseña suministrada contra el hash configurado.
     */
    public boolean autenticar(String contrasena) {
        if (contrasena == null || contrasena.isEmpty()) {
            return false;
        }
        String valorEntorno = lectorEntorno.apply(VARIABLE_ENTORNO);
        String hashHex = valorEntorno == null ? HASH_DEMO : valorEntorno.trim();
        byte[] esperado = decodificarHexSha256(hashHex);
        if (esperado == null) {
            return false;
        }
        byte[] actual = sha256(contrasena);
        return MessageDigest.isEqual(esperado, actual);
    }

    private static byte[] sha256(String texto) {
        try {
            return MessageDigest.getInstance("SHA-256")
                    .digest(texto.getBytes(StandardCharsets.UTF_8));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 no disponible", e);
        }
    }

    private static byte[] decodificarHexSha256(String hex) {
        if (hex == null || hex.length() != 64) {
            return null;
        }
        String normalizado = hex.toLowerCase(Locale.ROOT);
        for (int i = 0; i < normalizado.length(); i++) {
            char c = normalizado.charAt(i);
            boolean hexDigit = (c >= '0' && c <= '9') || (c >= 'a' && c <= 'f');
            if (!hexDigit) {
                return null;
            }
        }
        return HexFormat.of().parseHex(normalizado);
    }
}
