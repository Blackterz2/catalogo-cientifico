# Plan Ejecutado — Catálogo Biográfico Científico

**Fecha de cierre:** 2026-12-07
**Repositorio:** raíz del proyecto `catalogo-cientifico`
**Resultado:** fases 0–5 completadas, auditoría adversarial aprobada, endurecimiento de seguridad y UX
de consola cerrado, **Fase 6 (GUI de escritorio) implementada y auditada** y **Fase 6.2
(rediseño editorial cálido) completada**.

---

## 1. Arquitectura implementada

```
src/main/java/
  model/        Cientifico, AporteCientifico, AreaConocimiento, TipoAporte
  exception/    CatalogoException (base)
                ├─ ValidacionException
                ├─ CientificoNoEncontradoException
                └─ IdDuplicadoException
  repository/   CientificoRepository (interfaz)
                ├─ InMemoryCientificoRepository
                └─ JsonCientificoRepository  (Jackson + JavaTimeModule, escritura atómica)
                ExportadorFicha (.txt/.json), MapperFactory (mixins Jackson)
  service/      CatalogoService (CRUD, aportes, búsquedas y filtros)
  ui/           Main (selector GUI / --cli), MenuPrincipal, MenuAdministrador,
                MenuInvestigador, Consola (lectura segura + ANSI encapsulado),
                VistaConsola (tablas de ancho fijo), Paginador
  ui/gui/       VentanaPrincipal (master-detail), CatalogoViewModel,
                CientificoTableModel, RolUsuario, OpcionesAporte,
                DialogoCientifico, DialogoAporte, TemaEditorial (paleta y tipografía),
                PerfilVisualHelper (iniciales, estado/edad, hitos, ID abreviado),
                AvatarTipografico, Pildora, PanelLineaTiempo, TarjetaCientificoRenderer,
                TablaConHover, PanelFicha

src/test/java/
  model/        AporteCientificoTest, CientificoTest
  repository/   JsonCientificoRepositoryTest, ExportadorFichaTest, TestFixtures
  service/      CatalogoServiceTest, CatalogoServicePersistenciaTest
  ui/           MenuPrincipalE2ETest, ConsolaTest, PaginadorTest, VistaConsolaTest
  ui/gui/       CatalogoViewModelTest, CientificoTableModelTest, OpcionesAporteTest,
                PerfilVisualHelperTest
```

**Dirección de dependencias:** `ui → service → repository (interfaz)`; `ui/gui → service` y
`ExportadorFicha`. Las implementaciones `InMemory`/`Json` y `ExportadorFicha` son adaptadores de
salida. `service` no importa clases de E/S, Swing ni AWT (verificado con grep, sin coincidencias).

**Dependencias:** Jackson 2.23.0 (OSV: 0 vulnerabilidades), JUnit 5.10.2 y FlatLaf 3.8
(OSV: 0 vulnerabilidades). Runtime observado: JDK 21.0.10; el `pom.xml` compila con target 17.

**Modos de arranque:** `ui.Main` sin argumentos inicia la GUI Swing; `--cli` conserva la interfaz
de consola completa.

---

## 2. Fases y commits

| Fase | Contenido | Gate | Commit |
|------|-----------|------|--------|
| 0 | Saneamiento: `git init -b main`, `.gitignore`, consolidación de `SPEC.md` y `ESTADO.md` | `mvn test -q` → 0 | `a7f175a` |
| 2 (cierre) | `CientificoTest` completo (25 casos) | `mvn test -q` → 0 | `3df68a8` |
| 3 | `CientificoRepository`, `InMemoryCientificoRepository`, `CatalogoService`, búsquedas/filtros, benchmark | `mvn test -q` → 0 | `d69a227` |
| 4 | `JsonCientificoRepository`, `ExportadorFicha`, round-trip con `@TempDir` | `mvn test -q` → 0 | `c32e89b` |
| 5 | Menús de consola, captura segura, confirmación S/N, pruebas e2e | `mvn test -q` + `compile -q` → 0 | `61bf05c` |
| Judgment CLI | Corrección F1 CRITICAL + F2/F3 WARNING | `mvn test -q` + `compile -q` → 0 | `bf31f91` |
| Docs | Ledger y evidencia del cierre CLI | N/A | `26f0b43` |
| Chore | Aislamiento de `.opencode/` en `.gitignore` | N/A | `d700bb2` |
| Seguridad | SEC-01, SEC-02, SEC-03, SEC-04, SEC-05 y SEC-07 | `mvn test -q` + `compile -q` → 0 | `ab2b75b` |
| UX consola | Tablas, paginación, ANSI seguro, feedback y ficha | `mvn test -q` + `compile -q` → 0 | `601485f` |
| Fase 6 build | FlatLaf 3.8 | `mvn test -q` → 0 | `3064a0b` |
| Fase 6 feat | `ui.gui` master-detail, roles, formularios, `--cli` | `mvn test -q` + `compile -q` → 0 | `117cfd6` |
| Fase 6 fix | G1–G4 del Judgment Day GUI | `mvn test -q` + `compile -q` → 0 | `18d1101` |
| Fase 6 fix | G5/G6 del re-juicio (acciones concurrentes y cierre de diálogos) | `mvn test -q` + `compile -q` → 0 | `4d19219` |
| Fase 6.2 feat | `PerfilVisualHelper` + tests headless | `mvn test -q` → 0 | `61ef5cc` |
| Fase 6.2 style | Rediseño editorial cálido (tema, tarjetas, ficha, línea de tiempo) | `mvn test -q` + `compile -q` → 0 | `39031a9` |

### `git log --oneline` (real)

```
39031a9 style(gui): implementar diseno editorial calido con tarjetas, tabla y linea de tiempo real
61ef5cc feat(gui): agregar PerfilVisualHelper y pruebas headless
4d19219 fix(gui): bloquear acciones concurrentes y cierre de dialogos durante guardado
18d1101 fix(gui): sacar E/S del EDT, desambiguar aportes y tipar columnas
117cfd6 feat(gui): implementar ventana master-detail con roles y formularios modales
3064a0b build(gui): agregar FlatLaf 3.8 como look and feel
4543eef docs: actualizar plan ejecutado con auditoria de seguridad y mejoras UX
601485f feat(ui): mejorar tablas, paginacion, feedback y formato de ficha
ab2b75b fix(security): remediar hallazgos SEC-01 a SEC-05 y SEC-07
d700bb2 chore: aislar .opencode en gitignore
26f0b43 docs: registrar plan ejecutado y evidencia final
bf31f91 fix(service): persistir cambios de aportes y endurecer contratos de dominio
61bf05c feat(ui): implementar menus de consola, flujo seguro y pruebas e2e
c32e89b feat(persistence): implementar almacenamiento JSON Jackson y ExportadorFicha
d69a227 feat(service): implementar repositorio, CatalogoService y benchmark <200ms
3df68a8 test(model): agregar suite unitaria completa para Cientifico
a7f175a chore: inicializar repo, configurar gitignore y consolidar SPEC y ESTADO
```

---

## 3. Evidencia del Gate final (salida real de Maven)

Comando: `.\apache-maven-3.9.9\bin\mvn.cmd test` → `exit code 0`
(`mvn compile -q` → `exit code 0`)

```
[INFO] Tests run: 144, Failures: 0, Errors: 0, Skipped: 0
[INFO] BUILD SUCCESS
```

Desglose autoritativo desde los reportes de Surefire:

| Clase | Tests |
|-------|-------|
| `model.AporteCientificoTest` | 11 |
| `model.CientificoTest` | 25 |
| `repository.ExportadorFichaTest` | 3 |
| `repository.JsonCientificoRepositoryTest` | 11 |
| `service.CatalogoServicePersistenciaTest` | 2 |
| `service.CatalogoServiceTest` | 24 |
| `ui.ConsolaTest` | 9 |
| `ui.MenuPrincipalE2ETest` | 8 |
| `ui.PaginadorTest` | 5 |
| `ui.VistaConsolaTest` | 8 |
| `ui.gui.CatalogoViewModelTest` | 15 |
| `ui.gui.CientificoTableModelTest` | 7 |
| `ui.gui.OpcionesAporteTest` | 3 |
| `ui.gui.PerfilVisualHelperTest` | 13 |
| **Total** | **144** |

### Benchmark de rendimiento

Requisito: consultas/filtros en memoria **< 200 ms** para 10.000 registros.

- Medición final: **50 ms** para inserción + 4 consultas sobre 10.000 registros.
- Rango observado en la sesión: **42–145 ms**, siempre bajo el límite.
- Método: `System.nanoTime()` con `assertTrue(milisegundos < 200)` explícito, tras calentamiento
  de JIT con 1.000 registros.

> Nota: la consola de Windows muestra el acento como `inserci�n` por la página de códigos;
> la cifra y el texto provienen de la salida real de la suite.

---

## 4. Judgment Day — etapa CLI

**Ronda 1** (objetivo `61bf05c`, dos jueces ciegos independientes):

| ID | Severidad | Hallazgo | Confirmación | Disposición |
|----|-----------|----------|--------------|-------------|
| F1 | CRITICAL | `CatalogoService.agregarAporte/removerAporte` no persistían los cambios | Ambos jueces | **Corregido** en `bf31f91` |
| F2 | WARNING | El constructor de `Cientifico` aceptaba aportes nulos/duplicados (SPEC §3.4) | Ambos jueces | **Corregido** en `bf31f91` |
| F3 | WARNING | Remover aporte inexistente lanzaba `ValidacionException` en vez de `CientificoNoEncontradoException` (SPEC §4) | Ambos jueces | **Corregido** en `bf31f91` |
| F4 | SUGGESTION | Duplicado de aporte → `IdDuplicadoException` en vez de `ValidacionException` | 1 juez | Observación |
| F5 | SUGGESTION | Escritura JSON no atómica | 1 juez | Resuelto indirectamente por SEC-02 |
| F6 | SUGGESTION | Benchmark potencialmente flaky | 1 juez | Observación |

**Ronda 2** (re-juicio acotado al delta `bf31f91`): ambos jueces sin hallazgos; Juez B
reprodujo la reversión parcial de los fixes y obtuvo exactamente los 6 fallos esperados.

```yaml
target_identity: bf31f91 (delta sobre 61bf05c)
round: 2
confirmed: []
suspect: []
contradictions: []
info: [F4, F5, F6]
fix_work_units: [bf31f91]
scoped_rejudgment: approved
terminal_state: approved
```

**JUDGMENT: APPROVED ✅**

---

## 5. Ronda de endurecimiento (seguridad + UX de consola)

### 5.1 Auditoría de seguridad (`auditoria-seguridad-java-cli`)

Alcance: `src/` completo y `pom.xml`. Resultado: **0 CRITICAL · 5 WARNING · 2 INFO**.

| ID | Severidad | Archivo:Línea | Hallazgo | Disposición |
|----|-----------|---------------|----------|-------------|
| SEC-01 | WARNING | `pom.xml:19` | Jackson 2.17.2 con advisories conocidos (OSV: 12 en databind, 4 en core) | **Corregido**: 2.23.0, OSV = 0 |
| SEC-02 | WARNING | `JsonCientificoRepository.java:117-118` | Escritura no atómica del JSON | **Corregido**: temp + `ATOMIC_MOVE` con fallback |
| SEC-03 | WARNING | `JsonCientificoRepository.java:103-104` | `[null]` → NPE; IDs duplicados silenciosos | **Corregido**: validación + `CatalogoException` |
| SEC-04 | WARNING | `ExportadorFicha.java:40` | `Files.writeString` sin charset | **Corregido**: `StandardCharsets.UTF_8` |
| SEC-05 | WARNING | `MenuAdministrador.java:107-140` | Actualización sin confirmación S/N | **Corregido**: confirmación + tests e2e |
| SEC-06 | INFO | `Consola.java:30-36` | Sin límite de longitud de entrada | Descartado por decisión del usuario (`@lean-core`) |
| SEC-07 | INFO | `PLAN_EJECUTADO.md:4` | Ruta local privada rastreada | **Corregido**: ruta relativa |

Verificación de dependencias con OSV (API pública, Maven):

| Paquete | 2.17.2 | 2.23.0 |
|---------|--------|--------|
| `jackson-databind` | 12 advisories | 0 |
| `jackson-core` | 4 advisories | 0 |
| `jackson-datatype-jsr310` | 0 | 0 |

Vectores revisados sin hallazgo: Path Traversal en nombres de ficha (`sanitizar` reemplaza
`..`, `/`, `\`), deserialización polimórfica insegura (no habilitada), vectores web (no aplica
a CLI local), secretos/binarios rastreados (ninguno), escrituras desde rol investigador
(ninguna), EOF/bucles infinitos en consola (manejados).

### 5.2 Mejoras UX (`cli-ux-design`)

Alcance respetado: solo capa `ui` y `ExportadorFicha` (sin tocar `model`/`service`).

- Tablas de ancho fijo con `String.format` y `truncar(texto, max)` que corta con `...`.
- Paginación de listados largos: `Página X de Y | Total: N` con `[N] Siguiente | [P] Anterior | [S] Salir`.
- ANSI encapsulado tras la bandera `ansiHabilitado`; desactivado por defecto cuando se inyecta un
  `PrintStream` o no hay consola interactiva.
- Feedback estandarizado `[OK]` / `[ERROR]` / `[AVISO]`, sin stacktraces al usuario.
- Encabezados de rol visibles (`MODO ADMINISTRADOR` / `MODO INVESTIGADOR`).
- `ExportadorFicha` en bloques (`FICHA CIENTÍFICA`, `[ DATOS BIOGRÁFICOS ]`,
  `[ ÁREA DE CONOCIMIENTO ]`, `[ APORTES CIENTÍFICOS ]`) con UTF-8 explícito.

---

## 6. Fase 6: Interfaz gráfica de escritorio (`ui.gui`)

### 6.1 Implementación

- Skill local `desktop-gui-design` creada en `.opencode/skills/` (ignorada por Git).
- FlatLaf 3.8 (OSV: 0 vulnerabilidades) con `FlatLightLaf.setup()` y fallback silencioso al
  Look & Feel del sistema.
- `VentanaPrincipal` master-detail con `BorderLayout`/`GridBagLayout`/`BoxLayout`, `JTable` no
  editable respaldada por `CientificoTableModel` + `TableRowSorter`, panel de detalle y barra de
  estado.
- `CatalogoViewModel` concentra rol, filtros, selección y estado `ocupado` (testeable headless).
- `DialogoCientifico` y `DialogoAporte` son modales con `JComboBox` para enums y guardado
  asíncrono con `SwingWorker`.
- Roles: `Investigador` sin acciones de escritura; confirmación `S/N` antes de actualizar,
  eliminar o remover aportes.
- Exportación con `JFileChooser` delegando en `ExportadorFicha`.
- `ui.Main`: GUI por defecto, `--cli` preserva la consola.

### 6.2 Judgment Day GUI

**Ronda 1** (objetivo `117cfd6`):

| ID | Severidad | Hallazgo | Confirmación | Disposición |
|----|-----------|----------|--------------|-------------|
| G1 | WARNING | Persistencia y exportación síncronas en el EDT | Ambos jueces | **Corregido** en `18d1101` (`SwingWorker`) |
| G2 | WARNING | Remover aporte con título+año repetidos eliminaba el primero | Ambos jueces | **Corregido** en `18d1101` (`OpcionesAporte`) |
| G3 | SUGGESTION | `crearCientifico()` sin guard `puedeCrear()` | 1 juez | **Corregido** en `18d1101` |
| G4 | SUGGESTION | Columna numérica ordenada como texto | Ambos jueces | **Corregido** en `18d1101` (`getColumnClass`) |

**Ronda 2** (re-juicio del delta `18d1101`): G1–G4 verificados como corregidos, pero aparecieron
dos WARNING causados por el propio fix:

| ID | Severidad | Hallazgo | Confirmación | Disposición |
|----|-----------|----------|--------------|-------------|
| G5 | WARNING | El estado "ocupado" no bloqueaba los botones ante cambios de selección/rol/filtro → workers concurrentes | Ambos jueces | **Corregido** en `4d19219` (estado `ocupado` en el view-model) |
| G6 | WARNING | El diálogo podía cerrarse con la X durante el guardado asíncrono | Ambos jueces | **Corregido** en `4d19219` (`DO_NOTHING_ON_CLOSE` durante el worker) |

Veredicto formal de la ronda 2: sin hallazgos CRITICAL → **APPROVED**, con G5/G6 registrados como
info. Por decisión explícita del usuario se corrigieron después en `4d19219`, sin abrir una
tercera ronda de judgment-day.

### 6.3 Conteo de tests: 122 vs 123 vs 130

- **106**: total al cierre de la etapa CLI (antes de la Fase 6).
- **123**: total tras la Fase 6 = 106 + 17 nuevos (12 de `CatalogoViewModelTest` + 5 de
  `CientificoTableModelTest`). El "122" mencionado antes fue un conteo manual erróneo; los dos
  jueces reportaron 123 de forma independiente.
- **128**: tras `18d1101` (+3 de `OpcionesAporteTest`, +2 de tipado/orden en `CientificoTableModelTest`).
- **130**: tras `4d19219` (+2 de la invariante `ocupado`). Es el total autoritativo final de
  Surefire.

### 6.4 Rediseño editorial cálido (Fase 6.2)

- `TemaEditorial` centraliza la paleta (`#F6F4EF`, `#FFFFFF`, `#FAF8F4`, `#EFECE4`, terracota
  `#C25934`/`#A84927`, semánticos de estado y peligro), la tipografía (Georgia para títulos,
  Segoe UI para cuerpo, con fallback) y los estilos FlatLaf (`arc`, `placeholderText`,
  `showClearButton`).
- `VentanaPrincipal` 1200x720 (mínimo 960x600): cabecera de 2 filas con marca, búsqueda en vivo,
  rol y área; conmutador **Tarjetas / Tabla** sincronizado con el mismo `CatalogoViewModel`;
  ficha derecha con avatar tipográfico, cuadrícula 2x2 de metadatos, síntesis, tarjetas de
  aportes y línea de tiempo real.
- Búsqueda ampliada a nombre, ID, área o título de aporte, coherente con el placeholder.
- `PanelLineaTiempo` dibuja con `Graphics2D` los hitos reales de `construirHitosCronologicos`
  (nacimiento, aportes ordenados y defunción) con tooltip por nodo.
- La barra de estado muestra conteo, último mensaje y barra de progreso indeterminada solo
  mientras `ocupado == true`.
- Se conservan G1 (`SwingWorker`), G2 (`OpcionesAporte`), G3 (guard de rol), G4 (orden
  numérico), G5 (estado `ocupado`) y G6 (cierre bloqueado durante el guardado).
- Total autoritativo tras la Fase 6.2: **144 tests** Surefire (130 previos + 13 de
  `PerfilVisualHelperTest` + 1 de búsqueda ampliada).

---

## 7. Cierre definitivo

- Gate final: `mvn test` → 144 tests, 0 fallos, `BUILD SUCCESS`; `mvn compile -q` → exit 0.
- `service` sin imports de E/S, Swing ni AWT.
- Árbol de trabajo limpio; `.opencode/` y `.atl/` ignorados por Git.
- Observaciones abiertas no bloqueantes: F4 (unificar excepción de duplicados de aportes),
  F6 (benchmark menos flaky) y SEC-06 (límite de longitud de entrada). Ninguna afecta los
  requisitos verificables de `SPEC.md`.

---

## 8. Bloque nuevo: `feat/admin-url-pulido` (rama aislada desde `v1.0-editorial`)

Objetivo: acceso admin real con modo consulta por defecto, enlace biográfico validado y pulido
visual de la ficha, sin dependencias nuevas (`pom.xml` intacto) y sin romper los 144 tests previos.

### 8.1 Implementación

- **Modelo y persistencia:** `Cientifico.urlReferencia` opcional (constructores previos intactos),
  normalización/validación estricta en `model.UrlReferencia` (solo `http`/`https` con host) y
  mixin Jackson con `urlReferencia`; JSON legado sin la propiedad carga con `null`.
- **Exportación:** `ExportadorFicha` agrega `Referencia: <url>` únicamente si existe.
- **Formulario y ficha:** `DialogoCientifico` incorpora `"Enlace de referencia (Wikipedia / biografía)"`;
  `PanelFicha` muestra `Ver biografía completa ↗` solo con URL válida y abre el navegador en un
  `SwingWorker` con validación previa y manejo seguro de errores.
- **Roles:** se elimina el selector de rol de la cabecera; la app arranca en `INVESTIGADOR` con la
  barra de gestión oculta y `Exportar Ficha` visible. `AutenticadorAdmin` valida con SHA-256 y
  `MessageDigest.isEqual`, leyendo `CATALOGO_ADMIN_HASH` o el hash demo (sin contraseña en texto
  plano). `DialogoLoginAdmin` usa `JPasswordField`; el botón alterna `Acceso Admin` / `Cerrar sesión`.
- **Pulido visual:** `PanelFicha` implementa `Scrollable` (`getScrollableTracksViewportWidth() == true`)
  con alineación izquierda uniforme; tarjeta blanca con borde `#E5E0D5` y padding de `20 px`;
  avatar fijo `80×80`; estado vacío centrado con `CardLayout`; selección inicial automática del
  primer científico visible; pluralización `1 aporte` / `1 científico`; cabecera con respiro
  horizontal y borde inferior `#E5E0D5`.

### 8.2 Commits de la rama

- `7601db5` — `feat(model): agregar urlReferencia validada con persistencia y exportacion`
- `ae70947` — `feat(gui): separar modo consulta y acceso administrador autenticado`
- `5263ffa` — `feat(gui): pulir ficha editorial, estado vacio y pluralizacion`
- Commit de documentación de este bloque (ver `git log`).

### 8.3 Evidencia de gates

- `.\apache-maven-3.9.9\bin\mvn.cmd test -q` → exit 0, **185 tests Surefire**, 0 fallos/errores.
- `.\apache-maven-3.9.9\bin\mvn.cmd compile -q` → exit 0.
- `service` sin imports de Swing/AWT; `pom.xml` sin dependencias nuevas.
- Cobertura nueva destacada: `UrlReferenciaTest` (15), ampliaciones en `CientificoTest` (33),
  `JsonCientificoRepositoryTest` (12), `AutenticadorAdminTest` (7), `PanelFichaTest` (3),
  `CatalogoViewModelTest` (20), `PerfilVisualHelperTest` (15).
- `@judgment-day`: pendiente de ejecución al congelar este commit.
