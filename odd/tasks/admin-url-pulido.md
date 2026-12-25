# Feature: Acceso Admin, Enlace Biográfico y Pulido Visual

**Branch:** `feat/admin-url-pulido` (desde tag `v1.0-editorial` / `439a759`)
**Runner:** `.\apache-maven-3.9.9\bin\mvn.cmd test -q` y `compile -q`
**Política:** TDD estricto, `@lean-core` (sin dependencias nuevas), `@work-unit-commits`, cierre con `@judgment-day` (dos jueces ciegos, regla del proyecto al tocar Java).

## Specs

- **S1** (modelo `urlReferencia`): Campo opcional `urlReferencia` (`String`, `null` o vacío) en `Cientifico`; retrocompatibilidad total con constructores existentes, tests previos y JSON sin la propiedad. Si no está vacío debe ser URI válida con esquema exclusivamente `http` o `https` y host no vacío; rechazar `file:`, `javascript:`, `ftp:`, etc. con `CatalogoException` (dominio/servicio y antes de abrir el navegador). Texto vacío equivale a `null`.
- **S2** (persistencia y exportación): `ExportadorFicha` incluye línea `Referencia: <url>` cuando exista (no cuando no). JSON round-trip conserva `urlReferencia`; archivo legado sin la propiedad carga con `null`.
- **S3** (formulario GUI): `DialogoCientifico` permite ingresar/editar `"Enlace de referencia (Wikipedia / biografía)"`; lo pasa a los constructores de `Cientifico` tanto en alta como en edición.
- **S4** (enlace en ficha): `PanelFicha` muestra botón/enlace limpio `Ver biografía completa ↗` solo cuando el seleccionado tiene URL válida; al pulsar valida la URL y abre el navegador del sistema con `Desktop.getDesktop().browse(URI)` de forma segura y sin congelar el EDT ni lanzar stacktraces.
- **S5** (modo consulta por defecto): Eliminar `JComboBox` de rol de la cabecera. La aplicación inicia siempre en `RolUsuario.INVESTIGADOR`; ocultar por completo (`setVisible(false)`) la barra de acciones de administrador (`+ Nuevo Científico`, `Editar Ficha`, `Eliminar`, `+ Agregar Aporte`, `Eliminar Aporte`). En consulta quedan búsqueda, filtro por área, vista Tarjetas/Tabla, ficha, `Exportar Ficha` y enlace externo. Botón discreto `Acceso Admin` en la esquina superior derecha.
- **S6** (auth admin): `AutenticadorAdmin` testeable headless sin dependencias externas; SHA-256 con `MessageDigest` y comparación en tiempo constante (`MessageDigest.isEqual`); lee hash esperado de `CATALOGO_ADMIN_HASH` si está definida, si no usa SHA-256 de `admin2026` (sin contraseña en texto plano en el código Java). `DialogoLoginAdmin` modal con `JPasswordField`. Al autenticar: rol a `ADMINISTRADOR`, mostrar barra admin, botón pasa a `Cerrar sesión`; al cerrar sesión volver a `INVESTIGADOR` y ocultar barra. Tests unitarios headless: clave correcta, incorrecta, nula/vacía, override por hash y estado de rol.
- **S7** (pulido `PanelFicha`): contenedor del `JScrollPane` implementa `Scrollable` con `getScrollableTracksViewportWidth() == true`; todos los bloques hijos con `alignmentX == Component.LEFT_ALIGNMENT` uniforme; sin columna fantasma ni scroll horizontal. Perfil dentro de superficie blanca `#FFFFFF` con borde `#E5E0D5` y padding uniforme `20 px`.
- **S8** (avatar y estado vacío): `AvatarTipografico` fijo `80×80` (`preferredSize`, `minimumSize`, `maximumSize`) sin deformarse al maximizar. Estado vacío real con `CardLayout`: sin selección muestra vista vacía limpia y centrada, sin cajas vacías ni avatar `?`. Al iniciar la app, seleccionar automáticamente el primer científico si el catálogo no está vacío.
- **S9** (pluralización y cabecera): `"1 aportes"` → `"1 aporte"` y `"1 científicos"` → `"1 científico"` (con test en `PerfilVisualHelperTest`). Mayor respiro horizontal entre el título `"Catálogo Biográfico Científico"` y la barra de búsqueda; separar cabecera del contenido con borde inferior sutil `#E5E0D5`.
- **S10** (skill y gates): actualizar `.opencode/skills/desktop-gui-design/SKILL.md`. `mvn test -q` y `mvn compile -q` con exit 0, todos los tests previos (144) + nuevos en verde. `service` sin imports de Swing/AWT. `git status` limpio. Commits atómicos en `feat/admin-url-pulido` (modelo/url, auth admin, pulido visual). `@judgment-day` con dos jueces ciegos sobre el delta de la rama, ledger mostrado antes de cualquier merge a `main`.

## Tasks

- T1 [S1-S4] — inline — tdd RED (compilación sin `UrlReferencia`/`getUrlReferencia`) → GREEN — commit `7601db5`
- T2 [S5-S6] — inline — tdd RED (`AutenticadorAdmin` ausente) → GREEN — commit `ae70947`
- T3 [S7-S9] — inline — tdd RED (`formatearCantidad*`/`seleccionarPrimero` ausentes) → GREEN — commit `5263ffa`
- T4 [S10] — inline — docs + gates (188 tests) + judgment-day ronda 1 + corrección (JD-1 `297cf91`, JD-2 `50a87b8`, JD-3 `7aa8530`) — re-juicio pendiente

## Log

### L1 — Solicitud original del usuario (verbatim, 2026-12-25)

# BLOQUE NUEVO (RAMA `feat/admin-url-pulido`): ACCESO ADMIN, ENLACE BIOGRÁFICO Y PULIDO VISUAL

Estamos en una rama aislada partiendo del tag `v1.0-editorial` (`439a759`). Aplica TDD estricto, `@lean-core` (cero dependencias nuevas en `pom.xml`), `@work-unit-commits` y al cerrar ejecuta `@judgment-day` con dos jueces ciegos (regla del proyecto al tocar código Java). Prohibido romper los 144 tests existentes o el modo `--cli`.

## 1. Campo opcional `urlReferencia` (modelo + persistencia + exportación + seguridad)
- Agrega el campo opcional `urlReferencia` (`String`, puede ser `null` o vacío) en `Cientifico`, manteniendo 100% compatibilidad hacia atrás con constructores existentes, tests previos y archivos `catalogo.json` que no tengan esa propiedad.
- Crea una validación estricta (en dominio/servicio y antes de abrir el navegador): si `urlReferencia` no está vacío, debe ser una URI sintácticamente válida cuyo esquema sea exclusivamente `http` o `https` con host no vacío (rechazar `file:`, `javascript:`, `ftp:`, etc. con `CatalogoException`).
- Actualiza `ExportadorFicha` para incluir la línea `Referencia: <url>` cuando exista.
- Actualiza `DialogoCientifico` para permitir ingresar/editar el campo opcional `"Enlace de referencia (Wikipedia / biografía)"`.
- En `PanelFicha`, muestra un botón/enlace limpio (`Ver biografía completa ↗`) **solo cuando el científico tenga URL válida**, que abra el navegador del sistema con `Desktop.getDesktop().browse(URI)` dentro de un `try/catch` seguro (sin congelar ni lanzar stacktraces).
- Cubre todo con tests unitarios (URL válida http/https, rechazo de `file://` y `javascript:`, retrocompatibilidad JSON sin `urlReferencia` y exportación).

## 2. Separación real de roles — Opción A (Modo Consulta por defecto + Login Admin)
- Elimina el `JComboBox` de `Rol` de la cabecera de `VentanaPrincipal`.
- La aplicación debe iniciar siempre en modo `RolUsuario.INVESTIGADOR` (consulta para estudiantes):
  - **Oculta por completo (`setVisible(false)`)** la barra de acciones de administrador (`+ Nuevo Científico`, `Editar Ficha`, `Eliminar`, `+ Agregar Aporte`, `Eliminar Aporte`). El usuario/estudiante solo ve búsqueda, filtro por área, vista `Tarjetas/Tabla`, ficha biográfica, `Exportar Ficha` y el enlace externo.
  - En la esquina superior derecha coloca un botón discreto **`Acceso Admin`**.
- Implementa `AutenticadorAdmin` (testeable headless, sin dependencias externas):
  - Valida la contraseña ingresada usando `MessageDigest` (`SHA-256`) y comparación en tiempo constante (`MessageDigest.isEqual`).
  - Lee el hash esperado desde la variable de entorno `CATALOGO_ADMIN_HASH` si está definida; si no, usa el hash SHA-256 de la clave de demostración `admin2026` (nunca guardar la contraseña en texto plano en el código Java).
  - Agrega un diálogo modal limpio (`DialogoLoginAdmin`) con `JPasswordField`.
  - Al autenticarse correctamente, cambia `CatalogoViewModel` a `RolUsuario.ADMINISTRADOR`, muestra la barra de acciones de administrador y cambia el botón de cabecera a **`Cerrar sesión`** (al cerrar sesión vuelve a `INVESTIGADOR` y oculta nuevamente la barra de gestión).
- Agrega tests unitarios headless para `AutenticadorAdmin` (clave correcta, incorrecta, nula/vacía y override por hash) y estado de rol.

## 3. Pulido visual de `PanelFicha` y `VentanaPrincipal` (corregir fallos de la captura)
Actualiza `.opencode/skills/desktop-gui-design/SKILL.md` y corrige los defectos reales detectados en pantalla:
1. **Eliminar columna fantasma y scroll horizontal:** Haz que el contenedor interno del `JScrollPane` de `PanelFicha` implemente `Scrollable` con `getScrollableTracksViewportWidth() == true` y garantiza `setAlignmentX(Component.LEFT_ALIGNMENT)` uniforme en todos los bloques hijos, de modo que encabezado, metadatos `2×2`, síntesis y aportes/línea de tiempo compartan exactamente el mismo margen izquierdo y nunca generen scroll horizontal.
2. **Encapsular ficha en tarjeta editorial:** Renderiza el perfil dentro de una superficie blanca (`#FFFFFF`) con borde `#E5E0D5` y padding uniforme (`20 px`).
3. **Avatar cuadrado fijo:** Fija `preferredSize`, `minimumSize` y `maximumSize` de `AvatarTipografico` en `80×80 px` para evitar que se deforme verticalmente al maximizar la ventana.
4. **Estado vacío real (`CardLayout`) y selección inicial:** Si no hay selección, muestra una vista vacía limpia y centrada (sin cajas vacías ni avatar `?`). Al iniciar la app, selecciona automáticamente el primer científico si el catálogo no está vacío.
5. **Pluralización y cabecera:** Corrige `"1 aportes"` → `"1 aporte"` y `"1 científicos"` → `"1 científico"` (con test en `PerfilVisualHelperTest`), da mayor respiro horizontal entre el título `"Catálogo Biográfico Científico"` y la barra de búsqueda, y separa visualmente la cabecera del contenido con un borde inferior sutil `#E5E0D5`.

## 4. Gates, auditoría y entrega
1. Ejecuta `.\apache-maven-3.9.9\bin\mvn.cmd test -q` y `compile -q` (`exit code 0`, todos los tests previos + los nuevos en verde).
2. Verifica que `service` siga sin imports de Swing/AWT y que `git status` esté limpio.
3. Haz commits atómicos en `feat/admin-url-pulido` (separando modelo/url, autenticación admin y pulido visual).
4. Ejecuta `@judgment-day` con dos jueces ciegos sobre el delta de esta rama y muéstrame el ledger antes de hacer merge a `main`.

---

## Ledger Judgment Day — Ronda 1 (2026-12-25)

**Target congelado:** `85562d149c77c19640016cd1c54664ad10e90edd` (tree `4c015b85718656e02f70bfcded716f4dc3a7661d`), delta `439a759..85562d1`.
**Jueces:** `judge A` (`ses_d51917459ffeeqzFNPfb2apSey`) y `judge B` (`ses_d51917457ffeyvg5n0v6zlb3ru`), ambos read-only, mismo alcance y criterios, completados.

| ID | Severidad A/B | Estado | Hallazgo |
| --- | --- | --- | --- |
| JD-1 | WARNING / CRITICAL | Contradicción de severidad — escalado | `MenuAdministrador.java:139-140` edita con el constructor de 8 args y borra la `urlReferencia` existente al actualizar por `--cli`. Confirmado determinísticamente por ambos; A lo clasifica WARNING y B CRITICAL. |
| JD-2 | WARNING / WARNING | Confirmado WARNING (info) | `PanelFicha.java:131-136`: el avatar en `BorderLayout.WEST` se estira a la altura del encabezado cuando aparece el botón de biografía; `PanelFichaTest` solo valida min/pref/max, no bounds reales. |
| JD-3 | WARNING / WARNING | Confirmado WARNING; causalidad contradictoria (A: pre-existing, B: introduced) | `CatalogoViewModel.java:24` sigue con `rol = ADMINISTRADOR` por defecto; `VentanaPrincipal` lo corrige explícitamente, pero el modelo headless falla abierto. Pre-existente a este bloque. |
| JD-4 | WARNING / — | Descartado — riesgo aceptado para la demo (no es falso positivo) | `AutenticadorAdminTest.java:23,50,66,67` contiene el literal `admin2026` como contraseña demo esperada por diseño del test; producción solo guarda el hash SHA-256. No se modifica el test. |

**Conteo ronda 1:** `confirmed severe = 0`, `confirmed warnings = 2`, `suspect = 1`, `contradictions = 2` (severidad JD-1, causalidad JD-3), `info = 1`.
**Veredicto preliminar:** `JUDGMENT: ESCALATED ⚠️` — JD-1 es pérdida silenciosa de datos en `--cli` y requiere decisión humana antes de la ronda 1 de corrección.

### Corrección — Ronda 1 (2026-12-25, autorizada por el usuario)

| ID | Disposición | Commit | Evidencia |
| --- | --- | --- | --- |
| JD-1 | Corregido | `297cf91` | `MenuAdministrador.java:139-140` ahora usa el constructor de 9 args con `actual.getUrlReferencia()`. Test E2E `MenuPrincipalE2ETest#flujoAdministrador_actualizarConservaUrlReferencia`: RED (`urlReferencia` era `null`) → GREEN. |
| JD-2 | Corregido | `50a87b8` | `PanelFicha.crearCabecera()` envuelve el avatar en un `JPanel` transparente con `GridBagLayout` de `80×80` fijo y anclaje `NORTHWEST`. Test de layout `PanelFichaTest#avatarMantieneOchentaPorOchentaAlMostrarElEnlaceDeBiografia`: RED (alto `103`) → GREEN (`80×80`). |
| JD-3 | Corregido | `7aa8530` | `CatalogoViewModel` inicia en `RolUsuario.INVESTIGADOR` (fail-closed). Las pruebas que asumen escritura (`rolAdministrador_conSeleccion_habilitaEscritura`, `sinSeleccion_noHayAccionesSobreRegistro`, `puedeRemoverAporte_soloSiElSeleccionadoTieneAportes`, `alLiberarOcupado_seRestauraLaHabilitacionSegunElEstado`) asignan `ADMINISTRADOR` explícitamente sin quitar aserciones; test nuevo `rolInicial_esInvestigadorYFallaCerrado`: RED (`Administrador`) → GREEN. |
| JD-4 | Descartado — riesgo aceptado para la demo | — | No se modifica `AutenticadorAdminTest`; el literal `admin2026` es la clave demo esperada por el test y producción solo almacena el hash SHA-256. |

**Usos del constructor de 8 argumentos de `Cientifico`:** el único uso en producción es `MenuAdministrador.java:139` (corregido); los demás usos están en tests y fixtures que crean científicos sin URL de forma intencional. `DialogoCientifico` y la persistencia JSON conservan `urlReferencia` (constructor de 9 argumentos).

**Auditoría de acceso admin (JD-3):** las operaciones de escritura de la GUI se restringen únicamente en la capa UI: `VentanaPrincipal` deshabilita botones con `modelo.puede*()` y cada handler vuelve a comprobar `modelo.puede*()` antes de mutar (`VentanaPrincipal.java:537-608`). `CatalogoService` y el dominio no tienen autorización propia; el modo `--cli` (`MenuPrincipal`) no autentica y permite elegir Administrador directamente. No existe otra barrera fuera de la UI.

**Gates de la corrección:** `mvn test -q` exit 0 (188 tests), `mvn compile -q` exit 0, `service` sin imports Swing/AWT, `git status` limpio.

**Re-juicio acotado (ronda 1 de corrección):** los jueces ciegos `jd-judge-a` (`ses_d516fa16effep41U7YBujnc69E`) y `jd-judge-b` (`ses_d516fa16cffeVh3lAKR33g0NFT`) revisaron únicamente el ledger congelado (`9e7becf:odd/tasks/admin-url-pulido.md`) y el delta inmutable `596a819..7aa8530`; ambos devolvieron `findings: []`, sin defectos causados por las correcciones. `confirmed severe = 0`, `suspect = 0`, `contradictions = 0`, `info = 4` (JD-1..JD-3 corregidos, JD-4 descartado). **Veredicto: `JUDGMENT: APPROVED ✅`.** Sin merge a `main`; la entrega queda bajo decisión humana.
