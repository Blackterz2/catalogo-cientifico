package model;

import exception.ValidacionException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class CientificoTest {

    private static final LocalDate NACIMIENTO = LocalDate.of(1879, 3, 14);

    private static Cientifico cientificoValido() {
        return new Cientifico("Albert Einstein", "Alemana", NACIMIENTO, null,
                AreaConocimiento.FISICA, "Físico teórico.");
    }

    private static AporteCientifico aporteConId(String id) {
        return new AporteCientifico(id, "Título", "Descripción", 1905, TipoAporte.TEORIA);
    }

    @Test
    void constructor_valido_generaIdYNormalizaCampos() {
        Cientifico cientifico = new Cientifico("  Albert Einstein  ", "  Alemana ", NACIMIENTO, null,
                AreaConocimiento.FISICA, "  Físico teórico.  ");

        assertNotNull(cientifico.getId());
        assertEquals("Albert Einstein", cientifico.getNombreCompleto());
        assertEquals("Alemana", cientifico.getNacionalidad());
        assertEquals(NACIMIENTO, cientifico.getFechaNacimiento());
        assertNull(cientifico.getFechaDefuncion());
        assertEquals(AreaConocimiento.FISICA, cientifico.getAreaPrincipal());
        assertEquals("Físico teórico.", cientifico.getSintesisBiografica());
        assertTrue(cientifico.getAportes().isEmpty());
    }

    @Test
    void constructor_conIdYDefuncionExplicitos_losConserva() {
        LocalDate defuncion = LocalDate.of(1955, 4, 18);
        AporteCientifico aporte = aporteConId("aporte-1");

        Cientifico cientifico = new Cientifico("cientifico-1", "Albert Einstein", "Alemana",
                NACIMIENTO, defuncion, AreaConocimiento.FISICA, "Físico teórico.", List.of(aporte));

        assertEquals("cientifico-1", cientifico.getId());
        assertEquals(defuncion, cientifico.getFechaDefuncion());
        assertEquals(1, cientifico.getAportes().size());
    }

    @ParameterizedTest
    @NullAndEmptySource
    void constructor_idNuloOVacio_lanzaValidacionException(String idInvalido) {
        assertThrows(ValidacionException.class, () ->
                new Cientifico(idInvalido, "Nombre", "Nacionalidad", NACIMIENTO, null,
                        AreaConocimiento.FISICA, "Síntesis", new ArrayList<>()));
    }

    @ParameterizedTest
    @NullAndEmptySource
    void constructor_nombreNuloOVacio_lanzaValidacionException(String nombreInvalido) {
        assertThrows(ValidacionException.class, () ->
                new Cientifico(nombreInvalido, "Nacionalidad", NACIMIENTO, null,
                        AreaConocimiento.FISICA, "Síntesis"));
    }

    @ParameterizedTest
    @NullAndEmptySource
    void constructor_nacionalidadNulaOVacia_lanzaValidacionException(String nacionalidadInvalida) {
        assertThrows(ValidacionException.class, () ->
                new Cientifico("Nombre", nacionalidadInvalida, NACIMIENTO, null,
                        AreaConocimiento.FISICA, "Síntesis"));
    }

    @ParameterizedTest
    @NullAndEmptySource
    void constructor_sintesisNulaOVacia_lanzaValidacionException(String sintesisInvalida) {
        assertThrows(ValidacionException.class, () ->
                new Cientifico("Nombre", "Nacionalidad", NACIMIENTO, null,
                        AreaConocimiento.FISICA, sintesisInvalida));
    }

    @Test
    void constructor_fechaNacimientoNula_lanzaValidacionException() {
        assertThrows(ValidacionException.class, () ->
                new Cientifico("Nombre", "Nacionalidad", null, null,
                        AreaConocimiento.FISICA, "Síntesis"));
    }

    @Test
    void constructor_fechaNacimientoFutura_lanzaValidacionException() {
        LocalDate manana = LocalDate.now().plusDays(1);
        assertThrows(ValidacionException.class, () ->
                new Cientifico("Nombre", "Nacionalidad", manana, null,
                        AreaConocimiento.FISICA, "Síntesis"));
    }

    @Test
    void constructor_defuncionAnteriorANacimiento_lanzaValidacionException() {
        LocalDate defuncionInvalida = NACIMIENTO.minusDays(1);
        assertThrows(ValidacionException.class, () ->
                new Cientifico("Nombre", "Nacionalidad", NACIMIENTO, defuncionInvalida,
                        AreaConocimiento.FISICA, "Síntesis"));
    }

    @Test
    void constructor_areaNula_lanzaValidacionException() {
        assertThrows(ValidacionException.class, () ->
                new Cientifico("Nombre", "Nacionalidad", NACIMIENTO, null, null, "Síntesis"));
    }

    @Test
    void constructor_listaAportesNula_lanzaValidacionException() {
        assertThrows(ValidacionException.class, () ->
                new Cientifico("id-1", "Nombre", "Nacionalidad", NACIMIENTO, null,
                        AreaConocimiento.FISICA, "Síntesis", null));
    }

    @Test
    void constructor_aportesDuplicadosPorId_lanzaValidacionException() {
        AporteCientifico aporte = aporteConId("aporte-1");
        List<AporteCientifico> duplicados = new ArrayList<>(List.of(aporte, aporte));

        assertThrows(ValidacionException.class, () ->
                new Cientifico("id-1", "Nombre", "Nacionalidad", NACIMIENTO, null,
                        AreaConocimiento.FISICA, "Síntesis", duplicados));
    }

    @Test
    void constructor_aportesConElementoNulo_lanzaValidacionException() {
        List<AporteCientifico> conNulo = new ArrayList<>();
        conNulo.add(null);

        assertThrows(ValidacionException.class, () ->
                new Cientifico("id-1", "Nombre", "Nacionalidad", NACIMIENTO, null,
                        AreaConocimiento.FISICA, "Síntesis", conNulo));
    }

    @Test
    void getAportes_esInmutableHaciaFuera() {
        Cientifico cientifico = cientificoValido();

        assertThrows(UnsupportedOperationException.class,
                () -> cientifico.getAportes().add(aporteConId("aporte-1")));
    }

    @Test
    void constructor_copiaLaListaDeAportes_externaNoAfecta() {
        List<AporteCientifico> aportes = new ArrayList<>();
        aportes.add(aporteConId("aporte-1"));
        Cientifico cientifico = new Cientifico("id-1", "Nombre", "Nacionalidad", NACIMIENTO, null,
                AreaConocimiento.FISICA, "Síntesis", aportes);

        aportes.add(aporteConId("aporte-2"));

        assertEquals(1, cientifico.getAportes().size());
    }

    @Test
    void agregarAporte_valido_loRegistra() {
        Cientifico cientifico = cientificoValido();
        AporteCientifico aporte = aporteConId("aporte-1");

        cientifico.agregarAporte(aporte);

        assertEquals(List.of(aporte), cientifico.getAportes());
    }

    @Test
    void agregarAporte_nulo_lanzaValidacionException() {
        Cientifico cientifico = cientificoValido();

        assertThrows(ValidacionException.class, () -> cientifico.agregarAporte(null));
    }

    @Test
    void agregarAporte_conIdDuplicado_lanzaValidacionException() {
        Cientifico cientifico = cientificoValido();
        cientifico.agregarAporte(aporteConId("aporte-1"));

        assertThrows(ValidacionException.class, () -> cientifico.agregarAporte(aporteConId("aporte-1")));
    }

    @Test
    void removerAporte_existente_loElimina() {
        Cientifico cientifico = cientificoValido();
        cientifico.agregarAporte(aporteConId("aporte-1"));

        cientifico.removerAporte("aporte-1");

        assertTrue(cientifico.getAportes().isEmpty());
    }

    @Test
    void removerAporte_inexistente_lanzaCientificoNoEncontradoException() {
        Cientifico cientifico = cientificoValido();

        assertThrows(exception.CientificoNoEncontradoException.class,
                () -> cientifico.removerAporte("no-existe"));
    }

    @Test
    void constructor_conUrlReferenciaValida_laNormalizaYExpone() {
        Cientifico cientifico = new Cientifico("id-1", "Nombre", "Nacionalidad", NACIMIENTO, null,
                AreaConocimiento.FISICA, "Síntesis", List.of(),
                "  https://es.wikipedia.org/wiki/Albert_Einstein  ");

        assertEquals("https://es.wikipedia.org/wiki/Albert_Einstein",
                cientifico.getUrlReferencia());
    }

    @Test
    void constructor_sinUrlReferencia_quedaNull() {
        assertNull(cientificoValido().getUrlReferencia());
    }

    @ParameterizedTest
    @NullAndEmptySource
    @org.junit.jupiter.params.provider.ValueSource(strings = {"   "})
    void constructor_urlReferenciaVaciaONula_quedaNull(String url) {
        Cientifico cientifico = new Cientifico("id-1", "Nombre", "Nacionalidad", NACIMIENTO, null,
                AreaConocimiento.FISICA, "Síntesis", List.of(), url);

        assertNull(cientifico.getUrlReferencia());
    }

    @ParameterizedTest
    @org.junit.jupiter.params.provider.ValueSource(strings = {
            "file:///etc/passwd", "javascript:alert(1)", "ftp://example.com/ficha"})
    void constructor_urlReferenciaInsegura_lanzaValidacionException(String url) {
        assertThrows(ValidacionException.class, () ->
                new Cientifico("id-1", "Nombre", "Nacionalidad", NACIMIENTO, null,
                        AreaConocimiento.FISICA, "Síntesis", List.of(), url));
    }

    @Test
    void equals_y_hashCode_basadosEnId() {
        Cientifico c1 = new Cientifico("id-1", "Nombre A", "Nac A", NACIMIENTO, null,
                AreaConocimiento.FISICA, "Síntesis A", List.of());
        Cientifico c2 = new Cientifico("id-1", "Nombre B", "Nac B", LocalDate.of(1900, 1, 1), null,
                AreaConocimiento.QUIMICA, "Síntesis B", List.of(aporteConId("aporte-1")));
        Cientifico c3 = new Cientifico("id-2", "Nombre A", "Nac A", NACIMIENTO, null,
                AreaConocimiento.FISICA, "Síntesis A", List.of());

        assertEquals(c1, c2);
        assertEquals(c1.hashCode(), c2.hashCode());
        assertNotEquals(c1, c3);
    }
}
