package repository;

import com.fasterxml.jackson.databind.ObjectMapper;
import exception.CatalogoException;
import model.AporteCientifico;
import model.Cientifico;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

/**
 * Adaptador de salida que exporta la ficha individual de un científico en
 * formato de texto legible y JSON. Vive en la capa de infraestructura para
 * mantener al servicio libre de clases de E/S.
 */
public class ExportadorFicha {

    private final ObjectMapper mapper = MapperFactory.crear();

    /**
     * Exporta la ficha de {@code cientifico} dentro de {@code directorio},
     * creándolo si no existe.
     *
     * @return las rutas generadas: primero el .txt y luego el .json
     */
    public List<Path> exportar(Cientifico cientifico, Path directorio) {
        if (cientifico == null) {
            throw new CatalogoException("El científico a exportar no puede ser nulo");
        }
        if (directorio == null) {
            throw new CatalogoException("El directorio de exportación no puede ser nulo");
        }
        try {
            Files.createDirectories(directorio);
            String base = "ficha-" + sanitizar(cientifico.getId());
            Path txt = directorio.resolve(base + ".txt");
            Path json = directorio.resolve(base + ".json");
            Files.writeString(txt, generarTexto(cientifico), StandardCharsets.UTF_8);
            mapper.writerWithDefaultPrettyPrinter().writeValue(json.toFile(), cientifico);
            return List.of(txt, json);
        } catch (IOException e) {
            throw new CatalogoException("No se pudo exportar la ficha de: " + cientifico.getId(), e);
        }
    }

    private static String sanitizar(String id) {
        return id.replaceAll("[^a-zA-Z0-9-_]", "_");
    }

    private static String generarTexto(Cientifico cientifico) {
        StringBuilder sb = new StringBuilder();
        sb.append("FICHA CIENTÍFICA\n")
                .append("================\n")
                .append("ID: ").append(cientifico.getId()).append('\n')
                .append("Nombre: ").append(cientifico.getNombreCompleto()).append('\n')
                .append("Nacionalidad: ").append(cientifico.getNacionalidad()).append('\n')
                .append("Nacimiento: ").append(cientifico.getFechaNacimiento()).append('\n')
                .append("Defunción: ")
                .append(cientifico.getFechaDefuncion() == null ? "N/A" : cientifico.getFechaDefuncion())
                .append('\n')
                .append("Área: ").append(cientifico.getAreaPrincipal()).append('\n')
                .append("Síntesis: ").append(cientifico.getSintesisBiografica()).append('\n')
                .append("Aportes (").append(cientifico.getAportes().size()).append("):\n");
        for (AporteCientifico aporte : cientifico.getAportes()) {
            sb.append("  - [").append(aporte.getTipo()).append("] ").append(aporte.getTitulo())
                    .append(" (").append(aporte.getAnio()).append(")\n")
                    .append("    ").append(aporte.getDescripcion()).append('\n');
        }
        return sb.toString();
    }
}
