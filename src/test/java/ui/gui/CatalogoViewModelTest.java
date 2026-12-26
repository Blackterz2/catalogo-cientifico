package ui.gui;

import model.AporteCientifico;
import model.AreaConocimiento;
import model.Cientifico;
import model.TipoAporte;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import repository.InMemoryCientificoRepository;
import service.CatalogoService;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class CatalogoViewModelTest {

    private CatalogoService service;
    private CatalogoViewModel modelo;

    private static Cientifico cientifico(String id, String nombre, AreaConocimiento area,
                                         AporteCientifico... aportes) {
        return new Cientifico(id, nombre, "Nacionalidad", LocalDate.of(1900, 1, 1), null,
                area, "Síntesis", List.of(aportes));
    }

    @BeforeEach
    void setUp() {
        service = new CatalogoService(new InMemoryCientificoRepository());
        service.registrar(cientifico("id-1", "Marie Curie", AreaConocimiento.QUIMICA));
        service.registrar(cientifico("id-2", "Albert Einstein", AreaConocimiento.FISICA,
                new AporteCientifico("a-1", "Relatividad", "Descripción", 1905, TipoAporte.TEORIA)));
        service.registrar(cientifico("id-3", "Isaac Newton", AreaConocimiento.FISICA));
        modelo = new CatalogoViewModel(service);
    }

    @Test
    void cargaInicial_exponeTodosLosRegistros() {
        assertEquals(3, modelo.total());
        assertEquals(3, modelo.visibles());
        assertEquals(3, modelo.getTableModel().getRowCount());
    }

    @Test
    void filtroPorTexto_esCaseInsensitiveYPorNombre() {
        modelo.setTextoFiltro("CURIE");

        assertEquals(1, modelo.visibles());
        assertEquals(3, modelo.total());
        assertEquals("Marie Curie", modelo.getTableModel().getCientificoAt(0).getNombreCompleto());
    }

    @Test
    void filtroPorArea_limitaResultados() {
        modelo.setAreaFiltro(AreaConocimiento.FISICA);

        assertEquals(2, modelo.visibles());
    }

    @Test
    void textoYArea_seCombinan() {
        modelo.setAreaFiltro(AreaConocimiento.FISICA);
        modelo.setTextoFiltro("einstein");

        assertEquals(1, modelo.visibles());
        assertEquals("id-2", modelo.getTableModel().getCientificoAt(0).getId());
    }

    @Test
    void filtroPorTexto_tambienCoincideConIdAreaYAporte() {
        modelo.setTextoFiltro("id-3");
        assertEquals(1, modelo.visibles());

        modelo.setTextoFiltro("física");
        assertEquals(2, modelo.visibles());

        modelo.setTextoFiltro("relatividad");
        assertEquals(1, modelo.visibles());
        assertEquals("id-2", modelo.getTableModel().getCientificoAt(0).getId());
    }

    @Test
    void limpiarFiltros_vuelveAMostrarTodos() {
        modelo.setTextoFiltro("curie");
        modelo.setAreaFiltro(AreaConocimiento.FISICA);

        modelo.setTextoFiltro("");
        modelo.setAreaFiltro(null);

        assertEquals(3, modelo.visibles());
    }

    @Test
    void filtroQueDejaFueraLaSeleccion_laLimpia() {
        modelo.seleccionar(0);
        assertNotNull(modelo.getSeleccionado());

        modelo.setTextoFiltro("zzz");

        assertNull(modelo.getSeleccionado());
    }

    @Test
    void rolInicial_esInvestigadorYFallaCerrado() {
        modelo.seleccionar(0);

        assertEquals(RolUsuario.INVESTIGADOR, modelo.getRol());
        assertFalse(modelo.puedeCrear());
        assertFalse(modelo.puedeActualizar());
        assertFalse(modelo.puedeEliminar());
        assertFalse(modelo.puedeAgregarAporte());
        assertFalse(modelo.puedeRemoverAporte());
        assertTrue(modelo.puedeExportar());
    }

    @Test
    void rolAdministrador_conSeleccion_habilitaEscritura() {
        modelo.setRol(RolUsuario.ADMINISTRADOR);
        modelo.seleccionar(0);

        assertEquals(RolUsuario.ADMINISTRADOR, modelo.getRol());
        assertTrue(modelo.puedeCrear());
        assertTrue(modelo.puedeActualizar());
        assertTrue(modelo.puedeEliminar());
        assertTrue(modelo.puedeAgregarAporte());
        assertTrue(modelo.puedeExportar());
    }

    @Test
    void rolInvestigador_deshabilitaEscrituraPeroPermiteExportar() {
        modelo.seleccionar(0);

        modelo.setRol(RolUsuario.INVESTIGADOR);

        assertFalse(modelo.puedeCrear());
        assertFalse(modelo.puedeActualizar());
        assertFalse(modelo.puedeEliminar());
        assertFalse(modelo.puedeAgregarAporte());
        assertFalse(modelo.puedeRemoverAporte());
        assertTrue(modelo.puedeExportar());
    }

    @Test
    void sinSeleccion_noHayAccionesSobreRegistro() {
        modelo.setRol(RolUsuario.ADMINISTRADOR);
        assertTrue(modelo.puedeCrear());
        assertFalse(modelo.puedeActualizar());
        assertFalse(modelo.puedeEliminar());
        assertFalse(modelo.puedeAgregarAporte());
        assertFalse(modelo.puedeRemoverAporte());
        assertFalse(modelo.puedeExportar());
    }

    @Test
    void puedeRemoverAporte_soloSiElSeleccionadoTieneAportes() {
        modelo.setRol(RolUsuario.ADMINISTRADOR);
        modelo.setTextoFiltro("newton");
        modelo.seleccionar(0);
        assertFalse(modelo.puedeRemoverAporte());

        modelo.setTextoFiltro("einstein");
        modelo.seleccionar(0);
        assertTrue(modelo.puedeRemoverAporte());
    }

    @Test
    void recargar_reflejaCambiosDelServicioYConservaFiltros() {
        modelo.setTextoFiltro("curie");
        service.registrar(cientifico("id-4", "Marie Curie II", AreaConocimiento.QUIMICA));

        modelo.recargar();

        assertEquals(4, modelo.total());
        assertEquals(2, modelo.visibles());
    }

    @Test
    void seleccionarFilaFueraDeRango_limpiaLaSeleccion() {
        modelo.seleccionar(0);
        modelo.seleccionar(99);

        assertNull(modelo.getSeleccionado());
    }

    @Test
    void ocupado_deshabilitaTodasLasAccionesPeseASeleccionRolYFiltro() {
        modelo.seleccionar(0);
        modelo.setOcupado(true);

        modelo.setRol(RolUsuario.ADMINISTRADOR);
        modelo.setTextoFiltro("einstein");
        modelo.seleccionar(0);

        assertTrue(modelo.estaOcupado());
        assertFalse(modelo.puedeCrear());
        assertFalse(modelo.puedeActualizar());
        assertFalse(modelo.puedeEliminar());
        assertFalse(modelo.puedeAgregarAporte());
        assertFalse(modelo.puedeRemoverAporte());
        assertFalse(modelo.puedeExportar());
    }

    @Test
    void seleccionarPrimero_conCatalogoNoVacio_seleccionaElPrimerVisible() {
        modelo.seleccionarPrimero();

        assertNotNull(modelo.getSeleccionado());
        assertEquals("id-1", modelo.getSeleccionado().getId());
    }

    @Test
    void seleccionarPrimero_respetaElFiltroActivo() {
        modelo.setTextoFiltro("einstein");

        modelo.seleccionarPrimero();

        assertNotNull(modelo.getSeleccionado());
        assertEquals("id-2", modelo.getSeleccionado().getId());
    }

    @Test
    void seleccionarPrimero_conCatalogoVacio_quedaSinSeleccion() {
        CatalogoService vacio = new CatalogoService(new InMemoryCientificoRepository());
        CatalogoViewModel modeloVacio = new CatalogoViewModel(vacio);

        modeloVacio.seleccionarPrimero();

        assertNull(modeloVacio.getSeleccionado());
    }

    @Test
    void rolNulo_caeEnInvestigadorYSinEscritura() {
        modelo.seleccionar(0);

        modelo.setRol(null);

        assertEquals(RolUsuario.INVESTIGADOR, modelo.getRol());
        assertFalse(modelo.puedeCrear());
        assertFalse(modelo.puedeActualizar());
        assertTrue(modelo.puedeExportar());
    }

    @Test
    void alternarSesionConsultaYAdministrador_actualizaLaHabilitacion() {
        modelo.seleccionar(0);
        modelo.setRol(RolUsuario.INVESTIGADOR);
        assertFalse(modelo.puedeEliminar());

        modelo.setRol(RolUsuario.ADMINISTRADOR);
        assertEquals(RolUsuario.ADMINISTRADOR, modelo.getRol());
        assertTrue(modelo.puedeEliminar());
        assertTrue(modelo.puedeAgregarAporte());

        modelo.setRol(RolUsuario.INVESTIGADOR);
        assertEquals(RolUsuario.INVESTIGADOR, modelo.getRol());
        assertFalse(modelo.puedeEliminar());
    }

    @Test
    void alLiberarOcupado_seRestauraLaHabilitacionSegunElEstado() {
        modelo.setRol(RolUsuario.ADMINISTRADOR);
        modelo.seleccionar(0);
        modelo.setOcupado(true);

        modelo.setOcupado(false);

        assertFalse(modelo.estaOcupado());
        assertTrue(modelo.puedeCrear());
        assertTrue(modelo.puedeActualizar());
        assertTrue(modelo.puedeEliminar());
        assertTrue(modelo.puedeAgregarAporte());
        assertTrue(modelo.puedeExportar());
    }
}
