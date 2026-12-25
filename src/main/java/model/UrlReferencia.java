package model;

import exception.ValidacionException;

import java.net.URI;
import java.net.URISyntaxException;

/**
 * Validación estricta de enlaces de referencia: solo URIs absolutas con
 * esquema {@code http} o {@code https} y host no vacío.
 */
public final class UrlReferencia {

    private UrlReferencia() {
    }

    /**
     * Normaliza y valida el enlace. Un valor nulo o en blanco se considera
     * ausencia de referencia y devuelve {@code null}.
     *
     * @throws ValidacionException si la URI es inválida o usa un esquema no permitido
     */
    public static String normalizarYValidar(String url) {
        if (url == null) {
            return null;
        }
        String limpia = url.trim();
        if (limpia.isEmpty()) {
            return null;
        }
        final URI uri;
        try {
            uri = new URI(limpia);
        } catch (URISyntaxException e) {
            throw new ValidacionException("La URL de referencia no es una URI válida", e);
        }
        String esquema = uri.getScheme();
        if (esquema == null
                || (!"http".equalsIgnoreCase(esquema) && !"https".equalsIgnoreCase(esquema))) {
            throw new ValidacionException(
                    "La URL de referencia solo admite los esquemas http o https");
        }
        String host = uri.getHost();
        if (host == null || host.trim().isEmpty()) {
            throw new ValidacionException("La URL de referencia debe incluir un host válido");
        }
        return limpia;
    }

    /**
     * Indica si el enlace es válido según {@link #normalizarYValidar(String)}.
     */
    public static boolean esValida(String url) {
        try {
            return normalizarYValidar(url) != null;
        } catch (ValidacionException e) {
            return false;
        }
    }
}
