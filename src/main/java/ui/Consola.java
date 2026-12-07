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
 */
public class Consola {

    private final Scanner scanner;
    private final PrintStream out;

    public Consola(InputStream in, PrintStream out) {
        this.scanner = new Scanner(in, StandardCharsets.UTF_8);
        this.out = out;
    }

    public void imprimir(String texto) {
        out.println(texto);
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
            imprimir("El valor no puede estar vacío.");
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
                imprimir("Entrada inválida: se esperaba un número entero.");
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
                imprimir("La fecha es obligatoria (formato yyyy-MM-dd).");
                continue;
            }
            try {
                return LocalDate.parse(valor);
            } catch (DateTimeParseException e) {
                imprimir("Fecha inválida. Use el formato yyyy-MM-dd.");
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
            imprimir("Responda S o N.");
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
            imprimir("Opción fuera de rango.");
        }
    }
}
