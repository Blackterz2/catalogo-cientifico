# Catálogo Biográfico Científico

Aplicación de escritorio en Java para catalogar y consultar perfiles biográficos de científicos y sus aportes. Está pensada como herramienta académica de consulta para estudiantes y como gestor de fichas para el administrador, con persistencia local en un archivo JSON.

## Características principales

- **Interfaz Fluent oscura** en Swing con **FlatLaf `FlatDarkLaf` 3.8**: degradado de fondo, capas translúcidas, tipografía Segoe UI y componentes con estados de foco y hover.
- **Vista Tarjetas / Tabla** sincronizada: búsqueda, filtros por área de conocimiento, tipo de aporte y rango de fechas.
- **Línea de tiempo cronológica** de los aportes científicos dentro de la ficha de cada científico.
- **Exportación de fichas** individuales en `.txt` y `.json` con codificación UTF-8.
- **Enlaces biográficos validados** (`UrlReferencia`): solo se aceptan URI `http` o `https` con host válido; el catálogo inicial enlaza a Wikipedia en español.
- **Separación de roles**: modo investigador para consulta y exportación, y modo administrador con CRUD de científicos y aportes.
- **Acceso administrador protegido** en la interfaz gráfica mediante hash SHA-256 y comparación en tiempo constante.
- **Modo consola (`--cli`)** con menús de investigador y administrador, además de la interfaz gráfica.
- **Catálogo inicial versionado** en `catalogo.json` con 18 científicos reales y 44 aportes que cubren las seis áreas de conocimiento y los cuatro tipos de aporte. Los cambios se guardan automáticamente al operar la aplicación.

## Requisitos previos

- **Java 17** (JDK). Verificar con `java -version`.
- **Maven 3.8 o superior**. Las dependencias (Jackson, FlatLaf y JUnit 5) las descarga Maven automáticamente.
- En Windows también se puede usar el Maven local incluido en el proyecto: `.\apache-maven-3.9.9\bin\mvn.cmd`.

## Compilación, pruebas y ejecución

Los comandos se muestran para Windows PowerShell. Si Maven está en el `PATH`, usar la columna **Maven global**; si no, usar el **Maven local** del repositorio.

| Acción | Maven global | Maven local (Windows) |
| --- | --- | --- |
| Compilar | `mvn compile` | `.\apache-maven-3.9.9\bin\mvn.cmd compile` |
| Ejecutar pruebas | `mvn test -q` | `.\apache-maven-3.9.9\bin\mvn.cmd test -q` |
| Abrir la GUI | `mvn compile exec:java` | `.\apache-maven-3.9.9\bin\mvn.cmd compile exec:java` |
| Lanzar modo consola | `mvn compile exec:java "-Dexec.args=--cli"` | `.\apache-maven-3.9.9\bin\mvn.cmd compile exec:java "-Dexec.args=--cli"` |

En Linux o macOS, usar `mvn` con los mismos objetivos y argumentos (por ejemplo, `mvn compile exec:java "-Dexec.args=--cli"`). La aplicación busca y guarda el catálogo en `catalogo.json`, en el directorio desde el que se ejecuta.

## Acceso Administrador

Al abrir la interfaz gráfica se inicia el rol **Investigador** (consulta, filtros y exportación). Para entrar al modo administrador, pulsar **Acceso Admin** e introducir la contraseña.

- **Clave de demostración:** `admin2026`
- La contraseña se valida con SHA-256 (`AutenticadorAdmin`) mediante comparación en tiempo constante; no se almacena en texto plano.
- Para usar otra contraseña, definir la variable de entorno `CATALOGO_ADMIN_HASH` con el hash SHA-256 en hexadecimal (64 caracteres) de la nueva clave. Cuando la variable está definida, su valor reemplaza al hash de demostración; si no es un hash hexadecimal válido, el acceso administrador queda denegado.

Ejemplos de configuración:

```powershell
# PowerShell (sesión actual)
$env:CATALOGO_ADMIN_HASH = "hash_sha256_hex_de_64_caracteres"
```

```bat
:: Símbolo del sistema (sesión actual)
set CATALOGO_ADMIN_HASH=hash_sha256_hex_de_64_caracteres
```

```bash
# Linux / macOS
export CATALOGO_ADMIN_HASH=hash_sha256_hex_de_64_caracteres
```

El modo consola (`--cli`) permite elegir el rol desde el menú principal y ofrece las operaciones de administración y consulta.

## Estructura de paquetes

```text
src/main/java
├── model
│   ├── Cientifico.java
│   ├── AporteCientifico.java
│   ├── AreaConocimiento.java
│   ├── TipoAporte.java
│   └── UrlReferencia.java
├── repository
│   ├── CientificoRepository.java
│   ├── JsonCientificoRepository.java
│   ├── InMemoryCientificoRepository.java
│   ├── ExportadorFicha.java
│   └── MapperFactory.java
├── service
│   └── CatalogoService.java
├── ui
│   ├── Main.java
│   ├── MenuPrincipal.java
│   ├── MenuAdministrador.java
│   ├── MenuInvestigador.java
│   ├── Consola.java
│   ├── VistaConsola.java
│   ├── Paginador.java
│   └── gui/
│       ├── VentanaPrincipal.java
│       ├── PanelFicha.java
│       ├── PanelLineaTiempo.java
│       ├── CatalogoViewModel.java
│       ├── CientificoTableModel.java
│       ├── TemaFluent.java
│       ├── AutenticadorAdmin.java
│       ├── DialogoLoginAdmin.java
│       ├── DialogoCientifico.java
│       ├── DialogoAporte.java
│       └── ...
└── exception
    ├── CatalogoException.java
    ├── ValidacionException.java
    ├── CientificoNoEncontradoException.java
    └── IdDuplicadoException.java
```

- `model`: entidades y reglas de validación del dominio, sin dependencias de interfaz.
- `repository`: persistencia JSON, repositorio en memoria y exportación de fichas.
- `service`: lógica de aplicación (CRUD, búsquedas, filtros y paginación), sin imports de Swing/AWT.
- `ui` y `ui.gui`: interfaz de consola y escritorio Swing/FlatLaf.
- `exception`: jerarquía de excepciones propia del catálogo.

## Pruebas automatizadas

La suite está escrita con JUnit 5 y cubre modelo, repositorio, servicio, consola y componentes de la interfaz gráfica en modo headless. Según los reportes de Surefire, contiene **190 pruebas en 18 clases**.

```powershell
.\apache-maven-3.9.9\bin\mvn.cmd test -q
```

El resultado esperado es `exit code 0`; el comando también puede ejecutarse con `mvn test -q` si Maven está disponible globalmente.
