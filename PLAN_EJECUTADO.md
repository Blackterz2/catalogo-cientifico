# Plan Ejecutado — Catálogo Biográfico Científico

**Fecha de cierre:** 2026-12-06
**Repositorio:** `C:\Users\black\Documents\catalogo-cientifico`
**Resultado:** todas las fases (0–5) completadas, auditoría adversarial aprobada.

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
                └─ JsonCientificoRepository  (Jackson + JavaTimeModule)
                ExportadorFicha (.txt/.json), MapperFactory (mixins Jackson)
  service/      CatalogoService (CRUD, aportes, búsquedas y filtros)
  ui/           Main, MenuPrincipal, MenuAdministrador, MenuInvestigador,
                Consola (lectura segura), VistaConsola (formato)

src/test/java/
  model/        AporteCientificoTest, CientificoTest
  repository/   JsonCientificoRepositoryTest, ExportadorFichaTest, TestFixtures
  service/      CatalogoServiceTest, CatalogoServicePersistenciaTest
  ui/           MenuPrincipalE2ETest
```

**Dirección de dependencias:** `ui → service → repository (interfaz)`; las implementaciones
`InMemory`/`Json` y `ExportadorFicha` son adaptadores de salida. `service` no importa clases de
E/S (`java.io`, `java.nio`, Jackson): verificado con grep, sin coincidencias.

**Verificaciones de arquitectura:**
- Round-trip JSON con integridad campo a campo (id, nombre, nacionalidad, fechas, área,
  síntesis y todos los aportes).
- Exportación de fichas .txt/.json en directorio temporal (`@TempDir`).
- 76 tests automatizados, incluidos e2e de consola con `ByteArrayInputStream`/`ByteArrayOutputStream`.

---

## 2. Fases y commits

| Fase | Contenido | Gate | Commit |
|------|-----------|------|--------|
| 0 | Saneamiento: `git init -b main`, `.gitignore` (Maven embebido, `target/`, IDE), consolidación de `SPEC.md` y `ESTADO.md` | `mvn test -q` → 0 | `a7f175a` |
| 2 (cierre) | `CientificoTest` completo (25 casos) | `mvn test -q` → 0 | `3df68a8` |
| 3 | `CientificoRepository`, `InMemoryCientificoRepository`, `CatalogoService`, búsquedas/filtros, benchmark 10.000 registros | `mvn test -q` → 0 | `d69a227` |
| 4 | `JsonCientificoRepository` (carga automática + guardado ante cambios), `ExportadorFicha`, round-trip con `@TempDir` | `mvn test -q` → 0 | `c32e89b` |
| 5 | Menús de consola, captura segura, confirmación S/N, pruebas e2e | `mvn test -q` + `mvn compile -q` → 0 | `61bf05c` |
| Corrección | F1 CRITICAL + F2/F3 WARNING de la auditoría adversarial | `mvn test -q` + `mvn compile -q` → 0 | `bf31f91` |

### `git log --oneline` (real)

```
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

```
[INFO] Tests run: 11, Failures: 0, Errors: 0, Skipped: 0 -- in model.AporteCientificoTest
[INFO] Tests run: 25, Failures: 0, Errors: 0, Skipped: 0 -- in model.CientificoTest
[INFO] Tests run:  2, Failures: 0, Errors: 0, Skipped: 0 -- in repository.ExportadorFichaTest
[INFO] Tests run:  7, Failures: 0, Errors: 0, Skipped: 0 -- in repository.JsonCientificoRepositoryTest
[INFO] Tests run:  2, Failures: 0, Errors: 0, Skipped: 0 -- in service.CatalogoServicePersistenciaTest
[INFO] Tests run: 24, Failures: 0, Errors: 0, Skipped: 0 -- in service.CatalogoServiceTest
[INFO] Tests run:  5, Failures: 0, Errors: 0, Skipped: 0 -- in ui.MenuPrincipalE2ETest
[INFO] Tests run: 76, Failures: 0, Errors: 0, Skipped: 0
[INFO] BUILD SUCCESS
```

### Benchmark de rendimiento

Requisito: consultas/filtros en memoria **< 200 ms** para 10.000 registros.

- Medición real (última regresión): **52 ms** para inserción + 4 consultas sobre 10.000 registros.
- Rango observado en las distintas ejecuciones: **42–71 ms**.
- Método: `System.nanoTime()` con `assertTrue(milisegundos < 200)` explícito, tras calentamiento
  de JIT con 1.000 registros.

> Nota: la consola de Windows muestra el acento como `inserci�n` por la página de códigos;
> el texto y la cifra del reporte son los de la salida real de la suite.

---

## 4. Judgment Day — ledger final

**Ronda 1** (objetivo `61bf05c`, dos jueces ciegos independientes):

| ID | Severidad | Hallazgo | Confirmación | Disposición |
|----|-----------|----------|--------------|-------------|
| F1 | CRITICAL | `CatalogoService.agregarAporte/removerAporte` no persistían los cambios (`repositorio.guardar` ausente) | Ambos jueces | **Corregido** en `bf31f91` |
| F2 | WARNING | El constructor de `Cientifico` aceptaba aportes nulos/duplicados (SPEC §3.4) | Ambos jueces | **Corregido** en `bf31f91` |
| F3 | WARNING | Remover aporte inexistente lanzaba `ValidacionException` en vez de `CientificoNoEncontradoException` (SPEC §4) | Ambos jueces | **Corregido** en `bf31f91` |
| F4 | SUGGESTION | Duplicado de aporte → `IdDuplicadoException` en vez de `ValidacionException` | 1 juez | Fuera de alcance (observación) |
| F5 | SUGGESTION | Escritura JSON no atómica (riesgo de archivo corrupto ante interrupción) | 1 juez | Fuera de alcance (observación) |
| F6 | SUGGESTION | El benchmark incluye inserción y podría ser flaky en máquina cargada | 1 juez | Fuera de alcance (observación) |

**Ronda 2** (re-juicio acotado al delta `bf31f91`):

- Juez A: sin hallazgos. F1/F2/F3 verificados; tests de regresión discriminantes.
- Juez B: sin hallazgos. Reprodujo la reversión parcial de los fixes y obtuvo exactamente los
  6 fallos esperados; sin defectos causados por la corrección.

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

## 5. Supuestos documentados

- `ExportadorFicha` vive en `repository` (adaptador de salida) para mantener `service` libre de E/S.
- El filtro por rango de fechas usa la fecha de nacimiento, con extremos inclusivos.
- La búsqueda por texto vacía devuelve todos los registros.
- El respaldo manual se guarda en `backup/` con nombre fechado; las fichas, por defecto en `fichas/`.
- El `exec-plugin` de `pom.xml` apunta a `ui.Main`, creado en la Fase 5.

## 6. Observaciones abiertas (no bloqueantes)

- F4: unificar el tipo de excepción para duplicados de aportes.
- F5: escritura atómica del JSON (temporal + move) y recuperación ante archivo corrupto.
- F6: separar la medición del benchmark de la inserción para reducir flakiness.

Ninguna de ellas afecta los requisitos verificables de `SPEC.md`.
