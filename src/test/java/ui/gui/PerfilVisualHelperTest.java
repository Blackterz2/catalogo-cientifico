package ui.gui;

import model.AporteCientifico;
import model.AreaConocimiento;
import model.Cientifico;
import model.TipoAporte;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class PerfilVisualHelperTest {

    private static Cientifico cientifico(LocalDate nacimiento, LocalDate defuncion,
                                         AporteCientifico... aportes) {
        return new Cientifico("cientifico-1", "Gerardo Rondón", "Venezolana", nacimiento,
                defuncion, AreaConocimiento.BIOLOGIA, "Síntesis", List.of(aportes));
    }

    private static AporteCientifico aporte(String titulo, int anio, TipoAporte tipo) {
        return new AporteCientifico(titulo, "Descripción de " + titulo, anio, tipo);
    }

    @Test
    void extraerIniciales_dosPalabras_primeraYUltima() {
        assertEquals("GR", PerfilVisualHelper.extraerIniciales("Gerardo Rondon"));
    }

    @Test
    void extraerIniciales_ignoraTitulosComoDr() {
        assertEquals("JC", PerfilVisualHelper.extraerIniciales("Dr. Jacinto Convit"));
    }

    @Test
    void extraerIniciales_unaSolaPalabra_unaLetra() {
        assertEquals("A", PerfilVisualHelper.extraerIniciales("Aristóteles"));
    }

    @Test
    void extraerIniciales_nombreVacioONulo_cadenaVacia() {
        assertEquals("", PerfilVisualHelper.extraerIniciales("   "));
        assertEquals("", PerfilVisualHelper.extraerIniciales(null));
    }

    @Test
    void extraerIniciales_conAcento_conservaLaMayusculaAcentuada() {
        assertEquals("ÉZ", PerfilVisualHelper.extraerIniciales("émile zola"));
    }

    @Test
    void formatearEstadoYEdad_vigente_calculaEdadActual() {
        PerfilVisualHelper.EstadoYEdad resultado = PerfilVisualHelper.formatearEstadoYEdad(
                LocalDate.of(2000, 1, 1), null, LocalDate.of(2026, 12, 7));

        assertEquals(new PerfilVisualHelper.EstadoYEdad("Vigente", 26), resultado);
    }

    @Test
    void formatearEstadoYEdad_fallecido_calculaEdadAlFallecer() {
        PerfilVisualHelper.EstadoYEdad resultado = PerfilVisualHelper.formatearEstadoYEdad(
                LocalDate.of(1879, 3, 14), LocalDate.of(1955, 4, 18), LocalDate.of(2026, 12, 7));

        assertEquals(new PerfilVisualHelper.EstadoYEdad("Fallecido", 76), resultado);
    }

    @Test
    void formatearEstadoYEdad_cumpleanosPendiente_noSumaElAnio() {
        PerfilVisualHelper.EstadoYEdad resultado = PerfilVisualHelper.formatearEstadoYEdad(
                LocalDate.of(2000, 6, 15), null, LocalDate.of(2026, 6, 14));

        assertEquals(25, resultado.edad());
    }

    @Test
    void formatearEstadoYEdad_defuncionAntesDelCumpleanos() {
        PerfilVisualHelper.EstadoYEdad resultado = PerfilVisualHelper.formatearEstadoYEdad(
                LocalDate.of(2000, 6, 15), LocalDate.of(2020, 6, 14), LocalDate.of(2026, 12, 7));

        assertEquals(19, resultado.edad());
    }

    @Test
    void construirHitosCronologicos_ordenaNacimientoAportesYDefuncion() {
        Cientifico cientifico = cientifico(LocalDate.of(1879, 3, 14), LocalDate.of(1955, 4, 18),
                aporte("Relatividad", 1905, TipoAporte.TEORIA),
                aporte("Premio Nobel", 1921, TipoAporte.PUBLICACION),
                aporte("Efecto fotoeléctrico", 1905, TipoAporte.POSTULADO));

        List<PerfilVisualHelper.Hito> hitos = PerfilVisualHelper.construirHitosCronologicos(cientifico);

        assertEquals(5, hitos.size());
        assertEquals(PerfilVisualHelper.TipoHito.NACIMIENTO, hitos.get(0).tipo());
        assertEquals(1905, hitos.get(1).anio());
        assertEquals("Relatividad", hitos.get(1).titulo());
        assertEquals(1905, hitos.get(2).anio());
        assertEquals("Efecto fotoeléctrico", hitos.get(2).titulo());
        assertEquals(1921, hitos.get(3).anio());
        assertEquals(PerfilVisualHelper.TipoHito.DEFUNCION, hitos.get(4).tipo());
    }

    @Test
    void construirHitosCronologicos_sinAportesNiDefuncion_soloNacimiento() {
        List<PerfilVisualHelper.Hito> hitos = PerfilVisualHelper.construirHitosCronologicos(
                cientifico(LocalDate.of(1990, 5, 20), null));

        assertEquals(1, hitos.size());
        assertEquals(PerfilVisualHelper.TipoHito.NACIMIENTO, hitos.get(0).tipo());
        assertEquals(1990, hitos.get(0).anio());
    }

    @Test
    void formatearCantidadAportes_singularYPlural() {
        assertEquals("0 aportes", PerfilVisualHelper.formatearCantidadAportes(0));
        assertEquals("1 aporte", PerfilVisualHelper.formatearCantidadAportes(1));
        assertEquals("2 aportes", PerfilVisualHelper.formatearCantidadAportes(2));
    }

    @Test
    void formatearCantidadCientificos_singularYPlural() {
        assertEquals("0 científicos", PerfilVisualHelper.formatearCantidadCientificos(0));
        assertEquals("1 científico", PerfilVisualHelper.formatearCantidadCientificos(1));
        assertEquals("3 científicos", PerfilVisualHelper.formatearCantidadCientificos(3));
    }

    @Test
    void abreviarId_largo_cortaConElipsis() {
        assertEquals("12345678…", PerfilVisualHelper.abreviarId("12345678-90ab-cdef"));
    }

    @Test
    void abreviarId_corto_loDevuelveIgual() {
        assertEquals("abc", PerfilVisualHelper.abreviarId("abc"));
    }
}
