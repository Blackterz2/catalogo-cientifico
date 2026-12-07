package service;

import model.AporteCientifico;
import model.AreaConocimiento;
import model.Cientifico;
import model.TipoAporte;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import repository.JsonCientificoRepository;

import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Regresión de persistencia: los cambios hechos sobre un científico a través
 * del servicio deben sobrevivir a una recarga desde disco con el repositorio
 * JSON real.
 */
class CatalogoServicePersistenciaTest {

    @TempDir
    Path tempDir;

    private static Cientifico cientificoBase() {
        return new Cientifico("cientifico-1", "Albert Einstein", "Alemana",
                LocalDate.of(1879, 3, 14), null, AreaConocimiento.FISICA,
                "Físico teórico.", List.of());
    }

    private static AporteCientifico aporte(String id) {
        return new AporteCientifico(id, "Título " + id, "Descripción " + id, 1905, TipoAporte.TEORIA);
    }

    @Test
    void agregarAporte_sobreviveARecargaDesdeDisco() {
        Path archivo = tempDir.resolve("catalogo.json");
        CatalogoService service = new CatalogoService(new JsonCientificoRepository(archivo));
        service.registrar(cientificoBase());

        service.agregarAporte("cientifico-1", aporte("aporte-1"));

        CatalogoService recargado = new CatalogoService(new JsonCientificoRepository(archivo));
        List<AporteCientifico> aportes = recargado.obtenerPorId("cientifico-1").getAportes();
        assertEquals(1, aportes.size());
        assertEquals("aporte-1", aportes.get(0).getId());
        assertEquals("Título aporte-1", aportes.get(0).getTitulo());
    }

    @Test
    void removerAporte_sobreviveARecargaDesdeDisco() {
        Path archivo = tempDir.resolve("catalogo.json");
        CatalogoService service = new CatalogoService(new JsonCientificoRepository(archivo));
        service.registrar(cientificoBase());
        service.agregarAporte("cientifico-1", aporte("aporte-1"));
        service.agregarAporte("cientifico-1", aporte("aporte-2"));

        service.removerAporte("cientifico-1", "aporte-1");

        CatalogoService recargado = new CatalogoService(new JsonCientificoRepository(archivo));
        List<AporteCientifico> aportes = recargado.obtenerPorId("cientifico-1").getAportes();
        assertEquals(1, aportes.size());
        assertEquals("aporte-2", aportes.get(0).getId());
    }
}
