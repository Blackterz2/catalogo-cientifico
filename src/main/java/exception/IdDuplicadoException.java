package exception;

/**
 * Excepción lanzada cuando se intenta registrar un científico o aporte
 * con un ID que ya existe en el catálogo.
 */
public class IdDuplicadoException extends CatalogoException {

    public IdDuplicadoException(String mensaje) {
        super(mensaje);
    }

    public IdDuplicadoException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}