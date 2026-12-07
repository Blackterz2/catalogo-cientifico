package ui.gui;

/**
 * Rol activo de la interfaz. Solo el administrador puede ejecutar acciones
 * de escritura.
 */
public enum RolUsuario {

    ADMINISTRADOR("Administrador"),
    INVESTIGADOR("Investigador");

    private final String etiqueta;

    RolUsuario(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    public boolean permiteEscritura() {
        return this == ADMINISTRADOR;
    }

    @Override
    public String toString() {
        return etiqueta;
    }
}
