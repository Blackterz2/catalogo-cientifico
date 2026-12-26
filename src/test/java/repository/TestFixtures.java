package repository;

import model.AporteCientifico;
import model.AreaConocimiento;
import model.Cientifico;
import model.TipoAporte;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Datos y aserciones compartidos por las suites de la capa repository.
 */
final class TestFixtures {

    private TestFixtures() {
    }

    static AporteCientifico aporte(String id, String titulo, String descripcion, int anio, TipoAporte tipo) {
        return new AporteCientifico(id, titulo, descripcion, anio, tipo);
    }

    static Cientifico einstein() {
        return new Cientifico("cientifico-1", "Albert Einstein", "Alemana",
                LocalDate.of(1879, 3, 14), LocalDate.of(1955, 4, 18),
                AreaConocimiento.FISICA, "Físico teórico.",
                List.of(
                        aporte("aporte-1", "Teoría de la Relatividad", "Relatividad especial y general", 1905,
                                TipoAporte.TEORIA),
                        aporte("aporte-2", "Efecto fotoeléctrico", "Cuantización de la luz", 1905,
                                TipoAporte.POSTULADO)),
                "https://es.wikipedia.org/wiki/Albert_Einstein");
    }

    static Cientifico curie() {
        return new Cientifico("cientifico-2", "Marie Curie", "Polaca",
                LocalDate.of(1867, 11, 7), null,
                AreaConocimiento.QUIMICA, "Pionera en radiactividad.", List.of());
    }

    static void assertCientificoIgual(Cientifico esperado, Cientifico real) {
        assertEquals(esperado.getId(), real.getId());
        assertEquals(esperado.getNombreCompleto(), real.getNombreCompleto());
        assertEquals(esperado.getNacionalidad(), real.getNacionalidad());
        assertEquals(esperado.getFechaNacimiento(), real.getFechaNacimiento());
        assertEquals(esperado.getFechaDefuncion(), real.getFechaDefuncion());
        assertEquals(esperado.getAreaPrincipal(), real.getAreaPrincipal());
        assertEquals(esperado.getSintesisBiografica(), real.getSintesisBiografica());
        assertEquals(esperado.getUrlReferencia(), real.getUrlReferencia());
        assertEquals(esperado.getAportes().size(), real.getAportes().size());
        for (int i = 0; i < esperado.getAportes().size(); i++) {
            AporteCientifico e = esperado.getAportes().get(i);
            AporteCientifico r = real.getAportes().get(i);
            assertEquals(e.getId(), r.getId());
            assertEquals(e.getTitulo(), r.getTitulo());
            assertEquals(e.getDescripcion(), r.getDescripcion());
            assertEquals(e.getAnio(), r.getAnio());
            assertEquals(e.getTipo(), r.getTipo());
        }
    }
}
