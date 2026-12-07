# Plan Ejecutado — Catálogo Biográfico Científico

**Fecha de cierre:** 2026-12-06
**Repositorio:** raíz del proyecto `catalogo-cientifico`
**Resultado:** fases 0–5 completadas, auditoría adversarial aprobada y rondas posteriores de
endurecimiento (seguridad + UX de consola) cerradas en verde.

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
  ui/           Main, MenuPrincipal, MenuAdministrador, MenuInvestigador,
                Consola (lectura segura + ANSI encapsulado),
                VistaConsola (tablas de ancho fijo), Paginador

src/test/java/
  model/        AporteCientificoTest, CientificoTest
  repository/   JsonCientificoRepositoryTest, ExportadorFichaTest, TestFixtures
  service/      CatalogoServiceTest, CatalogoServicePersistenciaTest
  ui/           MenuPrincipalE2ETest, ConsolaTest, PaginadorTest, VistaConsolaTest
```

**Dirección de dependencias:** `ui → service → repository (interfaz)`; las implementaciones
`InMemory`/`Json` y `ExportadorFicha` son adaptadores de salida. `service` no importa clases de
E/S (`java.io`, `java.nio`, Jackson): verificado con grep, sin coincidencias.

**Runtime observado:** JDK 21.0.10; el `pom.xml` compila con `source/target 17`.

---

## 2. Fases y commits

| Fase | Contenido | Gate | Commit |
|------|-----------|------|--------|
| 0 | Saneamiento: `git init -b main`, `.gitignore`, consolidación de `SPEC.md` y `ESTADO.md` | `mvn test -q` → 0 | `a7f175a` |
| 2 (cierre) | `CientificoTest` completo (25 casos) | `mvn test -q` → 0 | `3df68a8` |
| 3 | `CientificoRepository`, `InMemoryCientificoRepository`, `CatalogoService`, búsquedas/filtros, benchmark 10.000 registros | `mvn test -q` → 0 | `d69a227` |
| 4 | `JsonCientificoRepository`, `ExportadorFicha`, round-trip con `@TempDir` | `mvn test -q` → 0 | `c32e89b` |
| 5 | Menús de consola, captura segura, confirmación S/N, pruebas e2e | `mvn test -q` + `mvn compile -q` → 0 | `61bf05c` |
| Judgment Day | Corrección F1 CRITICAL + F2/F3 WARNING | `mvn test -q` + `mvn compile -q` → 0 | `bf31f91` |
| Docs | Ledger y evidencia en este documento | N/A | `26f0b43` |
| Chore | Aislamiento de `.opencode/` en `.gitignore` | N/A | `d700bb2` |
| Auditoría seguridad | SEC-01, SEC-02, SEC-03, SEC-04, SEC-05 y SEC-07 | `mvn test -q` + `mvn compile -q` → 0 | `ab2b75b` |
| UX consola | Tablas, paginación, ANSI seguro, feedback y ficha | `mvn test -q` + `mvn compile -q` → 0 | `601485f` |

### `git log --oneline` (real)

```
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
[INFO] Tests run: 11, Failures: 0, Errors: 0, Skipped: 0 -- in model.AporteCientificoTest
[INFO] Tests run: 25, Failures: 0, Errors: 0, Skipped: 0 -- in model.CientificoTest
[INFO] Tests run:  3, Failures: 0, Errors: 0, Skipped: 0 -- in repository.ExportadorFichaTest
[INFO] Tests run: 11, Failures: 0, Errors: 0, Skipped: 0 -- in repository.JsonCientificoRepositoryTest
[INFO] Tests run:  2, Failures: 0, Errors: 0, Skipped: 0 -- in service.CatalogoServicePersistenciaTest
[INFO] Tests run: 24, Failures: 0, Errors: 0, Skipped: 0 -- in service.CatalogoServiceTest
[INFO] Tests run:  9, Failures: 0, Errors: 0, Skipped: 0 -- in ui.ConsolaTest
[INFO] Tests run:  8, Failures: 0, Errors: 0, Skipped: 0 -- in ui.MenuPrincipalE2ETest
[INFO] Tests run:  5, Failures: 0, Errors: 0, Skipped: 0 -- in ui.PaginadorTest
[INFO] Tests run:  8, Failures: 0, Errors: 0, Skipped: 0 -- in ui.VistaConsolaTest
[INFO] Tests run: 106, Failures: 0, Errors: 0, Skipped: 0
[INFO] BUILD SUCCESS
```

### Benchmark de rendimiento

Requisito: consultas/filtros en memoria **< 200 ms** para 10.000 registros.

- Medición final: **69 ms** para inserción + 4 consultas sobre 10.000 registros.
- Rango observado en la sesión: **42–145 ms** (varía por carga y JIT), siempre bajo el límite.
- Método: `System.nanoTime()` con `assertTrue(milisegundos < 200)` explícito, tras calentamiento
  de JIT con 1.000 registros.

> Nota: la consola de Windows muestra el acento como `inserci�n` por la página de códigos;
> la cifra y el texto provienen de la salida real de la suite.

---

## 4. Judgment Day — ledger final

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

### 5.3 Observaciones abiertas (no bloqueantes)

- F4: unificar el tipo de excepción para duplicados de aportes.
- F6: separar la medición del benchmark de la inserción para reducir flakiness.
- SEC-06: límite de longitud de entrada (descartado por ahora).

Ninguna afecta los requisitos verificables de `SPEC.md`.
