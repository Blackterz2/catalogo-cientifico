package ui;

import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class ConsolaTest {

    private static final String LS = System.lineSeparator();

    private final ByteArrayOutputStream salida = new ByteArrayOutputStream();
    private final PrintStream out = new PrintStream(salida, true, StandardCharsets.UTF_8);

    private Consola consolaConEntrada(String entrada) {
        return new Consola(
                new ByteArrayInputStream(entrada.getBytes(StandardCharsets.UTF_8)), out);
    }

    private String texto() {
        return salida.toString(StandardCharsets.UTF_8);
    }

    @Test
    void ansi_desactivadoPorDefectoConPrintStreamInyectado() {
        Consola consola = consolaConEntrada("");

        consola.ok("guardado");
        consola.error("fallo");
        consola.aviso("cuidado");

        assertEquals("[OK] guardado" + LS + "[ERROR] fallo" + LS + "[AVISO] cuidado" + LS, texto());
        assertFalse(texto().contains("\u001B["));
    }

    @Test
    void ansi_seActivaSoloSiSeSolicitaExplicitamente() {
        Consola consola = new Consola(new ByteArrayInputStream(new byte[0]), out, true);

        consola.ok("guardado");

        assertTrue(texto().contains("\u001B["));
        assertTrue(texto().contains("[OK]"));
        assertTrue(texto().contains("guardado"));
    }

    @Test
    void leerEntero_rechazaNoNumericoYRepite() {
        Consola consola = consolaConEntrada("abc\n5\n");

        assertEquals(5, consola.leerEntero("Número: "));
        assertTrue(texto().contains("Entrada inválida"));
    }

    @Test
    void leerFecha_rechazaFormatoInvalidoYRepite() {
        Consola consola = consolaConEntrada("no-es-fecha\n2020-01-02\n");

        assertEquals(LocalDate.of(2020, 1, 2), consola.leerFecha("Fecha: ", true));
        assertTrue(texto().contains("Fecha inválida"));
    }

    @Test
    void leerFecha_opcionalVacia_devuelveNull() {
        Consola consola = consolaConEntrada("\n");

        assertNull(consola.leerFecha("Fecha opcional: ", false));
    }

    @Test
    void leerTexto_alAgotarseLaEntrada_devuelveNull() {
        Consola consola = consolaConEntrada("");

        assertNull(consola.leerTexto("Texto: "));
    }

    @Test
    void confirmar_rechazaOtraEntradaYEntiendeS() {
        Consola consola = consolaConEntrada("x\ns\n");

        assertTrue(consola.confirmar("¿Continuar?"));
        assertTrue(texto().contains("Responda S o N"));
    }

    @Test
    void confirmar_enEof_abortaPorDefecto() {
        Consola consola = consolaConEntrada("");

        assertFalse(consola.confirmar("¿Eliminar?"));
    }

    @Test
    void elegirEnum_rechazaFueraDeRangoYRepite() {
        Consola consola = consolaConEntrada("9\n2\n");

        assertEquals(model.AreaConocimiento.QUIMICA,
                consola.elegirEnum("Área:", model.AreaConocimiento.values()));
        assertTrue(texto().contains("Opción fuera de rango"));
    }
}
