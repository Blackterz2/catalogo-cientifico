package exception;

/**
 * Excepción lanzada cuando falla una validación de datos obligatorios,
 * formato o reglas de negocio en las entidades.
 */
public class ValidacionException extends CatalogoException {

    public ValidacionException(String mensaje) {
        super(mensaje);
    }

    public ValidacionException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}