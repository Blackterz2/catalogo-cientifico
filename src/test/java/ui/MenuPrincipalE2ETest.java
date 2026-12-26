package ui;

import model.AreaConocimiento;
import model.Cientifico;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import repository.ExportadorFicha;
import repository.InMemoryCientificoRepository;
import service.CatalogoService;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;
import java.util.function.Supplier;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Pruebas end-to-end de los flujos de usuario: se alimenta la aplicación con
 * un guion de entrada y se verifica tanto la salida mostrada como el estado
 * resultante del catálogo.
 */
class MenuPrincipalE2ETest {

    @TempDir
    Path tempDir;

    private static CatalogoService nuevoServicio() {
        return new CatalogoService(new InMemoryCientificoRepository());
    }

    private static Cientifico cientificoBase() {
        return new Cientifico("cientifico-1", "Albert Einstein", "Alemana",
                LocalDate.of(1879, 3, 14), null, AreaConocimiento.FISICA, "Físico teórico.", List.of());
    }

    private static String ejecutar(String guion, CatalogoService service, ExportadorFicha exportador,
                                   Supplier<String> respaldo) {
        ByteArrayInputStream entrada = new ByteArrayInputStream(guion.getBytes(StandardCharsets.UTF_8));
        ByteArrayOutputStream salida = new ByteArrayOutputStream();
        PrintStream out = new PrintStream(salida, true, StandardCharsets.UTF_8);

        new MenuPrincipal(service, exportador, new Consola(entrada, out), respaldo).iniciar();

        return salida.toString(StandardCharsets.UTF_8);
    }

    @Test
    void flujoAdministrador_registraUnCientifico() {
        CatalogoService service = nuevoServicio();

        String salida = ejecutar("""
                1
                1
                Marie Curie
                Polaca
                1867-11-07

                2
                Pionera en radiactividad.
                0
                0
                """, service, new ExportadorFicha(), () -> "respaldo");

        assertEquals(1, service.listarTodos().size());
        Cientifico registrado = service.listarTodos().get(0);
        assertEquals("Marie Curie", registrado.getNombreCompleto());
        assertEquals(AreaConocimiento.QUIMICA, registrado.getAreaPrincipal());
        assertTrue(salida.contains("Marie Curie"));
        assertTrue(salida.contains("registrado"));
    }

    @Test
    void flujoAdministrador_eliminarExigeConfirmacion() {
        CatalogoService service = nuevoServicio();
        service.registrar(cientificoBase());

        String salida = ejecutar("""
                1
                4
                cientifico-1
                N
                4
                cientifico-1
                S
                0
                0
                """, service, new ExportadorFicha(), () -> "respaldo");

        assertTrue(service.listarTodos().isEmpty());
        assertTrue(salida.contains("cancelada"));
        assertTrue(salida.contains("eliminado"));
    }

    @Test
    void flujoAdministrador_actualizarConConfirmacionS_guardaCambios() {
        CatalogoService service = nuevoServicio();
        service.registrar(cientificoBase());

        String salida = ejecutar("""
                1
                3
                cientifico-1
                Albert Einstein II
                Alemana
                1879-03-14

                1
                Síntesis actualizada.
                S
                0
                0
                """, service, new ExportadorFicha(), () -> "respaldo");

        assertEquals("Albert Einstein II", service.obtenerPorId("cientifico-1").getNombreCompleto());
        assertTrue(salida.contains("actualizado"));
    }

    @Test
    void flujoAdministrador_actualizarConservaUrlReferencia() {
        CatalogoService service = nuevoServicio();
        service.registrar(new Cientifico("cientifico-1", "Albert Einstein", "Alemana",
                LocalDate.of(1879, 3, 14), null, AreaConocimiento.FISICA, "Físico teórico.",
                List.of(), "https://es.wikipedia.org/wiki/Albert_Einstein"));

        String salida = ejecutar("""
                1
                3
                cientifico-1
                Albert Einstein II
                Alemana
                1879-03-14

                1
                Síntesis actualizada.
                S
                0
                0
                """, service, new ExportadorFicha(), () -> "respaldo");

        Cientifico actualizado = service.obtenerPorId("cientifico-1");
        assertEquals("Albert Einstein II", actualizado.getNombreCompleto());
        assertEquals("https://es.wikipedia.org/wiki/Albert_Einstein",
                actualizado.getUrlReferencia());
        assertTrue(salida.contains("actualizado"));
    }

    @Test
    void flujoAdministrador_actualizarConCancelacionN_noGuardaCambios() {
        CatalogoService service = nuevoServicio();
        service.registrar(cientificoBase());

        String salida = ejecutar("""
                1
                3
                cientifico-1
                Albert Einstein II
                Alemana
                1879-03-14

                1
                Síntesis actualizada.
                N
                0
                0
                """, service, new ExportadorFicha(), () -> "respaldo");

        assertEquals("Albert Einstein", service.obtenerPorId("cientifico-1").getNombreCompleto());
        assertTrue(salida.contains("cancelada"));
    }

    @Test
    void flujoAdministrador_listadoLargoSePagina() {
        CatalogoService service = nuevoServicio();
        for (int i = 1; i <= 12; i++) {
            service.registrar(new Cientifico("id-" + i, "Científico " + i, "Nacionalidad",
                    LocalDate.of(1900, 1, 1), null, AreaConocimiento.OTRA, "Síntesis " + i, List.of()));
        }

        String salida = ejecutar("""
                1
                2
                n
                s
                0
                0
                """, service, new ExportadorFicha(), () -> "respaldo");

        assertTrue(salida.contains("Página 1 de 2 | Total: 12"));
        assertTrue(salida.contains("Página 2 de 2"));
    }

    @Test
    void entradaNoNumerica_oOpcionFueraDeRango_noRompenElBucle() {
        CatalogoService service = nuevoServicio();

        String salida = ejecutar("""
                abc
                9
                0
                """, service, new ExportadorFicha(), () -> "respaldo");

        assertTrue(salida.contains("Entrada inválida"));
        assertTrue(salida.contains("Opción inválida"));
        assertTrue(salida.contains("Hasta luego"));
    }

    @Test
    void flujoInvestigador_buscaYExportaFicha() {
        CatalogoService service = nuevoServicio();
        service.registrar(cientificoBase());
        String guion = "2\n1\nEINSTEIN\n5\ncientifico-1\n" + tempDir + "\n0\n0\n";

        String salida = ejecutar(guion, service, new ExportadorFicha(), () -> "respaldo");

        assertTrue(salida.contains("Albert Einstein"));
        assertTrue(Files.exists(tempDir.resolve("ficha-cientifico-1.txt")));
        assertTrue(Files.exists(tempDir.resolve("ficha-cientifico-1.json")));
    }

    @Test
    void flujoAdministrador_agregaYRemueveAporte_yHaceRespaldo() {
        CatalogoService service = nuevoServicio();
        service.registrar(cientificoBase());

        String salida = ejecutar("""
                1
                7
                5
                cientifico-1
                Nueva teoría
                Descripción de la teoría
                1905
                2
                6
                cientifico-1
                1
                S
                0
                0
                """, service, new ExportadorFicha(), () -> "Respaldo simulado: OK");

        assertTrue(service.obtenerPorId("cientifico-1").getAportes().isEmpty());
        assertTrue(salida.contains("Respaldo simulado: OK"));
        assertTrue(salida.contains("Aporte agregado"));
        assertTrue(salida.contains("Aporte eliminado"));
    }
}
