package service;

import exception.CientificoNoEncontradoException;
import exception.IdDuplicadoException;
import exception.ValidacionException;
import model.AporteCientifico;
import model.AreaConocimiento;
import model.Cientifico;
import model.TipoAporte;
import repository.CientificoRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Locale;

/**
 * Lógica de negocio del catálogo. Solo depende de la interfaz
 * {@link CientificoRepository}: nunca de clases de E/S.
 */
public class CatalogoService {

    private final CientificoRepository repositorio;

    public CatalogoService(CientificoRepository repositorio) {
        if (repositorio == null) {
            throw new ValidacionException("El repositorio no puede ser nulo");
        }
        this.repositorio = repositorio;
    }

    public Cientifico registrar(Cientifico cientifico) {
        if (cientifico == null) {
            throw new ValidacionException("El científico no puede ser nulo");
        }
        if (repositorio.existePorId(cientifico.getId())) {
            throw new IdDuplicadoException("Ya existe un científico con ID: " + cientifico.getId());
        }
        repositorio.guardar(cientifico);
        return cientifico;
    }

    public Cientifico obtenerPorId(String id) {
        return repositorio.buscarPorId(id)
                .orElseThrow(() -> new CientificoNoEncontradoException(
                        "No existe un científico con ID: " + id));
    }

    public List<Cientifico> listarTodos() {
        return repositorio.listarTodos();
    }

    public Cientifico actualizar(Cientifico cientifico) {
        if (cientifico == null) {
            throw new ValidacionException("El científico no puede ser nulo");
        }
        if (!repositorio.existePorId(cientifico.getId())) {
            throw new CientificoNoEncontradoException(
                    "No existe un científico con ID: " + cientifico.getId());
        }
        repositorio.guardar(cientifico);
        return cientifico;
    }

    public void eliminar(String id) {
        if (!repositorio.existePorId(id)) {
            throw new CientificoNoEncontradoException("No existe un científico con ID: " + id);
        }
        repositorio.eliminarPorId(id);
    }

    public void agregarAporte(String cientificoId, AporteCientifico aporte) {
        Cientifico cientifico = obtenerPorId(cientificoId);
        cientifico.agregarAporte(aporte);
        repositorio.guardar(cientifico);
    }

    public void removerAporte(String cientificoId, String aporteId) {
        Cientifico cientifico = obtenerPorId(cientificoId);
        cientifico.removerAporte(aporteId);
        repositorio.guardar(cientifico);
    }

    /**
     * Búsqueda parcial e insensible a mayúsculas sobre el nombre completo.
     * Un texto nulo o en blanco devuelve todos los registros.
     */
    public List<Cientifico> buscarPorTexto(String texto) {
        if (texto == null || texto.trim().isEmpty()) {
            return listarTodos();
        }
        String consulta = texto.trim().toLowerCase(Locale.ROOT);
        return repositorio.listarTodos().stream()
                .filter(c -> c.getNombreCompleto().toLowerCase(Locale.ROOT).contains(consulta))
                .toList();
    }

    public List<Cientifico> filtrarPorArea(AreaConocimiento area) {
        if (area == null) {
            throw new ValidacionException("El área de conocimiento no puede ser nula");
        }
        return repositorio.listarTodos().stream()
                .filter(c -> c.getAreaPrincipal() == area)
                .toList();
    }

    public List<Cientifico> filtrarPorTipoAporte(TipoAporte tipo) {
        if (tipo == null) {
            throw new ValidacionException("El tipo de aporte no puede ser nulo");
        }
        return repositorio.listarTodos().stream()
                .filter(c -> c.getAportes().stream().anyMatch(a -> a.getTipo() == tipo))
                .toList();
    }

    /**
     * Filtra por fecha de nacimiento dentro del rango, con ambos extremos
     * inclusive.
     */
    public List<Cientifico> filtrarPorRangoFechas(LocalDate desde, LocalDate hasta) {
        if (desde == null || hasta == null) {
            throw new ValidacionException("Las fechas del rango no pueden ser nulas");
        }
        if (desde.isAfter(hasta)) {
            throw new ValidacionException("La fecha inicial no puede ser posterior a la final");
        }
        return repositorio.listarTodos().stream()
                .filter(c -> !c.getFechaNacimiento().isBefore(desde)
                        && !c.getFechaNacimiento().isAfter(hasta))
                .toList();
    }
}
