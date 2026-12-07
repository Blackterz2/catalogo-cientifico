package repository;

import model.Cientifico;

import java.util.List;
import java.util.Optional;

/**
 * Contrato de almacenamiento de científicos. Desacopla al servicio de la
 * tecnología de persistencia concreta (memoria, JSON, etc.).
 */
public interface CientificoRepository {

    void guardar(Cientifico cientifico);

    Optional<Cientifico> buscarPorId(String id);

    List<Cientifico> listarTodos();

    boolean existePorId(String id);

    void eliminarPorId(String id);
}
