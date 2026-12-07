package model;

/**
 * Enumeración que define los tipos de aporte científico que puede registrar
 * un científico en el catálogo.
 */
public enum TipoAporte {
    INVENTO("Invento"),
    TEORIA("Teoría"),
    POSTULADO("Postulado"),
    PUBLICACION("Publicación");

    private final String descripcion;

    TipoAporte(String descripcion) {
        this.descripcion = descripcion;
    }

    public String getDescripcion() {
        return descripcion;
    }

    @Override
    public String toString() {
        return descripcion;
    }
}