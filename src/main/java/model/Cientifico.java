package model;

import exception.CientificoNoEncontradoException;
import exception.ValidacionException;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

/**
 * Representa un científico con su perfil biográfico, área de conocimiento
 * y lista de aportes científicos.
 */
public class Cientifico {

    private final String id;
    private final String nombreCompleto;
    private final String nacionalidad;
    private final LocalDate fechaNacimiento;
    private final LocalDate fechaDefuncion;
    private final AreaConocimiento areaPrincipal;
    private final String sintesisBiografica;
    private final List<AporteCientifico> aportes;
    private final String urlReferencia;

    public Cientifico(String nombreCompleto, String nacionalidad, LocalDate fechaNacimiento,
                      LocalDate fechaDefuncion, AreaConocimiento areaPrincipal,
                      String sintesisBiografica) {
        this(nombreCompleto, nacionalidad, fechaNacimiento, fechaDefuncion, areaPrincipal,
                sintesisBiografica, null);
    }

    public Cientifico(String nombreCompleto, String nacionalidad, LocalDate fechaNacimiento,
                      LocalDate fechaDefuncion, AreaConocimiento areaPrincipal,
                      String sintesisBiografica, String urlReferencia) {
        this(UUID.randomUUID().toString(), nombreCompleto, nacionalidad, fechaNacimiento,
                fechaDefuncion, areaPrincipal, sintesisBiografica, new ArrayList<>(),
                urlReferencia);
    }

    public Cientifico(String id, String nombreCompleto, String nacionalidad, LocalDate fechaNacimiento,
                      LocalDate fechaDefuncion, AreaConocimiento areaPrincipal,
                      String sintesisBiografica, List<AporteCientifico> aportes) {
        this(id, nombreCompleto, nacionalidad, fechaNacimiento, fechaDefuncion, areaPrincipal,
                sintesisBiografica, aportes, null);
    }

    public Cientifico(String id, String nombreCompleto, String nacionalidad, LocalDate fechaNacimiento,
                      LocalDate fechaDefuncion, AreaConocimiento areaPrincipal,
                      String sintesisBiografica, List<AporteCientifico> aportes,
                      String urlReferencia) {
        validarCampos(id, nombreCompleto, nacionalidad, fechaNacimiento, fechaDefuncion,
                areaPrincipal, sintesisBiografica, aportes);
        this.id = id;
        this.nombreCompleto = nombreCompleto.trim();
        this.nacionalidad = nacionalidad.trim();
        this.fechaNacimiento = fechaNacimiento;
        this.fechaDefuncion = fechaDefuncion;
        this.areaPrincipal = areaPrincipal;
        this.sintesisBiografica = sintesisBiografica.trim();
        this.urlReferencia = UrlReferencia.normalizarYValidar(urlReferencia);
        this.aportes = new ArrayList<>();
        for (AporteCientifico aporte : aportes) {
            agregarAporte(aporte);
        }
    }

    private void validarCampos(String id, String nombreCompleto, String nacionalidad,
                               LocalDate fechaNacimiento, LocalDate fechaDefuncion,
                               AreaConocimiento areaPrincipal, String sintesisBiografica,
                               List<AporteCientifico> aportes) {
        if (id == null || id.trim().isEmpty()) {
            throw new ValidacionException("El ID del científico no puede ser nulo ni vacío");
        }
        if (nombreCompleto == null || nombreCompleto.trim().isEmpty()) {
            throw new ValidacionException("El nombre completo no puede ser nulo ni vacío");
        }
        if (nacionalidad == null || nacionalidad.trim().isEmpty()) {
            throw new ValidacionException("La nacionalidad no puede ser nula ni vacía");
        }
        if (fechaNacimiento == null) {
            throw new ValidacionException("La fecha de nacimiento no puede ser nula");
        }
        if (fechaNacimiento.isAfter(LocalDate.now())) {
            throw new ValidacionException("La fecha de nacimiento no puede ser futura");
        }
        if (fechaDefuncion != null && fechaDefuncion.isBefore(fechaNacimiento)) {
            throw new ValidacionException("La fecha de defunción no puede ser anterior a la de nacimiento");
        }
        if (areaPrincipal == null) {
            throw new ValidacionException("El área principal de conocimiento no puede ser nula");
        }
        if (sintesisBiografica == null || sintesisBiografica.trim().isEmpty()) {
            throw new ValidacionException("La síntesis biográfica no puede ser nula ni vacía");
        }
        if (aportes == null) {
            throw new ValidacionException("La lista de aportes no puede ser nula");
        }
    }

    public String getId() {
        return id;
    }

    public String getNombreCompleto() {
        return nombreCompleto;
    }

    public String getNacionalidad() {
        return nacionalidad;
    }

    public LocalDate getFechaNacimiento() {
        return fechaNacimiento;
    }

    public LocalDate getFechaDefuncion() {
        return fechaDefuncion;
    }

    public AreaConocimiento getAreaPrincipal() {
        return areaPrincipal;
    }

    public String getSintesisBiografica() {
        return sintesisBiografica;
    }

    public String getUrlReferencia() {
        return urlReferencia;
    }

    public List<AporteCientifico> getAportes() {
        return Collections.unmodifiableList(aportes);
    }

    public void agregarAporte(AporteCientifico aporte) {
        if (aporte == null) {
            throw new ValidacionException("El aporte no puede ser nulo");
        }
        if (aportes.stream().anyMatch(a -> a.getId().equals(aporte.getId()))) {
            throw new ValidacionException("Ya existe un aporte con el mismo ID");
        }
        aportes.add(aporte);
    }

    public void removerAporte(String aporteId) {
        boolean removed = aportes.removeIf(a -> a.getId().equals(aporteId));
        if (!removed) {
            throw new CientificoNoEncontradoException("No se encontró aporte con ID: " + aporteId);
        }
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Cientifico that = (Cientifico) o;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return "Cientifico{" +
                "id='" + id + '\'' +
                ", nombreCompleto='" + nombreCompleto + '\'' +
                ", nacionalidad='" + nacionalidad + '\'' +
                ", fechaNacimiento=" + fechaNacimiento +
                ", fechaDefuncion=" + fechaDefuncion +
                ", areaPrincipal=" + areaPrincipal +
                ", aportes=" + aportes.size() +
                '}';
    }
}