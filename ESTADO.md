# Tablero de Ejecución

**Proyecto:** Catálogo Biográfico Científico
**Requisitos:** `SPEC.md` (fuente única de verdad)
**Gate global:** `.\apache-maven-3.9.9\bin\mvn.cmd test -q` → `exit code 0`

## Fase 0: Saneamiento de repositorio y documentación

- [x] Repositorio git inicializado (`git init -b main`)
- [x] `.gitignore` cubre `target/`, `apache-maven-3.9.9/`, `maven.zip`, `.idea/`, `*.iml`, `.vscode/`
- [x] `SPEC.md` consolidado como fuente única de requisitos
- [x] `ESTADO.md` reescrito como tablero de ejecución
- [x] `pom.xml` revisado: `exec-plugin` apunta a `ui.Main`, que se creará en la Fase 5
- [x] Gate Fase 0 + commit inicial

## Fase 1: Estructura base y configuración

- [x] Estructura Maven y paquetes `model` / `exception`
- [x] Enums `AreaConocimiento` y `TipoAporte`
- [x] Excepciones `CatalogoException`, `ValidacionException`, `CientificoNoEncontradoException`, `IdDuplicadoException`
- [x] `pom.xml` con Jackson, JUnit 5 y surefire
- [x] `.gitignore`

## Fase 2: Modelo de dominio y validaciones

- [x] Entidades `AporteCientifico` y `Cientifico` con validaciones
- [x] `AporteCientificoTest` pasando
- [x] Cierre: `CientificoTest` completo y pasando
- [x] Gate Fase 2 + commit

## Fase 3: Repositorio, servicio y rendimiento

- [x] `repository.CientificoRepository` + implementación en memoria
- [x] `service.CatalogoService` (CRUD, aportes, `IdDuplicadoException`, `CientificoNoEncontradoException`)
- [x] Búsqueda por texto case-insensitive, filtro por área, por tipo de aporte y por rango de fechas
- [x] `CatalogoServiceTest` con benchmark de 10.000 registros < 200 ms (medido: 47 ms)
- [x] Gate Fase 3 + commit

## Fase 4: Persistencia JSON y exportación

- [x] Repositorio JSON con Jackson (`JavaTimeModule`) y carga automática
- [x] Guardado ante cambios
- [x] `ExportadorFicha` (.txt y .json)
- [x] Pruebas round-trip y de exportación con `@TempDir`
- [x] Gate Fase 4 + commit

## Fase 5: Interfaz de consola y end-to-end

- [ ] `ui.Main`, `ui.MenuAdministrador`, `ui.MenuInvestigador`
- [ ] Captura segura de entradas y confirmación `S/N`
- [ ] Pruebas end-to-end con `ByteArrayInputStream` / `ByteArrayOutputStream`
- [ ] Gate Fase 5 (`mvn test -q` + `mvn compile -q`) + commit

## Cierre

- [ ] Auditoría adversarial (`@judgment-day`) y correcciones
- [ ] Regresión final completa

---

## BLOQUEO ACTIVO

_Ninguno._

## Supuestos

- `ui.Main` no existe todavía: el `exec-plugin` de `pom.xml` ya lo referencia y se creará en la Fase 5.
- La spec original (secciones 1-6) no estaba en el repositorio. `SPEC.md` se consolidó con el material disponible sin inventar requisitos; los detalles no especificados (por ejemplo, opciones exactas de menú) se documentarán aquí al implementarse.
