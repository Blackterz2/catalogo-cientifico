package repository;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import exception.CatalogoException;
import model.Cientifico;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Repositorio persistente en un archivo JSON local. Carga el catálogo al
 * construirse y guarda ante cada cambio. Mantiene en memoria un índice por ID
 * para consultas O(1).
 */
public class JsonCientificoRepository implements CientificoRepository {

    private final Path archivo;
    private final ObjectMapper mapper;
    private final Map<String, Cientifico> cientificos = new LinkedHashMap<>();

    public JsonCientificoRepository(Path archivo) {
        if (archivo == null) {
            throw new CatalogoException("La ruta del archivo de catálogo no puede ser nula");
        }
        this.archivo = archivo;
        this.mapper = MapperFactory.crear();
        cargar();
    }

    @Override
    public void guardar(Cientifico cientifico) {
        if (cientifico == null) {
            throw new CatalogoException("El científico no puede ser nulo");
        }
        cientificos.put(cientifico.getId(), cientifico);
        persistir();
    }

    @Override
    public Optional<Cientifico> buscarPorId(String id) {
        return Optional.ofNullable(cientificos.get(id));
    }

    @Override
    public List<Cientifico> listarTodos() {
        return new ArrayList<>(cientificos.values());
    }

    @Override
    public boolean existePorId(String id) {
        return cientificos.containsKey(id);
    }

    @Override
    public void eliminarPorId(String id) {
        if (cientificos.remove(id) != null) {
            persistir();
        }
    }

    private void cargar() {
        if (!Files.exists(archivo)) {
            return;
        }
        try {
            List<Cientifico> lista = mapper.readValue(archivo.toFile(),
                    new TypeReference<List<Cientifico>>() {
                    });
            for (Cientifico cientifico : lista) {
                cientificos.put(cientifico.getId(), cientifico);
            }
        } catch (IOException e) {
            throw new CatalogoException("No se pudo leer el catálogo JSON: " + archivo, e);
        }
    }

    private void persistir() {
        try {
            Path padre = archivo.toAbsolutePath().getParent();
            if (padre != null) {
                Files.createDirectories(padre);
            }
            mapper.writerWithDefaultPrettyPrinter()
                    .writeValue(archivo.toFile(), new ArrayList<>(cientificos.values()));
        } catch (IOException e) {
            throw new CatalogoException("No se pudo guardar el catálogo JSON: " + archivo, e);
        }
    }
}
