package repository;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import model.AporteCientifico;
import model.AreaConocimiento;
import model.Cientifico;
import model.TipoAporte;

import java.time.LocalDate;
import java.util.List;

/**
 * Configuración Jackson compartida por los adaptadores de salida (JSON y
 * exportación de fichas). Mantiene el modelo libre de anotaciones de
 * serialización mediante mixins y usa los constructores con validaciones.
 */
final class MapperFactory {

    private MapperFactory() {
    }

    static ObjectMapper crear() {
        ObjectMapper mapper = new ObjectMapper();
        mapper.registerModule(new JavaTimeModule());
        mapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
        mapper.addMixIn(Cientifico.class, CientificoMixin.class);
        mapper.addMixIn(AporteCientifico.class, AporteCientificoMixin.class);
        return mapper;
    }

    abstract static class CientificoMixin {
        @JsonCreator
        public CientificoMixin(
                @JsonProperty("id") String id,
                @JsonProperty("nombreCompleto") String nombreCompleto,
                @JsonProperty("nacionalidad") String nacionalidad,
                @JsonProperty("fechaNacimiento") LocalDate fechaNacimiento,
                @JsonProperty("fechaDefuncion") LocalDate fechaDefuncion,
                @JsonProperty("areaPrincipal") AreaConocimiento areaPrincipal,
                @JsonProperty("sintesisBiografica") String sintesisBiografica,
                @JsonProperty("aportes") List<AporteCientifico> aportes,
                @JsonProperty("urlReferencia") String urlReferencia) {
        }
    }

    abstract static class AporteCientificoMixin {
        @JsonCreator
        public AporteCientificoMixin(
                @JsonProperty("id") String id,
                @JsonProperty("titulo") String titulo,
                @JsonProperty("descripcion") String descripcion,
                @JsonProperty("anio") int anio,
                @JsonProperty("tipo") TipoAporte tipo) {
        }
    }
}
