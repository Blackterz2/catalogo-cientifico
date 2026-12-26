package ui.gui;

import model.AporteCientifico;
import model.Cientifico;

import java.time.LocalDate;
import java.time.Period;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Set;

/**
 * Utilidades puras de presentación del perfil: no dependen de pantalla ni de
 * Swing, por lo que se prueban en modo headless.
 */
public final class PerfilVisualHelper {

    private static final Set<String> TITULOS = Set.of("dr", "dra", "prof", "sr", "sra", "srta");
    private static final int LARGO_ID_ABREVIADO = 8;

    public enum TipoHito {
        NACIMIENTO, APORTE, DEFUNCION
    }

    public record Hito(int anio, String titulo, String detalle, TipoHito tipo) {
    }

    public record EstadoYEdad(String estado, int edad) {
    }

    private PerfilVisualHelper() {
    }

    /**
     * Extrae 1-2 iniciales limpias del nombre, ignorando títulos como "Dr.".
     */
    public static String extraerIniciales(String nombre) {
        if (nombre == null || nombre.isBlank()) {
            return "";
        }
        List<String> palabras = new ArrayList<>();
        for (String palabra : nombre.trim().split("\\s+")) {
            String normalizada = palabra.replace(".", "").toLowerCase();
            if (!TITULOS.contains(normalizada)) {
                palabras.add(palabra);
            }
        }
        if (palabras.isEmpty()) {
            return "";
        }
        char primera = Character.toUpperCase(palabras.get(0).charAt(0));
        if (palabras.size() == 1) {
            return String.valueOf(primera);
        }
        char ultima = Character.toUpperCase(palabras.get(palabras.size() - 1).charAt(0));
        return "" + primera + ultima;
    }

    /**
     * Estado vital y edad exacta en años: actual si vive, al fallecer si no.
     */
    public static EstadoYEdad formatearEstadoYEdad(LocalDate nacimiento, LocalDate defuncion,
                                                   LocalDate hoy) {
        LocalDate referencia = defuncion == null ? hoy : defuncion;
        int edad = Math.max(0, Period.between(nacimiento, referencia).getYears());
        return new EstadoYEdad(defuncion == null ? "Vigente" : "Fallecido", edad);
    }

    /**
     * Hitos reales y ordenados cronológicamente: nacimiento, aportes por año y
     * defunción si existe.
     */
    public static List<Hito> construirHitosCronologicos(Cientifico cientifico) {
        List<Hito> hitos = new ArrayList<>();
        LocalDate nacimiento = cientifico.getFechaNacimiento();
        hitos.add(new Hito(nacimiento.getYear(), "Nacimiento", nacimiento.toString(),
                TipoHito.NACIMIENTO));
        cientifico.getAportes().stream()
                .sorted(Comparator.comparingInt(AporteCientifico::getAnio))
                .forEach(aporte -> hitos.add(new Hito(aporte.getAnio(), aporte.getTitulo(),
                        aporte.getTipo().getDescripcion(), TipoHito.APORTE)));
        if (cientifico.getFechaDefuncion() != null) {
            LocalDate defuncion = cientifico.getFechaDefuncion();
            hitos.add(new Hito(defuncion.getYear(), "Defunción", defuncion.toString(),
                    TipoHito.DEFUNCION));
        }
        hitos.sort(Comparator.comparingInt(Hito::anio));
        return List.copyOf(hitos);
    }

    public static String abreviarId(String id) {
        if (id == null) {
            return "";
        }
        if (id.length() <= LARGO_ID_ABREVIADO) {
            return id;
        }
        return id.substring(0, LARGO_ID_ABREVIADO) + "…";
    }

    /**
     * Formatea la cantidad de aportes con pluralización correcta.
     */
    public static String formatearCantidadAportes(int cantidad) {
        return cantidad + (cantidad == 1 ? " aporte" : " aportes");
    }

    /**
     * Formatea la cantidad de científicos con pluralización correcta.
     */
    public static String formatearCantidadCientificos(int cantidad) {
        return cantidad + (cantidad == 1 ? " científico" : " científicos");
    }
}
