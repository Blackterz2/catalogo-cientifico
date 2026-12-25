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
        sb.append("========================================\n")
                .append("            FICHA CIENTÍFICA\n")
                .append("========================================\n")
                .append("[ DATOS BIOGRÁFICOS ]\n")
                .append("ID: ").append(cientifico.getId()).append('\n')
                .append("Nombre: ").append(cientifico.getNombreCompleto()).append('\n')
                .append("Nacionalidad: ").append(cientifico.getNacionalidad()).append('\n')
                .append("Nacimiento: ").append(cientifico.getFechaNacimiento()).append('\n')
                .append("Defunción: ")
                .append(cientifico.getFechaDefuncion() == null ? "N/A" : cientifico.getFechaDefuncion())
                .append('\n')
                .append("Síntesis: ").append(cientifico.getSintesisBiografica()).append('\n');
        if (cientifico.getUrlReferencia() != null) {
            sb.append("Referencia: ").append(cientifico.getUrlReferencia()).append('\n');
        }
        sb.append('\n')
                .append("[ ÁREA DE CONOCIMIENTO ]\n")
                .append("Área principal: ").append(cientifico.getAreaPrincipal()).append('\n')
                .append('\n')
                .append("[ APORTES CIENTÍFICOS ] (").append(cientifico.getAportes().size())
                .append(")\n");
        if (cientifico.getAportes().isEmpty()) {
            sb.append("  (sin aportes registrados)\n");
        } else {
            for (int i = 0; i < cientifico.getAportes().size(); i++) {
                AporteCientifico aporte = cientifico.getAportes().get(i);
                sb.append(String.format("  %d. [%s] %s (%d)\n", i + 1, aporte.getTipo(),
                        aporte.getTitulo(), aporte.getAnio()));
                sb.append("     ").append(aporte.getDescripcion()).append('\n');
            }
        }
        sb.append("========================================\n");
        return sb.toString();
    }
}
