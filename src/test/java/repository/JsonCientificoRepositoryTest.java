package repository;

import exception.CatalogoException;
import model.Cientifico;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class JsonCientificoRepositoryTest {

    @TempDir
    Path tempDir;

    private Path archivo() {
        return tempDir.resolve("catalogo.json");
    }

    @Test
    void archivoInexistente_iniciaVacio() {
        JsonCientificoRepository repositorio = new JsonCientificoRepository(archivo());

        assertTrue(repositorio.listarTodos().isEmpty());
    }

    @Test
    void guardar_persisteYRecargaConIntegridadTotal() {
        JsonCientificoRepository repositorio = new JsonCientificoRepository(archivo());
        Cientifico einstein = TestFixtures.einstein();
        Cientifico curie = TestFixtures.curie();

        repositorio.guardar(einstein);
        repositorio.guardar(curie);

        JsonCientificoRepository recargado = new JsonCientificoRepository(archivo());
        assertEquals(2, recargado.listarTodos().size());
        TestFixtures.assertCientificoIgual(einstein, recargado.buscarPorId(einstein.getId()).orElseThrow());
        TestFixtures.assertCientificoIgual(curie, recargado.buscarPorId(curie.getId()).orElseThrow());
    }

    @Test
    void guardar_mismoId_reemplazaElRegistro() {
        JsonCientificoRepository repositorio = new JsonCientificoRepository(archivo());
        repositorio.guardar(TestFixtures.einstein());

        Cientifico actualizado = new Cientifico("cientifico-1", "Albert Einstein (actualizado)",
                "Alemana", TestFixtures.einstein().getFechaNacimiento(), null,
                model.AreaConocimiento.FISICA, "Síntesis actualizada.", java.util.List.of());
        repositorio.guardar(actualizado);

        JsonCientificoRepository recargado = new JsonCientificoRepository(archivo());
        assertEquals(1, recargado.listarTodos().size());
        TestFixtures.assertCientificoIgual(actualizado, recargado.buscarPorId("cientifico-1").orElseThrow());
    }

    @Test
    void eliminarPorId_persisteElCambio() {
        JsonCientificoRepository repositorio = new JsonCientificoRepository(archivo());
        repositorio.guardar(TestFixtures.einstein());
        repositorio.guardar(TestFixtures.curie());

        repositorio.eliminarPorId("cientifico-1");

        JsonCientificoRepository recargado = new JsonCientificoRepository(archivo());
        assertEquals(1, recargado.listarTodos().size());
        assertTrue(recargado.buscarPorId("cientifico-1").isEmpty());
        assertTrue(recargado.existePorId("cientifico-2"));
    }

    @Test
    void archivoConJsonInvalido_lanzaCatalogoException() throws IOException {
        Files.writeString(archivo(), "{ esto no es json valido");

        assertThrows(CatalogoException.class, () -> new JsonCientificoRepository(archivo()));
    }

    @Test
    void respaldar_copiaElCatalogoEnElDirectorioIndicado() {
        JsonCientificoRepository repositorio = new JsonCientificoRepository(archivo());
        repositorio.guardar(TestFixtures.einstein());
        Path directorioRespaldo = tempDir.resolve("backup");

        Path respaldo = repositorio.respaldar(directorioRespaldo);

        assertTrue(Files.exists(respaldo));
        assertEquals(directorioRespaldo, respaldo.getParent());
        JsonCientificoRepository desdeRespaldo = new JsonCientificoRepository(respaldo);
        TestFixtures.assertCientificoIgual(TestFixtures.einstein(),
                desdeRespaldo.buscarPorId("cientifico-1").orElseThrow());
    }

    @Test
    void respaldar_sinCatalogoGuardado_lanzaCatalogoException() {
        JsonCientificoRepository repositorio = new JsonCientificoRepository(archivo());

        assertThrows(CatalogoException.class, () -> repositorio.respaldar(tempDir.resolve("backup")));
    }
}
