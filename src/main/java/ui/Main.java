package ui;

import exception.CatalogoException;
import repository.ExportadorFicha;
import repository.JsonCientificoRepository;
import service.CatalogoService;

import java.nio.file.Path;
import java.util.function.Supplier;

/**
 * Punto de entrada: compone la persistencia JSON, el servicio, el exportador
 * y la consola, y arranca el menú principal.
 */
public final class Main {

    private Main() {
    }

    public static void main(String[] args) {
        JsonCientificoRepository repositorio = new JsonCientificoRepository(Path.of("catalogo.json"));
        CatalogoService service = new CatalogoService(repositorio);
        ExportadorFicha exportador = new ExportadorFicha();
        Consola consola = new Consola(System.in, System.out);
        Supplier<String> respaldo = () -> {
            try {
                Path destino = repositorio.respaldar(Path.of("backup"));
                return "Respaldo generado en: " + destino.toAbsolutePath();
            } catch (CatalogoException e) {
                return "No se pudo respaldar: " + e.getMessage();
            }
        };

        new MenuPrincipal(service, exportador, consola, respaldo).iniciar();
    }
}
