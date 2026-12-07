package repository;

import model.Cientifico;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Implementación en memoria del repositorio. Usa un mapa indexado por ID
 * para acceso O(1) y conserva el orden de inserción.
 */
public class InMemoryCientificoRepository implements CientificoRepository {

    private final Map<String, Cientifico> cientificos = new LinkedHashMap<>();

    @Override
    public void guardar(Cientifico cientifico) {
        if (cientifico == null) {
            throw new IllegalArgumentException("El científico no puede ser nulo");
        }
        cientificos.put(cientifico.getId(), cientifico);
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
        cientificos.remove(id);
    }
}
