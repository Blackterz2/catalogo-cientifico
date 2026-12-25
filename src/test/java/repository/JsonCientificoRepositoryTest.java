package repository;

import exception.CatalogoException;
import model.Cientifico;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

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
    void cargar_jsonLegadoSinUrlReferencia_quedaNull() throws IOException {
        Files.writeString(archivo(), """
                [ {
                  "id" : "legado-1",
                  "nombreCompleto" : "Ada Lovelace",
                  "nacionalidad" : "Británica",
                  "fechaNacimiento" : "1815-12-10",
                  "fechaDefuncion" : "1852-11-27",
                  "areaPrincipal" : "MATEMATICAS",
                  "sintesisBiografica" : "Pionera de la programación.",
                  "aportes" : [ ]
                } ]
                """, java.nio.charset.StandardCharsets.UTF_8);

        JsonCientificoRepository repositorio = new JsonCientificoRepository(archivo());

        Cientifico legado = repositorio.buscarPorId("legado-1").orElseThrow();
        assertNull(legado.getUrlReferencia());
        assertEquals("Ada Lovelace", legado.getNombreCompleto());
    }

    @Test
    void cargar_conRegistroNulo_lanzaCatalogoException() throws IOException {
        Files.writeString(archivo(), "[null]");

        assertThrows(CatalogoException.class, () -> new JsonCientificoRepository(archivo()));
    }

    @Test
    void cargar_conJsonNull_lanzaCatalogoException() throws IOException {
        Files.writeString(archivo(), "null");

        assertThrows(CatalogoException.class, () -> new JsonCientificoRepository(archivo()));
    }

    @Test
    void cargar_conIdsDuplicados_lanzaCatalogoException() throws IOException {
        Cientifico einstein = TestFixtures.einstein();
        MapperFactory.crear().writeValue(archivo().toFile(), List.of(einstein, einstein));

        assertThrows(CatalogoException.class, () -> new JsonCientificoRepository(archivo()));
    }

    @Test
    void guardar_siFallaLaEscrituraTemporal_noCorrompeElCatalogoExistente() throws IOException {
        JsonCientificoRepository repositorio = new JsonCientificoRepository(archivo());
        repositorio.guardar(TestFixtures.einstein());
        Path temporal = archivo().resolveSibling(archivo().getFileName() + ".tmp");
        Files.createDirectory(temporal);

        assertThrows(CatalogoException.class, () -> repositorio.guardar(TestFixtures.curie()));

        JsonCientificoRepository recargado = new JsonCientificoRepository(archivo());
        assertEquals(1, recargado.listarTodos().size());
        TestFixtures.assertCientificoIgual(TestFixtures.einstein(),
                recargado.buscarPorId("cientifico-1").orElseThrow());
        assertTrue(recargado.buscarPorId("cientifico-2").isEmpty());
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
