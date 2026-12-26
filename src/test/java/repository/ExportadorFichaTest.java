package repository;

import model.Cientifico;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ExportadorFichaTest {

    @TempDir
    Path tempDir;

    @Test
    void exportar_generaFichaTxtYJson() throws IOException {
        Cientifico einstein = TestFixtures.einstein();

        List<Path> generados = new ExportadorFicha().exportar(einstein, tempDir);

        assertEquals(2, generados.size());

        Path txt = tempDir.resolve("ficha-cientifico-1.txt");
        Path json = tempDir.resolve("ficha-cientifico-1.json");
        assertTrue(Files.exists(txt), "debe existir la ficha .txt");
        assertTrue(Files.exists(json), "debe existir la ficha .json");

        String contenido = Files.readString(txt, java.nio.charset.StandardCharsets.UTF_8);
        assertTrue(contenido.contains("FICHA CIENTÍFICA"));
        assertTrue(contenido.contains("[ DATOS BIOGRÁFICOS ]"));
        assertTrue(contenido.contains("[ APORTES CIENTÍFICOS ]"));
        assertTrue(contenido.contains("Albert Einstein"));
        assertTrue(contenido.contains("Referencia: https://es.wikipedia.org/wiki/Albert_Einstein"));
        assertTrue(contenido.contains("Física"));
        assertTrue(contenido.contains("Teoría de la Relatividad"));
        assertTrue(contenido.contains("1905"));

        Cientifico releido = MapperFactory.crear().readValue(json.toFile(), Cientifico.class);
        TestFixtures.assertCientificoIgual(einstein, releido);
    }

    @Test
    void exportar_escribeElTxtEnUtf8_conTildesYEnie() throws IOException {
        Cientifico cientifico = new Cientifico("cientifico-3", "José Muñoz", "Española",
                java.time.LocalDate.of(1950, 5, 20), null, model.AreaConocimiento.FISICA,
                "Investigación sobre física cuántica.", List.of());

        List<Path> generados = new ExportadorFicha().exportar(cientifico, tempDir);

        Path txt = generados.get(0);
        String contenido = Files.readString(txt, java.nio.charset.StandardCharsets.UTF_8);
        assertTrue(contenido.contains("José Muñoz"));
        assertTrue(contenido.contains("Española"));
        assertTrue(contenido.contains("cuántica"));
        assertFalse(contenido.contains("Referencia:"));
    }

    @Test
    void exportar_cientificoNulo_lanzaCatalogoException() {
        assertThrows(exception.CatalogoException.class,
                () -> new ExportadorFicha().exportar(null, tempDir));
    }
}
