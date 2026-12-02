# Validador de Atributos ACES

Aplicación de escritorio (Java 11, Swing) que **audita archivos ACES de autopartes** contra un **catálogo maestro** de atributos y genera un reporte Excel de cumplimiento (compliance).

Para cada aplicación del archivo ACES se busca su línea de producto en el catálogo; los atributos marcados `Required` deben tener valor. El compliance es `requeridos satisfechos / requeridos totales`. El detalle de la lógica está en [`LOGICA_DEL_PROGRAMA.md`](LOGICA_DEL_PROGRAMA.md).

## Requisitos

- **JDK 11 o superior** para compilar (se compila con `--release 11`; probado con JDK 25).
- **Apache Ant**, para `ant test` y para empaquetar.
- **JDK con `jpackage`** (JDK 14 o superior), solo para generar la distribución.
- **WiX Toolset 3.x**, solo para generar el instalador `.msi`. No hace falta para el zip portable.
- Dos archivos `.xlsx`: el catálogo y el ACES a validar. No se versionan (`*.xlsx` está en `.gitignore`).

Las librerías están en `lib/` (ver [`lib/README.md`](lib/README.md)); un clon no necesita descargar nada.

## Compilar, probar y ejecutar

Desde la raíz del repositorio. Los comandos completos y verificados están en [`CLAUDE.md`](CLAUDE.md).

**PowerShell** (no usar Git Bash: parte el `;` del classpath):

```powershell
$out="$env:TEMP\aces-out"; New-Item -ItemType Directory -Force $out | Out-Null
javac --release 11 -encoding UTF-8 -cp "lib/*" -d $out (Get-ChildItem -Recurse src -Filter *.java).FullName

java "-Dfile.encoding=UTF-8" -cp "lib\*;$out" com.validador.aces.tests.TestRunner   # pruebas
java -cp "lib\*;$out" com.validador.aces.Launcher                                   # abrir la aplicación
```

**Ant** (`ant` en el PATH, o `ANT_HOME`; `build.bat <target>` también lo encuentra):

| Objetivo | Comando | Resultado |
|---|---|---|
| Compilar a `bin/` | `ant compile` | clases compiladas |
| Pruebas (falla el build si alguna falla) | `ant test` | resumen en consola |
| JAR ejecutable | `ant jar` | `dist/validador-aces.jar` y `dist/lib/` |
| Compilar, empaquetar y ejecutar | `ant run` | abre la aplicación |
| Zip portable para repartir (sin WiX) | `ant package-portable` | `installer/validador-aces-portable.zip` |
| Instalador Windows (requiere WiX 3.x) | `ant package-installer` | `installer/Validador ACES-1.0.0.msi` |
| Limpiar `bin/`, `dist/` y `docs/` | `ant clean` | — |

Las pruebas que usan los archivos reales (`catalogoDb/`, `ACES/`) se omiten si no existen; ver [`src/com/validador/aces/tests/README.md`](src/com/validador/aces/tests/README.md).

## Distribuir a otras computadoras

Hay dos formas de empaquetar. Las dos incluyen Java, así que el usuario final no necesita instalarlo.

- **Zip portable** (`ant package-portable`): se comprime `installer/validador-aces-portable.zip`. El usuario lo descomprime y abre `Validador ACES.exe`. No crea acceso directo ni entrada en el menú Inicio.
- **Instalador `.msi`** (`ant package-installer`): crea acceso en el menú Inicio y en el escritorio, y permite elegir la carpeta de instalación. Requiere WiX 3.x en la máquina donde se construye.

Las licencias de las librerías incluidas (Apache-2.0, salvo `stax2-api`, BSD de 2 cláusulas) están en [`THIRD-PARTY-LICENSES.md`](THIRD-PARTY-LICENSES.md), que viaja en ambos paquetes; el detalle de cómo se verificó cada una, en [`lib/README.md`](lib/README.md). Un ejecutable sin firma puede mostrar la advertencia de SmartScreen de Windows. El `installer.upgrade.uuid` de `build.xml` no debe cambiarse nunca: es lo que permite que una versión nueva reemplace a la anterior.

## Uso

1. **Cargar catálogo** (una vez): botón *Cargar catálogo*, elegir el `.xlsx` y la hoja (por defecto `Product Line ACES Attributes`). La aplicación guarda su ruta: al abrirse de nuevo lo carga sola y va directo a la pantalla del ACES. Si el archivo ya no está en esa ruta, avisa y pide cargarlo otra vez. *Cargar ACES* está desactivado hasta que haya catálogo.
2. **Cargar ACES**: botón *Cargar ACES*, elegir el `.xlsx` y la hoja (se propone `Applications` si existe). La pantalla informa cuántas filas se omitieron por no tener `Make`. Si ya hay un ACES cargado, pregunta si cargar el nuevo (se descartan las aplicaciones, los resultados y las estadísticas del anterior; el Historial se conserva) o seguir con el actual.
3. **Ejecutar auditoría**: se habilita cuando ambos archivos están cargados. Muestra seis tarjetas (total, 100 %, con faltantes, sin clasificar, sin requeridos y compliance promedio; las cuatro categorías suman el total) y una tabla con los atributos faltantes, los valores sospechosos y las aplicaciones sin clasificar. *Estadísticas* resume por línea de producto (con el nombre del catálogo, aunque el ACES escriba el producto de otra forma) y *Historial* lista las auditorías de la sesión.
4. **Exportar reporte**: genera un `.xlsx` con resumen, faltantes, valores sospechosos, estadísticas por línea y faltantes por número de parte. No permite sobrescribir el ACES original y pide confirmación si el archivo ya existe.
5. **Siguiente ACES**: *Nueva auditoría* vuelve a la pantalla del ACES; el catálogo se conserva.

**Valores sospechosos**: en un atributo *Required*, un error de Excel (`#N/A`, `#REF!`…, también el de un BUSCARV), una celda con solo símbolos (`-`, `*`) o con solo espacios invisibles cuenta como presente (el compliance no cambia) y se marca aparte para revisarla.

Cambiar de catálogo con un ACES cargado pide confirmación y descarta ese ACES y sus resultados, porque el ACES se lee con las columnas del catálogo. Mientras corre una carga, una auditoría o una exportación no se puede empezar otra.

## Configuración

Un archivo por usuario, `~/.validador_aces_config.properties`:

- Desde el diálogo de Configuración (botón ⚙ de la ventana): el máximo de filas de la tabla de resultados (1 000–50 000, por defecto 10 000) y el directorio de exportación por defecto.
- Automáticamente: la ruta y la hoja del último catálogo cargado (`catalogPath`, `catalogSheet`), para volver a cargarlo al abrir. Guardar la Configuración no la borra.

## Estructura

```
src/com/validador/aces/
├── models/        datos: Catalog, ProductLine, Attribute, Application, ComparisonResult…
├── parsers/       lectura de los .xlsx
├── validation/    reglas (AttributeValidator, ValidationSchema…)
├── comparison/    Comparator y métricas de compliance
├── reporting/     reporte Excel
├── gui/           interfaz Swing (incluye Ui: botones, tarjetas y tablas con la paleta)
├── tests/         pruebas con ejecutor propio (sin JUnit)
└── Launcher.java  punto de entrada
lib/               librerías (JAR)         build.xml / build.bat   compilación y empaquetado con Ant
plans/             planes de trabajo       archive/                documentos históricos
installer/         salida de empaquetado (generada, ignorada por git)
```

Cada paquete tiene su propio `README.md`.

## Documentación

- [`LOGICA_DEL_PROGRAMA.md`](LOGICA_DEL_PROGRAMA.md): cómo funciona el programa, paso a paso.
- [`CLAUDE.md`](CLAUDE.md): comandos verificados y convenciones.
- [`tasks.md`](tasks.md): plan de implementación original (con una sección de estado real al inicio).
- [`plans/aces-hardening/`](plans/aces-hardening/README.md): plan de mejoras derivado de una auditoría del código.
- [`plans/aces-hardening-2/`](plans/aces-hardening-2/README.md): segunda ronda de correcciones (catálogo recordado, cambio de ACES, valores sospechosos, métricas comunes), con el perfil de los datos reales.
- [`plans/mejoras-producto/`](plans/mejoras-producto/README.md): mejoras de producto planificadas.
- [`archive/`](archive/README.md): notas históricas de planificación y puesta en marcha (pueden estar desactualizadas), incluido el análisis de los archivos de entrada.

## Licencia

Interno - ACES Team. Las librerías incluidas tienen licencias Apache-2.0 y BSD de 2 cláusulas; ver [`THIRD-PARTY-LICENSES.md`](THIRD-PARTY-LICENSES.md) y [`lib/README.md`](lib/README.md).
