package exception;

/**
 * Excepción base para todos los errores del catálogo biográfico.
 */
public class CatalogoException extends RuntimeException {

    public CatalogoException(String mensaje) {
        super(mensaje);
    }

    public CatalogoException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}