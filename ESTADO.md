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

- [x] `ui.Main`, `ui.MenuAdministrador`, `ui.MenuInvestigador`
- [x] Captura segura de entradas y confirmación `S/N`
- [x] Pruebas end-to-end con `ByteArrayInputStream` / `ByteArrayOutputStream`
- [x] Gate Fase 5 (`mvn test -q` + `mvn compile -q`) + commit

## Fase 6: Interfaz gráfica de escritorio (`ui.gui`)

- [x] Skill local `desktop-gui-design` en `.opencode/skills/`
- [x] FlatLaf 3.8 en `pom.xml` (OSV: 0 vulnerabilidades) con fallback al Look & Feel del sistema
- [x] `CientificoTableModel` + `CatalogoViewModel` (rol, filtros, selección, estado `ocupado`) con tests headless
- [x] `VentanaPrincipal` master-detail: `JTable` + `TableRowSorter`, panel de detalle y barra de estado
- [x] Formularios modales `DialogoCientifico` / `DialogoAporte` con guardado asíncrono (`SwingWorker`)
- [x] Roles: `Investigador` sin escritura; confirmación `S/N` antes de actualizar, eliminar y remover aportes
- [x] `ui.Main`: sin argumentos abre la GUI; `--cli` conserva la consola
- [x] Gate Fase 6 (`mvn test -q` + `mvn compile -q`)
- [x] Judgment Day Fase 6: G1–G4 corregidos (`18d1101`); G5/G6 del re-juicio corregidos (`4d19219`)

## Cierre

- [x] Auditoría adversarial ronda 1 (`@judgment-day`): F1 CRITICAL + F2/F3 WARNING confirmados por ambos jueces
- [x] Corrección F1: persistir aportes desde `CatalogoService` (`repositorio.guardar`)
- [x] Corrección F2: validar aportes nulos/duplicados en el constructor de `Cientifico`
- [x] Corrección F3: `CientificoNoEncontradoException` al remover un aporte inexistente
- [x] Re-juicio del delta (ronda 2): ambos jueces sin hallazgos → APPROVED
- [x] `PLAN_EJECUTADO.md` + commit final de documentación
- [x] Regresión final completa: 76 tests, 0 fallos, benchmark 52 ms (etapa CLI)
- [x] Cierre Fase 6 (GUI): 130 tests Surefire, 0 fallos, benchmark 47 ms; G1–G6 resueltos
- [x] Rediseño editorial cálido (Fase 6.2, tag `v1.0-editorial`): 144 tests Surefire, 0 fallos

---

## Bloque nuevo: `feat/admin-url-pulido` (desde `v1.0-editorial` / `439a759`)

- [x] `Cientifico.urlReferencia` opcional con retrocompatibilidad total de constructores y JSON
- [x] `UrlReferencia`: solo URI `http`/`https` con host no vacío; rechazo de `file:`, `javascript:`, `ftp:`, etc.
- [x] `ExportadorFicha` incluye `Referencia: <url>` solo cuando existe
- [x] `DialogoCientifico` permite ingresar/editar `"Enlace de referencia (Wikipedia / biografía)"`
- [x] `PanelFicha` muestra `Ver biografía completa ↗` solo con URL válida y abre en segundo plano con `Desktop.browse`
- [x] Modo consulta por defecto (`RolUsuario.INVESTIGADOR`) y barra de gestión oculta (`setVisible(false)`)
- [x] `AutenticadorAdmin` SHA-256 + `MessageDigest.isEqual` + override `CATALOGO_ADMIN_HASH` + `DialogoLoginAdmin`
- [x] Botón de cabecera `Acceso Admin` / `Cerrar sesión` con alternancia de rol
- [x] `PanelFicha` implementa `Scrollable` (ancho trackeado), sin scroll horizontal y con alineación izquierda uniforme
- [x] Ficha dentro de tarjeta blanca (`#FFFFFF`), borde `#E5E0D5`, padding `20 px`
- [x] `AvatarTipografico` de ficha fijo en `80×80 px`
- [x] Estado vacío real con `CardLayout`; selección automática del primer científico al iniciar
- [x] Pluralización `1 aporte` / `1 científico` (`PerfilVisualHelper` + tests)
- [x] Cabecera con mayor respiro horizontal y borde inferior sutil `#E5E0D5`
- [x] `desktop-gui-design/SKILL.md` actualizado
- [x] Gate: `mvn test -q` → 185 tests, 0 fallos; `mvn compile -q` → exit 0; `service` sin imports Swing/AWT
- [ ] `@judgment-day` con dos jueces ciegos sobre el delta de la rama → pendiente al congelar este commit

---

## BLOQUEO ACTIVO

_Ninguno._

## Supuestos

- `ui.Main` abre la interfaz gráfica por defecto; la consola queda disponible con el argumento `--cli`.
- La spec original (secciones 1-6) no estaba en el repositorio. `SPEC.md` se consolidó con el material disponible sin inventar requisitos; los detalles no especificados (por ejemplo, opciones exactas de menú) se documentaron al implementarse.
