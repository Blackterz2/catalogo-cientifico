package model;

import exception.ValidacionException;

import java.util.Objects;
import java.util.UUID;

/**
 * Representa un aporte científico (invento, teoría, postulado o publicación)
 * realizado por un científico.
 */
public class AporteCientifico {

    private final String id;
    private final String titulo;
    private final String descripcion;
    private final int anio;
    private final TipoAporte tipo;

    public AporteCientifico(String titulo, String descripcion, int anio, TipoAporte tipo) {
        this(UUID.randomUUID().toString(), titulo, descripcion, anio, tipo);
    }

    public AporteCientifico(String id, String titulo, String descripcion, int anio, TipoAporte tipo) {
        validarCampos(id, titulo, descripcion, anio, tipo);
        this.id = id;
        this.titulo = titulo.trim();
        this.descripcion = descripcion.trim();
        this.anio = anio;
        this.tipo = tipo;
    }

    private void validarCampos(String id, String titulo, String descripcion, int anio, TipoAporte tipo) {
        if (id == null || id.trim().isEmpty()) {
            throw new ValidacionException("El ID del aporte no puede ser nulo ni vacío");
        }
        if (titulo == null || titulo.trim().isEmpty()) {
            throw new ValidacionException("El título del aporte no puede ser nulo ni vacío");
        }
        if (descripcion == null || descripcion.trim().isEmpty()) {
            throw new ValidacionException("La descripción del aporte no puede ser nula ni vacía");
        }
        if (anio < 0 || anio > java.time.Year.now().getValue()) {
            throw new ValidacionException("El año del aporte debe ser válido (>= 0 y <= año actual)");
        }
        if (tipo == null) {
            throw new ValidacionException("El tipo de aporte no puede ser nulo");
        }
    }

    public String getId() {
        return id;
    }

    public String getTitulo() {
        return titulo;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public int getAnio() {
        return anio;
    }

    public TipoAporte getTipo() {
        return tipo;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        AporteCientifico that = (AporteCientifico) o;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return "AporteCientifico{" +
                "id='" + id + '\'' +
                ", titulo='" + titulo + '\'' +
                ", anio=" + anio +
                ", tipo=" + tipo +
                '}';
    }
}