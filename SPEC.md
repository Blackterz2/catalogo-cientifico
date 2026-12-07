# SPEC — Catálogo Biográfico Científico

> Fuente única de verdad de requisitos del proyecto.
> Consolidada a partir del material existente en el repositorio (enunciado del loop y checklist
> de `ESTADO.md`). No añade requisitos nuevos: lo no especificado se documenta como supuesto
> en `ESTADO.md` al implementarse.

## 1. Objetivo y alcance

Aplicación de consola en Java para catalogar perfiles biográficos de científicos y sus aportes
científicos. Se ejecuta de forma local: sin base de datos SQL, sin arquitectura cliente-servidor.

Dos roles de uso:

- **Administrador**: CRUD de científicos, gestión de aportes y respaldo manual.
- **Investigador**: búsqueda, filtros y exportación de fichas.

## 2. Stack y arquitectura

- Java 17+, Maven, Jackson (`jackson-databind` + `jackson-datatype-jsr310`), JUnit 5.
- Arquitectura por capas: `model` / `repository` / `service` / `ui` / `exception`.
- **Regla crítica**: `service` NUNCA importa clases de E/S; solo depende de interfaces de
  `repository`.
- Persistencia en archivo JSON local, desacoplada por interfaz.
- **Rendimiento**: consultas y filtros en memoria en **< 200 ms** para 10.000 registros.

## 3. Modelo de dominio

### 3.1 `AreaConocimiento` (enum)

`FISICA`, `QUIMICA`, `BIOLOGIA`, `MATEMATICAS`, `CIENCIAS_COMPUTACION`, `OTRA`, cada una con
su descripción legible.

### 3.2 `TipoAporte` (enum)

`INVENTO`, `TEORIA`, `POSTULADO`, `PUBLICACION`.

### 3.3 `AporteCientifico`

Campos: `id`, `titulo`, `descripcion`, `anio`, `tipo`.

Validaciones:

- `id`, `titulo` y `descripcion` obligatorios (no nulos ni vacíos).
- `anio` >= 0 y <= año actual.
- `tipo` obligatorio.
- Igualdad (`equals`/`hashCode`) por `id`.

### 3.4 `Cientifico`

Campos: `id`, `nombreCompleto`, `nacionalidad`, `fechaNacimiento`, `fechaDefuncion` (opcional),
`areaPrincipal`, `sintesisBiografica`, `aportes`.

Validaciones:

- `id`, `nombreCompleto`, `nacionalidad`, `areaPrincipal` y `sintesisBiografica` obligatorios.
- `fechaNacimiento` obligatoria y no futura.
- `fechaDefuncion` (si existe) no anterior a `fechaNacimiento`.
- Lista de aportes no nula; se expone **inmutable** hacia fuera.
- No se permiten aportes duplicados por `id`; remover un aporte inexistente es error.
- Igualdad (`equals`/`hashCode`) por `id`.

## 4. Reglas de negocio y excepciones

Jerarquía: `CatalogoException` (base, en `exception`) ← `ValidacionException`,
`CientificoNoEncontradoException`, `IdDuplicadoException`.

- Validaciones en entidades **y** en servicio.
- ID duplicado al registrar → `IdDuplicadoException`.
- Científico o aporte inexistente → `CientificoNoEncontradoException`.
- Confirmación explícita `S/N` obligatoria antes de operaciones destructivas.

## 5. Persistencia y exportación

- Repositorio JSON con Jackson `ObjectMapper` + `JavaTimeModule`; archivo local `catalogo.json`.
- Carga automática al iniciar la aplicación y guardado ante cambios.
- Prueba *round-trip*: guardar → cargar → verificar integridad total (científicos, fechas y
  aportes).
- `ExportadorFicha`: genera una ficha individual por científico en `.txt` y `.json`.

## 6. Interfaz de consola y criterios de aceptación

- `ui.Main` con selección de rol (coincide con el `mainClass` del `exec-plugin`).
- `MenuAdministrador`: CRUD de científicos, gestión de aportes, respaldo manual.
- `MenuInvestigador`: búsqueda por texto (nombre/apellido, case-insensitive), filtro por área,
  filtro por tipo de aporte, filtro por rango de fechas y exportación de ficha.
- Captura segura: entradas inválidas o no numéricas se informan y no rompen el bucle.
- Confirmación `S/N` en operaciones destructivas o críticas.
- Pruebas *end-to-end* con flujos completos de usuario inyectando `InputStream`/`PrintStream`.

### Criterios de aceptación por fase

| Fase | Criterio |
|------|----------|
| 1 | Estructura Maven, enums y excepciones compilando |
| 2 | Entidades con validaciones + suites `AporteCientificoTest` y `CientificoTest` en verde |
| 3 | `CientificoRepository`, `CatalogoService`, búsquedas/filtros y benchmark de 10.000 registros < 200 ms |
| 4 | Persistencia JSON con carga automática, *round-trip* y `ExportadorFicha` (.txt/.json) |
| 5 | Menús de consola, captura segura, confirmación `S/N` y pruebas *e2e* |

En todas las fases el Gate es `.\apache-maven-3.9.9\bin\mvn.cmd test -q` con exit code 0.
