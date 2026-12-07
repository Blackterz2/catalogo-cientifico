package exception;

/**
 * Excepción lanzada cuando no se encuentra un científico con el ID
 * o criterio de búsqueda especificado.
 */
public class CientificoNoEncontradoException extends CatalogoException {

    public CientificoNoEncontradoException(String mensaje) {
        super(mensaje);
    }

    public CientificoNoEncontradoException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}