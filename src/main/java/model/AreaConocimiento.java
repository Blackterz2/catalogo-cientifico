package model;

/**
 * Enumeración que define las áreas de conocimiento científico soportadas
 * por el catálogo biográfico.
 */
public enum AreaConocimiento {
    FISICA("Física"),
    QUIMICA("Química"),
    BIOLOGIA("Biología"),
    MATEMATICAS("Matemáticas"),
    CIENCIAS_COMPUTACION("Ciencias de la Computación"),
    OTRA("Otra");

    private final String descripcion;

    AreaConocimiento(String descripcion) {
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