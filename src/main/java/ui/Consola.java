package ui;

import java.io.InputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Scanner;

/**
 * Entrada/salida de consola con lectura segura: entradas inválidas o no
 * numéricas se informan y se vuelven a pedir sin romper el bucle. Al agotarse
 * la entrada (EOF) los métodos devuelven {@code null} para que los menús
 * terminen limpiamente.
 *
 * <p>Los colores ANSI quedan encapsulados tras {@code ansiHabilitado}, que solo
 * se activa cuando la salida es la consola interactiva real: en pruebas (o al
 * inyectar un {@code PrintStream}) el modo queda desactivado por defecto.</p>
 */
public class Consola {

    private static final String RESET = "\u001B[0m";
    private static final String VERDE = "\u001B[32m";
    private static final String ROJO = "\u001B[31m";
    private static final String AMARILLO = "\u001B[33m";

    private final Scanner scanner;
    private final PrintStream out;
    private final boolean ansiHabilitado;

    public Consola(InputStream in, PrintStream out) {
        this(in, out, out == System.out && System.console() != null);
    }

    Consola(InputStream in, PrintStream out, boolean ansiHabilitado) {
        this.scanner = new Scanner(in, StandardCharsets.UTF_8);
        this.out = out;
        this.ansiHabilitado = ansiHabilitado;
    }

    public void imprimir(String texto) {
        out.println(texto);
    }

    public void ok(String mensaje) {
        imprimir(prefijo("[OK]", VERDE) + " " + mensaje);
    }

    public void error(String mensaje) {
        imprimir(prefijo("[ERROR]", ROJO) + " " + mensaje);
    }

    public void aviso(String mensaje) {
        imprimir(prefijo("[AVISO]", AMARILLO) + " " + mensaje);
    }

    private String prefijo(String texto, String color) {
        return ansiHabilitado ? color + texto + RESET : texto;
    }

    public String leerTexto(String mensaje) {
        out.print(mensaje);
        out.flush();
        if (!scanner.hasNextLine()) {
            return null;
        }
        return scanner.nextLine().trim();
    }

    public String leerTextoObligatorio(String mensaje) {
        while (true) {
            String valor = leerTexto(mensaje);
            if (valor == null) {
                return null;
            }
            if (!valor.isEmpty()) {
                return valor;
            }
            aviso("El valor no puede estar vacío.");
        }
    }

    public Integer leerEntero(String mensaje) {
        while (true) {
            String valor = leerTexto(mensaje);
            if (valor == null) {
                return null;
            }
            try {
                return Integer.parseInt(valor);
            } catch (NumberFormatException e) {
                aviso("Entrada inválida: se esperaba un número entero.");
            }
        }
    }

    public LocalDate leerFecha(String mensaje, boolean obligatoria) {
        while (true) {
            String valor = leerTexto(mensaje);
            if (valor == null) {
                return null;
            }
            if (valor.isEmpty()) {
                if (!obligatoria) {
                    return null;
                }
                aviso("La fecha es obligatoria (formato yyyy-MM-dd).");
                continue;
            }
            try {
                return LocalDate.parse(valor);
            } catch (DateTimeParseException e) {
                aviso("Fecha inválida. Use el formato yyyy-MM-dd.");
            }
        }
    }

    public boolean confirmar(String mensaje) {
        while (true) {
            String valor = leerTexto(mensaje + " (S/N): ");
            if (valor == null) {
                return false;
            }
            if (valor.equalsIgnoreCase("s")) {
                return true;
            }
            if (valor.equalsIgnoreCase("n")) {
                return false;
            }
            aviso("Responda S o N.");
        }
    }

    public <E extends Enum<E>> E elegirEnum(String mensaje, E[] valores) {
        while (true) {
            imprimir(mensaje);
            for (int i = 0; i < valores.length; i++) {
                imprimir((i + 1) + ". " + valores[i]);
            }
            Integer opcion = leerEntero("Opción: ");
            if (opcion == null) {
                return null;
            }
            if (opcion >= 1 && opcion <= valores.length) {
                return valores[opcion - 1];
            }
            aviso("Opción fuera de rango.");
        }
    }
}
