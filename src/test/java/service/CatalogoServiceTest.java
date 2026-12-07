package service;

import exception.CientificoNoEncontradoException;
import exception.IdDuplicadoException;
import exception.ValidacionException;
import model.AporteCientifico;
import model.AreaConocimiento;
import model.Cientifico;
import model.TipoAporte;
import org.junit.jupiter.api.Test;
import repository.CientificoRepository;
import repository.InMemoryCientificoRepository;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class CatalogoServiceTest {

    private static final LocalDate NACIMIENTO = LocalDate.of(1879, 3, 14);

    private static Cientifico cientifico(String id, String nombre, AreaConocimiento area,
                                         LocalDate nacimiento, AporteCientifico... aportes) {
        return new Cientifico(id, nombre, "Nacionalidad", nacimiento, null, area,
                "Síntesis de " + nombre, List.of(aportes));
    }

    private static AporteCientifico aporte(String id, TipoAporte tipo) {
        return new AporteCientifico(id, "Título " + id, "Descripción " + id, 1905, tipo);
    }

    private CatalogoService servicioConUnCientifico() {
        CatalogoService service = new CatalogoService(new InMemoryCientificoRepository());
        service.registrar(cientifico("id-1", "Albert Einstein", AreaConocimiento.FISICA, NACIMIENTO));
        return service;
    }

    @Test
    void constructor_repositorioNulo_lanzaValidacionException() {
        assertThrows(ValidacionException.class, () -> new CatalogoService(null));
    }

    @Test
    void registrar_valido_loAlmacena() {
        CatalogoService service = new CatalogoService(new InMemoryCientificoRepository());
        Cientifico einstein = cientifico("id-1", "Albert Einstein", AreaConocimiento.FISICA, NACIMIENTO);

        service.registrar(einstein);

        assertEquals(einstein, service.obtenerPorId("id-1"));
        assertEquals(1, service.listarTodos().size());
    }

    @Test
    void registrar_nulo_lanzaValidacionException() {
        CatalogoService service = new CatalogoService(new InMemoryCientificoRepository());

        assertThrows(ValidacionException.class, () -> service.registrar(null));
    }

    @Test
    void registrar_conIdDuplicado_lanzaIdDuplicadoException() {
        CatalogoService service = servicioConUnCientifico();
        Cientifico mismoId = cientifico("id-1", "Otro nombre", AreaConocimiento.QUIMICA, NACIMIENTO);

        assertThrows(IdDuplicadoException.class, () -> service.registrar(mismoId));
    }

    @Test
    void obtenerPorId_inexistente_lanzaCientificoNoEncontradoException() {
        CatalogoService service = servicioConUnCientifico();

        assertThrows(CientificoNoEncontradoException.class, () -> service.obtenerPorId("no-existe"));
    }

    @Test
    void actualizar_existente_reemplazaElRegistro() {
        CatalogoService service = servicioConUnCientifico();
        Cientifico actualizado = cientifico("id-1", "Albert Einstein (actualizado)",
                AreaConocimiento.FISICA, NACIMIENTO);

        service.actualizar(actualizado);

        assertEquals("Albert Einstein (actualizado)", service.obtenerPorId("id-1").getNombreCompleto());
    }

    @Test
    void actualizar_inexistente_lanzaCientificoNoEncontradoException() {
        CatalogoService service = servicioConUnCientifico();
        Cientifico fantasma = cientifico("id-2", "Fantasma", AreaConocimiento.OTRA, NACIMIENTO);

        assertThrows(CientificoNoEncontradoException.class, () -> service.actualizar(fantasma));
    }

    @Test
    void eliminar_existente_loBorra() {
        CatalogoService service = servicioConUnCientifico();

        service.eliminar("id-1");

        assertTrue(service.listarTodos().isEmpty());
    }

    @Test
    void eliminar_inexistente_lanzaCientificoNoEncontradoException() {
        CatalogoService service = servicioConUnCientifico();

        assertThrows(CientificoNoEncontradoException.class, () -> service.eliminar("no-existe"));
    }

    @Test
    void agregarAporte_valido_loRegistraEnElCientifico() {
        CatalogoService service = servicioConUnCientifico();
        AporteCientifico relatividad = aporte("aporte-1", TipoAporte.TEORIA);

        service.agregarAporte("id-1", relatividad);

        assertEquals(List.of(relatividad), service.obtenerPorId("id-1").getAportes());
    }

    @Test
    void agregarAporte_cientificoInexistente_lanzaCientificoNoEncontradoException() {
        CatalogoService service = servicioConUnCientifico();

        assertThrows(CientificoNoEncontradoException.class,
                () -> service.agregarAporte("no-existe", aporte("aporte-1", TipoAporte.TEORIA)));
    }

    @Test
    void agregarAporte_conIdDuplicado_lanzaValidacionException() {
        CatalogoService service = servicioConUnCientifico();
        service.agregarAporte("id-1", aporte("aporte-1", TipoAporte.TEORIA));

        assertThrows(ValidacionException.class,
                () -> service.agregarAporte("id-1", aporte("aporte-1", TipoAporte.INVENTO)));
    }

    @Test
    void removerAporte_existente_loElimina() {
        CatalogoService service = servicioConUnCientifico();
        service.agregarAporte("id-1", aporte("aporte-1", TipoAporte.TEORIA));

        service.removerAporte("id-1", "aporte-1");

        assertTrue(service.obtenerPorId("id-1").getAportes().isEmpty());
    }

    @Test
    void removerAporte_cientificoInexistente_lanzaCientificoNoEncontradoException() {
        CatalogoService service = servicioConUnCientifico();

        assertThrows(CientificoNoEncontradoException.class,
                () -> service.removerAporte("no-existe", "aporte-1"));
    }

    @Test
    void removerAporte_aporteInexistente_lanzaCientificoNoEncontradoException() {
        CatalogoService service = servicioConUnCientifico();

        assertThrows(CientificoNoEncontradoException.class,
                () -> service.removerAporte("id-1", "no-existe"));
    }

    @Test
    void buscarPorTexto_ignoraMayusculasYCoincideParcialmente() {
        CatalogoService service = new CatalogoService(new InMemoryCientificoRepository());
        service.registrar(cientifico("id-1", "Marie Curie", AreaConocimiento.QUIMICA, NACIMIENTO));
        service.registrar(cientifico("id-2", "Albert Einstein", AreaConocimiento.FISICA, NACIMIENTO));

        List<Cientifico> resultado = service.buscarPorTexto("CURIE");

        assertEquals(1, resultado.size());
        assertEquals("id-1", resultado.get(0).getId());
    }

    @Test
    void buscarPorTexto_vacioONulo_devuelveTodos() {
        CatalogoService service = servicioConUnCientifico();

        assertEquals(1, service.buscarPorTexto("").size());
        assertEquals(1, service.buscarPorTexto(null).size());
    }

    @Test
    void filtrarPorArea_devuelveSoloCoincidentes() {
        CatalogoService service = new CatalogoService(new InMemoryCientificoRepository());
        service.registrar(cientifico("id-1", "Marie Curie", AreaConocimiento.QUIMICA, NACIMIENTO));
        service.registrar(cientifico("id-2", "Albert Einstein", AreaConocimiento.FISICA, NACIMIENTO));

        List<Cientifico> resultado = service.filtrarPorArea(AreaConocimiento.FISICA);

        assertEquals(1, resultado.size());
        assertEquals("id-2", resultado.get(0).getId());
    }

    @Test
    void filtrarPorArea_nula_lanzaValidacionException() {
        CatalogoService service = servicioConUnCientifico();

        assertThrows(ValidacionException.class, () -> service.filtrarPorArea(null));
    }

    @Test
    void filtrarPorTipoAporte_devuelveCientificosConAlMenosUnAporteDeEseTipo() {
        CatalogoService service = new CatalogoService(new InMemoryCientificoRepository());
        service.registrar(cientifico("id-1", "Marie Curie", AreaConocimiento.QUIMICA, NACIMIENTO,
                aporte("a-1", TipoAporte.INVENTO), aporte("a-2", TipoAporte.PUBLICACION)));
        service.registrar(cientifico("id-2", "Albert Einstein", AreaConocimiento.FISICA, NACIMIENTO,
                aporte("a-3", TipoAporte.TEORIA)));

        List<Cientifico> resultado = service.filtrarPorTipoAporte(TipoAporte.TEORIA);

        assertEquals(1, resultado.size());
        assertEquals("id-2", resultado.get(0).getId());
    }

    @Test
    void filtrarPorRangoFechas_esInclusivoSobreNacimiento() {
        CatalogoService service = new CatalogoService(new InMemoryCientificoRepository());
        service.registrar(cientifico("id-1", "Antiguo", AreaConocimiento.OTRA, LocalDate.of(1800, 1, 1)));
        service.registrar(cientifico("id-2", "Limite inferior", AreaConocimiento.OTRA, LocalDate.of(1900, 1, 1)));
        service.registrar(cientifico("id-3", "Dentro", AreaConocimiento.OTRA, LocalDate.of(1950, 6, 15)));
        service.registrar(cientifico("id-4", "Limite superior", AreaConocimiento.OTRA, LocalDate.of(2000, 12, 31)));
        service.registrar(cientifico("id-5", "Futuro", AreaConocimiento.OTRA, LocalDate.of(2001, 1, 1)));

        List<Cientifico> resultado = service.filtrarPorRangoFechas(
                LocalDate.of(1900, 1, 1), LocalDate.of(2000, 12, 31));

        assertEquals(List.of("id-2", "id-3", "id-4"),
                resultado.stream().map(Cientifico::getId).toList());
    }

    @Test
    void filtrarPorRangoFechas_rangoInvalido_lanzaValidacionException() {
        CatalogoService service = servicioConUnCientifico();

        assertThrows(ValidacionException.class,
                () -> service.filtrarPorRangoFechas(LocalDate.of(2000, 1, 1), LocalDate.of(1900, 1, 1)));
    }

    @Test
    void filtrarPorRangoFechas_fechasNulas_lanzaValidacionException() {
        CatalogoService service = servicioConUnCientifico();

        assertThrows(ValidacionException.class,
                () -> service.filtrarPorRangoFechas(null, LocalDate.of(2000, 1, 1)));
        assertThrows(ValidacionException.class,
                () -> service.filtrarPorRangoFechas(LocalDate.of(1900, 1, 1), null));
    }

    @Test
    void rendimiento_insercionYConsultasDe10kRegistros_menosDe200ms() {
        CatalogoService calentamiento = new CatalogoService(new InMemoryCientificoRepository());
        cargar(calentamiento, 0, 1_000);
        calentamiento.buscarPorTexto("APELLIDO-999");
        calentamiento.filtrarPorArea(AreaConocimiento.FISICA);
        calentamiento.filtrarPorTipoAporte(TipoAporte.TEORIA);
        calentamiento.filtrarPorRangoFechas(LocalDate.of(1900, 1, 1), LocalDate.of(2000, 12, 31));

        CatalogoService service = new CatalogoService(new InMemoryCientificoRepository());

        long inicio = System.nanoTime();
        cargar(service, 0, 10_000);
        List<Cientifico> porTexto = service.buscarPorTexto("APELLIDO-9999");
        List<Cientifico> porArea = service.filtrarPorArea(AreaConocimiento.FISICA);
        List<Cientifico> porTipo = service.filtrarPorTipoAporte(TipoAporte.TEORIA);
        List<Cientifico> porFechas = service.filtrarPorRangoFechas(
                LocalDate.of(1900, 1, 1), LocalDate.of(2000, 12, 31));
        long milisegundos = (System.nanoTime() - inicio) / 1_000_000;
        System.out.println("Benchmark 10.000 registros (inserción + consultas): " + milisegundos + " ms");

        assertAll(
                () -> assertTrue(milisegundos < 200,
                        "Inserción + consultas de 10.000 registros tardaron " + milisegundos + " ms"),
                () -> assertEquals(1, porTexto.size()),
                () -> assertFalse(porArea.isEmpty()),
                () -> assertFalse(porTipo.isEmpty()),
                () -> assertEquals(10_000, porFechas.size())
        );
    }

    private static void cargar(CatalogoService service, int desde, int cantidad) {
        for (int i = desde; i < desde + cantidad; i++) {
            service.registrar(new Cientifico("id-" + i, "Nombre APELLIDO-" + i, "Nacionalidad",
                    LocalDate.of(1900 + (i % 100), 1 + (i % 12), 1 + (i % 28)), null,
                    AreaConocimiento.values()[i % AreaConocimiento.values().length],
                    "Síntesis " + i,
                    List.of(new AporteCientifico("aporte-" + i, "Título " + i, "Descripción " + i,
                            1950 + (i % 70), TipoAporte.values()[i % TipoAporte.values().length]))));
        }
    }
}
