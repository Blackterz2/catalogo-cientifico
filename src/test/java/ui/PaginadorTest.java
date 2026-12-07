package ui;

import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class PaginadorTest {

    private static final String ENCABEZADO = "ENCABEZADO";

    private static String ejecutar(List<String> filas, String entrada) {
        ByteArrayOutputStream salida = new ByteArrayOutputStream();
        PrintStream out = new PrintStream(salida, true, StandardCharsets.UTF_8);
        Consola consola = new Consola(
                new ByteArrayInputStream(entrada.getBytes(StandardCharsets.UTF_8)), out);
        Paginador.mostrar(consola, ENCABEZADO, filas);
        return salida.toString(StandardCharsets.UTF_8);
    }

    private static List<String> filas(int cantidad) {
        List<String> filas = new ArrayList<>();
        for (int i = 1; i <= cantidad; i++) {
            filas.add("fila-" + i);
        }
        return filas;
    }

    @Test
    void listadoVacio_muestraAvisoExplicito() {
        String salida = ejecutar(List.of(), "");

        assertTrue(salida.contains("[AVISO]"));
        assertTrue(salida.contains("No hay registros"));
    }

    @Test
    void listadoCorto_muestraUnaSolaPaginaSinControles() {
        String salida = ejecutar(List.of("uno", "dos"), "");

        assertTrue(salida.contains("Página 1 de 1 | Total: 2"));
        assertTrue(salida.contains(ENCABEZADO));
        assertTrue(salida.contains("uno"));
        assertFalse(salida.contains("[N] Siguiente"));
    }

    @Test
    void navegaSiguienteAnteriorYSale() {
        String salida = ejecutar(filas(25), "n\nn\np\ns\n");

        assertTrue(salida.contains("Página 1 de 3 | Total: 25"));
        assertTrue(salida.contains("Página 2 de 3"));
        assertTrue(salida.contains("Página 3 de 3"));
        assertTrue(salida.contains("fila-25"));
        assertTrue(salida.contains("[N] Siguiente | [P] Anterior | [S] Salir"));
    }

    @Test
    void opcionInvalida_avisaYContinua() {
        String salida = ejecutar(filas(25), "x\ns\n");

        assertTrue(salida.contains("Opción inválida"));
        assertTrue(salida.contains("Página 1 de 3"));
    }

    @Test
    void alAgotarseLaEntrada_terminaSinBucleInfinito() {
        String salida = ejecutar(filas(25), "");

        assertTrue(salida.contains("Página 1 de 3"));
    }
}
