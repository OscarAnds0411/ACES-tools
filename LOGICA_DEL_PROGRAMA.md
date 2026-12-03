# Lógica del programa — Validador de Atributos ACES

## 1. Qué hace

El programa audita qué tan completos están los datos de **aplicaciones de autopartes** (formato ACES) frente a un **catálogo maestro** que define, por tipo de producto, qué atributos técnicos son obligatorios.

Entradas (ambas `.xlsx`):

| Entrada | Contenido | Hoja por defecto |
|---|---|---|
| **Catálogo** | Una fila por *línea de producto* y una columna por atributo, con el valor `Required`, `Optional` o `Not Required`. | `Product Line ACES Attributes` |
| **Archivo ACES** | Una fila por aplicación (Make, Model, Year, Product, PartNumber…) más columnas de atributos técnicos con sus valores. | `Applications` (o autodetectada) |

Salida: resultados en pantalla (métricas, estadísticas, historial de auditoría) y un **reporte Excel** con el detalle de faltantes.

**Idea central:** para cada aplicación se busca su línea de producto en el catálogo; los atributos `Required` de esa línea deben tener valor no vacío en la aplicación. El porcentaje de *compliance* es `requeridos satisfechos / requeridos totales`.

Tecnología: Java 11+, Swing (GUI), `fastexcel` / `fastexcel-reader` para leer y escribir Excel (JARs en `lib/`), build con Ant (`build.xml`, `build.bat`). Configuración: `~/.validador_aces_config.properties` (opciones del diálogo de Configuración y ruta del último catálogo; §6).

---

## 2. Arquitectura por paquetes

```
Launcher ──► gui ──► parsers ──► models
                 └─► comparison ──► validation ──► models
                 └─► reporting  ──► comparison / models
```

| Paquete | Responsabilidad |
|---|---|
| `Launcher` | Punto de entrada. Activa el look & feel Nimbus y, en el hilo de Swing (EDT), crea `MainWindow` y registra los paneles. |
| `models` | Datos puros: `Catalog`, `ProductLine`, `Attribute`, `AttributeRequirement`, `Application`, `ValidationError`, `ComparisonResult`, `AuditReport`, enums. |
| `parsers` | Leen los Excel y construyen los modelos (`ExcelCatalogParser`, `ExcelApplicationParser`). |
| `validation` | Reglas de validación (`Validator` y subclases), `ValidationSchema` y `ValueQuality` (valores sospechosos). |
| `comparison` | Orquesta la comparación (`Comparator`), agrupa por línea (`ResultGrouping`) y calcula métricas (`BatchSummary`, `ComplianceCalculator`, `ComplianceMetrics`, `ProductLineSummary`). |
| `reporting` | Convierte resultados en `Report`/`ReportSection` y los escribe a Excel. |
| `gui` | Ventana principal y paneles (carga de catálogo, carga de ACES, validación, estadísticas, auditoría, configuración). El estado de la sesión vive en `AuditSession` y la configuración en `AppConfig`, ambas sin Swing. |
| `tests` | Pruebas propias con `TestRunner` y `Assert` (sin JUnit). |

---

## 3. Modelo de datos

- **`Catalog`** — contiene una lista de `ProductLine`. `findProductByName()` busca por nombre **ignorando mayúsculas y espacios en los extremos**. `getAllAttributeNames()` devuelve la unión de todos los atributos de todas las líneas.
- **`ProductLine`** — una línea de producto (id, nombre, categoría, subcategoría) con su lista de `Attribute`.
- **`Attribute`** — nombre + `AttributeRequirement`. `isSatisfiedBy(valor)`:
  - si el atributo **no** es `Required` → siempre `true`;
  - si es `Required` → `false` cuando el valor es `null` o una cadena vacía/solo espacios.
- **`AttributeRequirement`** — `REQUIRED`, `OPTIONAL`, `NOT_REQUIRED`. `fromCellValue()` interpreta el texto de la celda **sin distinguir mayúsculas ni espacios en los extremos** (`required`, ` Optional `); un valor desconocido (por ejemplo `Req`) o `null` cuenta como `NOT_REQUIRED`. `isRecognized()` permite detectar esos valores desconocidos para avisar al usuario.
- **`Application`** — metadatos (`make`, `model`, `year`, `product`, `partNumber`, `mfrLabel`, `position`) y un mapa `data` con los atributos técnicos (nombre de columna → valor). `getProductName()` devuelve `product`, que es el vínculo con el catálogo.
- **`ValidationError`** — severidad (`ErrorSeverity`: `ERROR` / `WARNING`), código, mensaje, nombre de atributo y línea de producto.
- **`ComparisonResult`** — resultado por aplicación: errores, advertencias, `totalAttributes`, `validAttributes`, `invalidAttributes`, `partNumber`, `productName` (el `Product` del ACES tal cual), `productLineName` (la línea del catálogo con la que se comparó; null si quedó sin clasificar), atributos opcionales y opcionales faltantes.
- **`AuditReport` / `AuditAction`** — registro de cada comparación (usuario, acción, detalle, resumen, duración).

---

## 4. Flujo completo de ejecución

```
1. Cargar catálogo ──► Catalog              (una vez; al abrir, el guardado se carga solo)
2. Cargar ACES     ──► List<Application>   (solo columnas que existan en el catálogo)
3. Ejecutar auditoría ──► List<ComparisonResult>
4. Agrupar por línea resuelta ──► métricas y estadísticas
5. Exportar reporte Excel
6. Siguiente ACES (vuelve a 2; el catálogo se conserva)
```

La ventana principal (`MainWindow`) usa un `CardLayout` con las tarjetas `WELCOME`, `CATALOG`, `ACES`, `RESULTS`, `STATISTICS` y `AUDIT_HISTORY`. Se arma en un solo lugar, `MainWindow.createAndShow()` (lo usan `Launcher` y `MainWindow.main`). El estado compartido (catálogo, ACES, resultados y operación en curso) vive en `AuditSession` (§4.7); `MainWindow` guarda además el historial de auditoría. Los botones siguen ese estado: **Cargar ACES** necesita el catálogo, **Ejecutar** necesita catálogo y ACES, y durante una operación larga no se puede empezar otra.

Todas las operaciones pesadas (leer Excel, comparar, exportar) corren en un `SwingWorker` para no congelar la interfaz.

### 4.1 Carga del catálogo (`ExcelCatalogParser`)

1. Se listan las hojas del archivo (`readSheetNames`) para que el usuario elija; por defecto `Product Line ACES Attributes`.
2. Fila 1 = encabezados. Las columnas **0–3** son fijas (ID, nombre, y dos campos de categoría); desde la columna **4** cada encabezado es un atributo. Un encabezado vacío se omite con un aviso, **sin desplazar** las columnas siguientes (cada atributo conserva su columna original).
3. Cada fila siguiente genera una `ProductLine`:
   - sin ID → se ignora la fila en silencio;
   - sin nombre → se omite con aviso;
   - por cada atributo se crea un `Attribute` con el texto de la celda (celda vacía = `"Not Required"`); un valor que no es `Required`/`Optional`/`Not Required` genera un aviso.
4. El nombre del `Catalog` es el nombre del archivo sin extensión.
5. Los avisos de la lectura (columnas sin encabezado, filas omitidas, valores no reconocidos, fórmulas sin valor calculado) quedan en `ExcelCatalogParser.getWarnings()` (máximo 50 detallados) y `CatalogLoadPanel` los muestra en pantalla.
6. Cada celda se lee como texto sea cual sea su tipo: un nombre, una categoría o un encabezado numéricos son texto. Una fórmula sin valor calculado guardado se trata como `Not Required`, con un aviso.
7. Si una fila no se puede procesar, el error dice cuál ("No se pudo procesar la fila N…"); si la hoja deja de poder leerse, dice después de qué fila ("…después de la fila N"). El ACES se lee con la misma regla.

**Catálogo recordado.** Tras una carga correcta, la ruta y la hoja se guardan en la configuración (`catalogPath`, `catalogSheet`; §6). Al abrir la aplicación, `CatalogLoadPanel.loadSavedCatalog()` lo vuelve a cargar en segundo plano (comprobar el archivo puede tardar en una unidad de red, así que nunca se hace en el hilo de Swing) y abre la pantalla del ACES; los avisos de lectura quedan en la tarjeta y en la barra de estado, sin ventana emergente. Si el archivo ya no está en esa ruta, avisa y abre la pantalla del catálogo para cargarlo a mano; si no se puede leer, muestra la causa y deja la ruta y sus hojas para reintentar. La ruta guardada nunca se borra: solo la reemplaza otra carga correcta.

### 4.2 Carga del archivo ACES (`ExcelApplicationParser`)

1. Si no se indica hoja, se **autodetecta**: la primera hoja cuyo encabezado contenga `Make`, `Model`, `Year` y `Product`.
2. En el encabezado, las columnas `Make/Model/Year/Product` (obligatorias) y `PartNumber/MfrLabel/Position` (opcionales) son **núcleo** (insensibles a mayúsculas). **Cualquier otra columna es un atributo técnico.** Si falta una obligatoria se lanza `ParseException`.
3. **Optimización clave:** el panel le pasa al parser `catalog.getAllAttributeNames()` como `headersOfInterest`. Solo se leen las columnas de atributos que el catálogo conoce, y se guardan con el **nombre canónico del catálogo** (la coincidencia de nombres ignora mayúsculas). Esto reduce mucho la memoria en archivos de hasta 94 columnas × miles de filas.
4. Por fila: si `Make` está vacío se omite y se cuenta (`getSkippedRowCount()`); `ApplicationLoadPanel` muestra ese número, porque esas aplicaciones no se auditan ni aparecen en el reporte. Las celdas vacías se guardan como `null`.

> Por eso el catálogo va **primero**: "Cargar ACES" está desactivado sin catálogo, el panel toma el catálogo de la sesión al empezar la carga, y cambiar de catálogo descarta el ACES cargado (§4.7).

**Cambiar de ACES.** Si ya hay un ACES cargado y se elige otro archivo (o el mismo, o se vuelve a pulsar "Cargar ACES"), la aplicación pregunta: "Cargar el archivo nuevo" (o "Volver a cargarlo" / "Cargar la otra hoja") o "Seguir con el actual"; por defecto, y si se cierra el diálogo, sigue con el actual. Si se elige cargar, en ese momento se descartan las aplicaciones, los resultados y las estadísticas del ACES anterior; el Historial se conserva.

### 4.3 Validación (`Comparator` → `AttributeValidator`)

`ValidationPanel.startValidation()` llama a `comparator.compareAll(apps, catalog)` en segundo plano. Para un lote, `Comparator`:

1. Construye un **índice** `nombre-de-línea-normalizado → ProductLine` y un **caché de `ValidationSchema`** por línea (se calculan una sola vez, no por aplicación).
2. Por cada aplicación resuelve **una sola vez** su línea y su esquema en esos índices (`product`, en minúsculas y sin espacios en los extremos) y llama a `AttributeValidator.validateResolved(app, línea, esquema)`, sin volver a buscar en el catálogo. Si el catálogo tiene varias líneas con el mismo nombre, **gana la primera** (igual que `Catalog.findProductByName`, que usa `compare` para una sola aplicación).
3. `AttributeValidator`:
   - **Línea no encontrada** → un `WARNING` con código `PRODUCT_LINE_NOT_FOUND` (la aplicación queda "sin clasificar") y termina.
   - Si se encuentra → `ValidationSchema` separa los atributos en requeridos y opcionales y se revisa cada requerido con `Attribute.isSatisfiedBy`. Cada faltante genera un `ERROR` con código `MISSING_REQUIRED_ATTRIBUTE`.
   - **Valores sospechosos**: por cada atributo requerido *presente* cuyo valor es sospechoso según `ValueQuality`, una `WARNING` con el valor en `invalidValue`:
     - `EXCEL_ERROR_VALUE`: un error de Excel (`#N/A`, `#REF!`, `#VALUE!`…, sin distinguir mayúsculas ni espacios en los extremos). El `.xlsx` guarda estos códigos en inglés aunque Excel en español muestre `#N/D`; una celda de error y una fórmula (BUSCARV) que da error llegan con ese texto.
     - `SYMBOLS_ONLY_VALUE`: solo símbolos, sin ninguna letra ni número (`-`, `*`, `.`, `°`).
     - `INVISIBLE_SPACES_VALUE`: solo espacios invisibles (U+00A0, U+200B, U+FEFF, U+3000…).

     Cuentan como presentes: **el compliance no cambia**. Los opcionales y no requeridos no se revisan; una celda con solo espacios ASCII sigue siendo un faltante; `N/A`, `TBD` y demás textos con letras no se marcan.
4. Se arma el `ComparisonResult`:
   - `total` = nº de atributos requeridos de la línea;
   - `invalid` = nº de errores `MISSING_REQUIRED_ATTRIBUTE` (de la misma línea, así que `0 ≤ invalid ≤ total`);
   - `valid` = `total - invalid`;
   - lista de opcionales de la línea y cuáles faltan en la aplicación;
   - `productName` (el `Product` del ACES) y `productLineName` (el nombre de la línea en el catálogo).
   - Sin línea → total/valid/invalid = 0 y `productLineName` = null.
5. Se registra un `AuditReport` de tipo `COMPARISON` con duración y totales ("Total errores: …, Total advertencias: …, Valores sospechosos: …"); el panel lo añade al historial.

`CompositeValidator` ejecuta una lista de `Validator` y acumula errores; con `stopOnFirstCriticalError` se detiene en el primer `ERROR`. Hoy el `Comparator` ya no lo usa (solo hay un validador), por lo que `Comparator.setStopOnFirstCriticalError` se conserva por compatibilidad pero no tiene efecto.

**Validadores disponibles pero no conectados al flujo actual** (el `Comparator` solo usa `AttributeValidator`): `EnumValidator` (valor dentro de una lista), `RangeValidator` (rango numérico; ignora valores no numéricos) y `DateFormatValidator`. Existen y tienen pruebas (salvo `DateFormatValidator`), y son el punto de extensión para validar valores, no solo presencia. Conectarlos exige decidir dónde se declaran las reglas (el catálogo solo dice Required/Optional) y cambiaría la semántica del compliance.

### 4.4 Métricas (`ComplianceCalculator`)

`ResultGrouping.byProductLine` agrupa los resultados por la **línea que resolvió el comparador** (`productLineName`): como es el nombre del catálogo, "Brake Pad", "brake pad " y "BRAKE PAD" forman un solo grupo, "Brake Pad". Las sin clasificar se agrupan por `Product` sin distinguir mayúsculas ni espacios en los extremos (el grupo lleva la primera grafía vista) y las que no tienen `Product`, en `"(sin producto)"`. La usan la pantalla, las estadísticas y el reporte. Luego:

- **`BatchSummary`** — las métricas del lote, las mismas en pantalla y en el resumen del reporte. Cada aplicación cae en una de cuatro categorías, que suman el total: **sin clasificar** (advertencia `PRODUCT_LINE_NOT_FOUND`), **sin requeridos (N/A)** (clasificada, línea sin requeridos), **con faltantes** y **100 %**. El compliance promedio solo cuenta las clasificadas con requeridos ("N/A" si no hay ninguna). Aparte cuenta las aplicaciones y las celdas con valores sospechosos.
- **`ComplianceMetrics`** — `compliance % = satisfechos / totales × 100`. Si no hay atributos requeridos (`total = 0`) la métrica es **N/A** (no 0 %), para no mezclarla con aplicaciones realmente incumplidas.
- `calculateByProductLine` — suma requeridos totales y satisfechos de todas las aplicaciones de la línea (el porcentaje es ponderado por atributos, no un promedio de promedios).
- **`ProductLineSummary`** — por línea: nº de aplicaciones, requeridos totales/satisfechos, atributos opcionales y, por **número de parte**, qué requeridos y qué opcionales faltan (`PartNumberGap`). Aplicaciones sin número de parte se agrupan bajo `"(sin numero de parte)"`.
- `identifyUnmetRequiredAttributes` obtiene los faltantes leyendo los errores `MISSING_REQUIRED_ATTRIBUTE`.

### 4.5 Resultados en pantalla

`ValidationPanel` alterna entre tres estados (`IDLE` → `RUNNING` → `RESULTS`) y muestra seis tarjetas con las cifras de `BatchSummary`: Total, 100 % compliant, Con faltantes, Sin clasificar, Sin requeridos (N/A) y Compliance promedio. La tabla (`ResultTableRows`) tiene una fila por atributo requerido faltante ("Faltante"), por valor sospechoso ("Error de Excel (#N/A)", "Solo símbolos (-)", "Solo espacios invisibles") y por aplicación sin clasificar, hasta el máximo de filas de la Configuración; el título desglosa los tres conteos del lote completo. "Nueva auditoría" lleva a la pantalla del ACES. `StatisticsPanel` muestra las estadísticas por línea de producto, y `AuditPanel` el historial de auditorías de la sesión.

### 4.6 Reporte Excel (`reporting`)

`ExcelReportGenerator.generateBatchReport` crea un `Report` con cinco `ReportSection`:

1. **Resumen Ejecutivo** — las cifras de `BatchSummary`: total auditado, con 100 %, con faltantes, sin clasificar, sin requeridos (N/A), líneas auditadas, compliance promedio (solo clasificadas y con requisitos), y aparte las aplicaciones y celdas con valores sospechosos en requeridos (no afectan el compliance).
2. **Atributos faltantes** — aplicación / línea / atributo, o una fila indicando que no hay faltantes.
3. **Valores sospechosos en atributos requeridos** — aplicación / línea / atributo / tipo / valor (los espacios invisibles, por su código: `U+00A0`), o una fila indicando que no hay.
4. **Estadísticas por línea de producto** — aplicaciones, requeridos satisfechos/totales, compliance %, opcionales y números de parte con faltantes.
5. **Faltantes por número de parte** — requeridos y opcionales que faltan por cada parte.

`writeReportToFile` lo escribe con `fastexcel` con **una hoja por sección** (cada tabla en su pestaña; el nombre lo da `sheetNameFor`, con los nombres cortos de Excel para las secciones largas). `defaultReportFileFor(acesFile)` propone el nombre de salida a partir del archivo ACES. El export también corre en un `SwingWorker`.

La escritura es **atómica**: se escribe a un `.tmp` del mismo directorio y luego reemplaza al destino, de modo que un fallo (o el archivo abierto en Excel) deja intacto un reporte existente. Antes de exportar, `ValidationPanel` rechaza elegir el archivo ACES cargado (`ExcelReportGenerator.isSameFile`) y pide confirmación si el destino ya existe.

### 4.7 Coherencia del estado en la GUI

`AuditSession` (sin Swing, solo para el hilo de Swing) guarda el catálogo con su archivo y hoja, el ACES con su archivo, los resultados y la operación larga en curso, y avisa a los paneles de forma síncrona (cambio de estado, resultados invalidados, ACES descartado):

- **Otro catálogo** (o quedarse sin él porque la carga falló) **descarta el ACES y los resultados**: el ACES se leyó con las columnas del catálogo anterior. Si hay un ACES cargado, antes se pregunta "Cambiar de catálogo" / "Seguir con el actual".
- **Otro ACES** invalida los resultados y conserva el catálogo; con la confirmación de §4.2, el ACES anterior se descarta en cuanto el usuario elige cargar el nuevo.
- **Una operación larga a la vez** (carga de catálogo, carga de ACES, auditoría, exportación): `tryBeginOperation()` falla si ya hay una, y los botones de las demás se desactivan en el mismo evento, así que un doble clic en "Ejecutar" lanza una sola auditoría.
- Al invalidarse los resultados, `ValidationPanel` vuelve al estado inicial y `StatisticsPanel` muestra "Sin resultados". Así no se puede exportar un reporte que no corresponde a los archivos cargados. El Historial no se toca.

---

## 5. Decisiones de diseño relevantes

- **Coincidencia por nombre, sin distinguir mayúsculas**: producto de la aplicación ↔ nombre de la línea, y columnas ACES ↔ atributos del catálogo.
- **Producto desconocido = advertencia, no error**: no se penaliza el compliance, se reporta aparte como "sin clasificar".
- **Solo los `Required` cuentan** para el porcentaje; los `Optional` solo se reportan como información.
- **Un valor en blanco equivale a ausente**.
- **Un valor sospechoso cuenta como presente**: errores de Excel, solo símbolos o solo espacios invisibles en un requerido se informan como advertencia y no cambian el compliance.
- **El catálogo va primero y se recuerda**: se carga una vez (al abrir, el último cargado) y se van auditando ACES; cambiarlo descarta el ACES cargado.
- **Rendimiento**: índices y esquemas precalculados por lote, lectura parcial de columnas, hilos de fondo en la GUI.
- **Extensibilidad**: nuevas reglas = subclase de `Validator` agregada al `CompositeValidator`; nuevos formatos = subclase de `CatalogParser` / `ApplicationParser` / `ReportGenerator`.

---

## 6. Configuración y pruebas

- **Configuración**: un solo archivo, `~/.validador_aces_config.properties`, leído y escrito por `AppConfig`:
  - `maxTableRows`: máximo de filas de la tabla de resultados (1 000–50 000; por defecto, o si no es válido, 10 000) y `defaultExportDir`: directorio de exportación por defecto. Los edita el diálogo de Configuración (`ConfigDialog`).
  - `catalogPath` y `catalogSheet`: el último catálogo cargado correctamente, que se vuelve a cargar al abrir (§4.1).

  Cada guardado cambia solo sus claves: guardar la Configuración no borra la ruta del catálogo, y al revés.
- Pruebas en `tests/` (parsers y su tolerancia a tipos de celda, validadores y valores sospechosos, comparador y su equivalencia `compare`/`compareAll`, agrupación y métricas del lote, filas de la tabla, sesión de la GUI y configuración, idempotencia, completitud y escritura segura del reporte, extremo a extremo, ida y vuelta de Excel), ejecutadas con `TestRunner`. Las que usan los archivos reales (`catalogoDb/`, `ACES/`, no versionados) se **omiten** si faltan. Ver `src/com/validador/aces/tests/README.md`.
- Compilar, probar y ejecutar: comandos verificados en `CLAUDE.md` (PowerShell y `ant compile / test / jar / run`; `build.bat <target>` también sirve).
