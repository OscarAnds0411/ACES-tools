# Hardening 2 (correcciones de la revisión de 2026-12-01)

Objetivo: que los números de la auditoría sean confiables y que el flujo sea
"cargar el catálogo una vez e ir cambiando de ACES". Corrige seis fallas que dan
resultados equivocados o bloquean la carga, recuerda el catálogo entre sesiones,
pide confirmación al cambiar de archivo y marca aparte los valores sospechosos
(errores de Excel, solo símbolos, solo espacios invisibles) sin tocar el
compliance. Planificado sobre la revisión `7612590` (rama `fix/gui-and-parsers`),
2026-12-01, a partir de una revisión del código hecha en la conversación.

Ejecuta en el orden de abajo salvo que las dependencias indiquen otra cosa.
Cada ejecutor: lee el plan completo antes de empezar, respeta sus condiciones de
PARADA y actualiza su fila al terminar. No hagas commit ni push salvo que el
usuario lo pida.

Comandos comunes (PowerShell, raíz del repo; línea base al planificar **120 tests**, al
cerrar **187**):

```
$out="$env:TEMP\aces-out"; New-Item -ItemType Directory -Force $out | Out-Null
javac --release 11 -encoding UTF-8 -cp "lib/*" -d $out (Get-ChildItem -Recurse src -Filter *.java).FullName
java "-Dfile.encoding=UTF-8" -cp "lib\*;$out" com.validador.aces.tests.TestRunner
# App con configuración aislada (nunca la real)
java "-Duser.home=$env:TEMP\aces-home" -cp "lib\*;$out" com.validador.aces.Launcher
```

## Decisiones del usuario

- Alcance: primero los puntos 1–6 de la revisión, antes de M1a y del resto de `mejora.md`.
- Errores de Excel: advertencia aparte, sin cambiar el compliance; solo en atributos Required de la línea.
- Marcar igual (advertencia, sin tocar el compliance) las celdas con únicamente caracteres especiales o únicamente espacios.
- Catálogo: se carga una sola vez y se guarda la ruta, que se usa hasta que el archivo no se encuentre en esa ruta. Cambiarlo en la sesión sigue siendo posible, con confirmación si hay un ACES cargado.
- Cambio de ACES: dar la opción de cargar el archivo nuevo o seguir trabajando con el actual.
- Verificar con los tres archivos reales (copias en `%TEMP%`), incluido Radec.

## Requisitos

- **R1. Alcance**: correcciones 1–6 de la revisión.
- **R2. Catálogo recordado**: tras la primera carga correcta se guardan ruta y hoja en `~/.validador_aces_config.properties`. Al abrir, la app lo carga sola en segundo plano y abre la pantalla del ACES. Si el archivo no está en la ruta o no se puede leer, avisa y se carga a mano. La ruta guardada solo se reemplaza con otra carga correcta; no se borra si falla.
- **R3. Cambiar de catálogo** en la sesión: permitido; si hay un ACES cargado, pide confirmación ("Cambiar de catálogo" / "Seguir con el actual") y, si se confirma, descarta el ACES y los resultados.
- **R4. Cambiar de ACES**: si hay uno cargado y se elige otro archivo (o el mismo), la app pregunta "Cargar el archivo nuevo" / "Seguir con el actual" (por defecto, seguir; cerrar el diálogo = seguir). Cargar el nuevo descarta en ese momento aplicaciones, resultados y estadísticas del anterior; el Historial se conserva. "Nueva auditoría" lleva a la pantalla del ACES.
- **R5. Orden y concurrencia**: "Cargar ACES" desactivado sin catálogo; una sola operación larga a la vez (carga de catálogo, carga de ACES, auditoría, exportación).
- **R6. Valores sospechosos** en atributos Required de la línea: errores de Excel, solo símbolos y solo espacios invisibles. Cuentan como presentes (el compliance no cambia) y generan una advertencia aparte, visible en la tabla, en una sección del reporte y en el resumen. Las celdas con solo espacios ASCII siguen contando como faltantes. `N/A`, `TBD` y demás textos con letras no se marcan.
- **R7. Lectura tolerante**: el catálogo acepta celdas de texto, número o fórmula; si una fila no se puede leer, el mensaje dice cuál (también en el ACES).
- **R8. Estadísticas y métricas**: agrupar por la línea resuelta del catálogo; métricas comunes para pantalla y reporte; tarjeta "Sin requeridos (N/A)"; "Con errores" pasa a "Con faltantes".
- **R9. Verificación y registro**: verificar con los tres archivos reales (copias); sin commits.

## Orden de ejecución y estado

| Plan | Título | Esfuerzo | Depende de | Estado |
|------|--------|----------|------------|--------|
| [001](001-perfil-datos-reales.md) | Registrar el trabajo y medir los datos reales | S | — | DONE |
| [002](002-sesion-una-operacion.md) | Sesión de auditoría y una operación a la vez | M | 001 | DONE |
| [003](003-confirmar-cambio-archivo.md) | Confirmar el cambio de ACES o de catálogo | S | 002 | DONE |
| [004](004-catalogo-recordado.md) | Catálogo recordado entre sesiones | M | 002, 003 | DONE |
| [005](005-catalogo-tolerante-tipos.md) | Catálogo tolerante a tipos de celda | S | 001 | DONE |
| [006](006-linea-resuelta-agrupacion.md) | Línea resuelta en cada resultado y agrupación común | S–M | 001 | DONE |
| [007](007-metricas-comunes-na.md) | Métricas comunes y tarjeta N/A | S | 006 | DONE |
| [008](008-valores-sospechosos-motor.md) | Valores sospechosos en el motor de validación | M | 007 | DONE |
| [009](009-valores-sospechosos-salidas.md) | Valores sospechosos en la tabla y en el reporte | M | 008 | DONE |
| [010](010-verificacion-docs-cierre.md) | Verificación con datos reales, documentación y cierre | M | 001–009 | DONE |

Valores de estado: TODO | IN PROGRESS | DONE | BLOCKED (motivo) | SUPERSEDED (puntero)

## Notas de dependencia

- **001 → todo**: la línea base (CRC por aplicación, conteos, tiempos) de `%TEMP%\aces-data\baseline.txt` es la referencia de 008 y 010.
- **002 → 003 → 004**: los tres tocan `MainWindow`, `CatalogLoadPanel` y `ApplicationLoadPanel`; 003 y 004 usan `AuditSession`.
- **006 → 007 → 008 → 009**: 007 calcula las métricas sobre la agrupación de 006; 008 añade conteos a `BatchSummary`; 009 muestra en tabla y reporte las advertencias de 008.
- **Planes M1a** (`plans/mejoras-producto/001` y `002`): citan líneas que este esfuerzo cambia; deben re-verificarlas antes de ejecutarse.

## Registro de reconciliación

Más reciente primero; pocas líneas por entrada.

- **2026-12-01**: 010 cerrado; **esfuerzo terminado** (sin commits). Suite 120 → 187, todas
  pasan; `ant test` BUILD SUCCESSFUL. Perfil final contra la línea base de 001 (copias en
  `%TEMP%\aces-data\`; originales con el mismo SHA-256):

  | Hoja | Aplicaciones | CRC distintos | Grupos antes → ahora | Advertencias nuevas | `compareAll` (ms, mín.) |
  |---|---:|---:|---:|---:|---:|
  | Keep `Applications` | 81 886 | 0 | 27 → 27 | 0 | 69 → 71 |
  | Radec `ACES` | 878 575 | 0 | 191 → 174 | 29 (`-`) | 252 → 249 |
  | Radec `Errores` | 8 127 | 0 | 31 → 31 | 0 | 37 → 32 |
  | Radec `Manijauto` | 447 097 | 0 | 64 → 57 | 2 (`-`) | 124 → 126 |

  En la misma sesión (10 corridas) el código nuevo tarda ×1,1–1,2 lo de HEAD. Radec
  (P3): las muestras de 001 (filas 640 628–640 632 de `ACES` y 316 515–316 519 de
  `Manijauto`) tienen la columna P (`TransmissionControlType`) vacía y el catálogo la marca
  Required en `Manual Transmission Shift Knob`: faltantes reales; ninguna fila de esa línea
  la llena en ninguna hoja. Docs al día: `LOGICA_DEL_PROGRAMA.md`, `README.md` (uso,
  configuración, licencia), `CLAUDE.md`, README de `gui`, `comparison`, `validation`,
  `parsers`, `reporting`, `models` y `tests`, `mejora.md` (P2 y P3 resueltos, M5-7 en
  parte) y `plans/mejoras-producto/README.md`. Sin verificar: clics reales de una persona
  (los arneses de `%TEMP%\aces-gui\` manejan la GUI real pero no la miran), el aspecto en
  HiDPI y el paquete: `installer/` es anterior a estos cambios (rehacer con
  `ant package-portable` o `ant package-installer`). La Javadoc con `-Xdoclint:all` da un
  error previo a este esfuerzo (`MainWindow.java:64`, tabla sin título).

  **Prueba manual pendiente (P1 ampliada)**, con la app empaquetada o `ant run`:
  1. Cargar el catálogo, cerrar y abrir: se carga solo y aparece la pantalla del ACES.
  2. Mover o renombrar el catálogo y abrir: aviso "No se encontró el catálogo guardado…"
     y pantalla del catálogo; "Cargar ACES" desactivado hasta cargar uno.
  3. Con un ACES auditado, elegir otro archivo: "Seguir con el actual" no cambia nada;
     "Cargar el archivo nuevo" deja Resultados y Estadísticas vacíos y el Historial igual.
     Elegir el mismo archivo ofrece "Volver a cargarlo"; con Radec, cambiar de hoja y
     pulsar "Cargar ACES" ofrece "Cargar la otra hoja".
  4. Con un ACES cargado, elegir otro catálogo: pregunta "Cambiar de catálogo" / "Seguir
     con el actual".
  5. Doble clic rápido en "Ejecutar auditoría": una sola entrada en el Historial.
  6. Radec `ACES`: las tarjetas suman el total (61 165 + 95 + 5 252 + 812 063 = 878 575);
     Estadísticas muestra 174 líneas con el nombre del catálogo; la tabla tiene 29 filas
     "Solo símbolos (-)".
  7. Exportar: el reporte trae "Valores Sospechosos en Atributos Requeridos"; elegir el
     ACES cargado se rechaza y elegir un reporte existente pide confirmación (Cancelar lo
     deja intacto).
  8. Guardar la Configuración y reabrir: el catálogo se sigue cargando solo.

- **2026-12-01**: 009 cerrado. `gui/ResultTableRows` (sin Swing) arma las filas:
  faltantes, valores sospechosos ("Error de Excel (#N/A)", "Solo símbolos (-)", "Solo
  espacios invisibles", en `CHELSEA_GEM`) y sin clasificar, con el tope de la
  Configuración y conteos del lote completo; la columna pasa a "Atributo" y el título
  desglosa "N registros: X faltantes · Y valores sospechosos · Z sin clasificar". El
  reporte tiene la sección "Valores Sospechosos en Atributos Requeridos" tras la de
  faltantes (5 secciones). 8 pruebas nuevas, una de ellas abre el `.xlsx` escrito (suite
  187). Arnés de GUI con exportación real (`ArnesTask9.java`): todo OK; contra HEAD fallan
  6. Desviación menor: el título ahora da el total real aunque se recorte la tabla (antes
  mostraba el número de filas visibles). Siguiente: 010.

- **2026-12-01**: 008 cerrado. `ValueQuality` clasifica (error de Excel, solo símbolos,
  solo espacios invisibles) y `AttributeValidator` añade una `WARNING`
  (`EXCEL_ERROR_VALUE` / `SYMBOLS_ONLY_VALUE` / `INVISIBLE_SPACES_VALUE`, valor en
  `invalidValue`) por cada requerido presente y sospechoso; `BatchSummary` los cuenta,
  el resumen del reporte suma dos filas y el Historial dice "Valores sospechosos: N".
  17 pruebas nuevas, entre ellas una ida y vuelta con una celda de error real (`t="e"`)
  y un BUSCARV con resultado `#N/A` (suite 179). Datos reales: CRC por aplicación igual
  a 001 en las cuatro hojas; advertencias nuevas = lo medido (29 + 2 `-` en
  EngineLiters); `compareAll` ×1,1–1,2 frente a HEAD en la misma sesión (mínimo de 10:
  Radec `ACES` 195–199 → 217–231 ms; Keep 53–57 → 59–60 ms). Arnés de GUI
  (`ArnesTask8.java`): Historial "Valores sospechosos: 3", compliance 100 % y conteos en
  el reporte; contra HEAD fallan 3. Desviación: un código de error rodeado de espacios
  invisibles también cuenta como error de Excel (el plan decía "sin espacios en los
  extremos"; no hay ninguno en los datos reales). Siguiente: 009.

- **2026-12-01**: 007 cerrado. `BatchSummary.of(...)` calcula las métricas del lote
  con las definiciones del reporte; lo usan el resumen del reporte y las tarjetas
  (ahora 6: se añade "Sin requeridos (N/A)" y "Con errores" pasa a "Con faltantes";
  cada etiqueta lleva su texto completo en el tooltip por si se corta). 5 pruebas
  nuevas (suite 162). Arnés de GUI con exportación real (`ArnesTask7.java`): las
  tarjetas suman el total y coinciden fila a fila con el resumen del `.xlsx`; contra
  HEAD fallan 3 (sin tarjeta N/A, las tarjetas suman 4 de 5). Siguiente: 008.

- **2026-12-01**: 006 cerrado. `ComparisonResult` guarda `productName` y
  `productLineName` (los llena `Comparator.buildResult`); `ResultGrouping.byProductLine`
  agrupa por la línea resuelta (sin clasificar: por `Product` normalizado con la primera
  grafía). La usan `ValidationPanel` (también para las filas de la tabla, que ya no leen
  la lista de aplicaciones) y `EndToEndTest`; `ComplianceCalculator.calculate` toma la
  línea resuelta. 8 pruebas nuevas (suite 157). Datos reales: grupos 27 / 174 / 31 / 57
  = los medidos sin distinguir mayúsculas en 001 (antes 27 / 191 / 31 / 64); CRC por
  aplicación sin cambios en las cuatro hojas y catálogo igual (38 265 líneas, 12 984
  `Required`). Siguiente: 007.

- **2026-12-01**: 005 cerrado. `ExcelCatalogParser` lee encabezados, nombre,
  categoría, subcategoría y requisitos con el texto de la celda sea cual sea su tipo
  (helper nuevo `parsers/ExcelRows`); una fórmula sin valor calculado avisa y cuenta
  como Not Required. En ambos parsers, un error inesperado dice la fila ("No se pudo
  procesar la fila N…") o, si la hoja deja de poder leerse, "…después de la fila N"
  (la fila que falla aún no se leyó, así que no se conoce su número). 4 pruebas nuevas,
  vistas fallar antes con el "Error inesperado al procesar el catálogo Excel" del punto
  4 (suite 149). Arnés de GUI (`ArnesTask5.java`): el catálogo con números y una
  fórmula carga y muestra el aviso; en HEAD, diálogo "Error de carga". Siguiente: 006.

- **2026-12-01**: 004 cerrado. `AppConfig` (sin Swing) lee y guarda la configuración
  sin borrar claves ajenas; `ConfigDialog` la usa; `MainWindow.createAndShow()` es el
  único punto de armado (Launcher y `main`) y, tras mostrar la ventana, carga el
  catálogo guardado en segundo plano. 7 pruebas nuevas (suite 145). Arnés con la app
  real en JVM separadas y `user.home` temporal (`%TEMP%\aces-gui\ArnesTask4.java`, 5
  fases, 20 comprobaciones, con el catálogo real en una ruta con acentos y espacios):
  todo OK. Contra HEAD fallan 7 (no guarda la ruta, no carga nada al abrir y guardar
  la Configuración borra una ruta escrita a mano). Desviaciones: `maxTableRows` fuera
  de 1 000–50 000 también vale 10 000 (antes, un valor así hacía fallar el diálogo de
  Configuración al abrirlo); el botón "Comenzar" de la bienvenida pasa a "Continuar:
  cargar ACES" cuando ya hay catálogo; si el catálogo guardado no se puede leer, la
  pantalla del catálogo queda con la ruta y sus hojas para reintentar. Siguiente: 005.

- **2026-12-01**: 003 cerrado. Diálogos "Cambiar de archivo ACES" (cargar el nuevo /
  volver a cargarlo / cargar la otra hoja vs. seguir con el actual) y "Cambiar de
  catálogo"; "Nueva auditoría" lleva a la pantalla del ACES. 2 pruebas nuevas de
  `discardAces` (suite 138). Desviación: además de al elegir archivo, también se
  pregunta al volver a pulsar "Cargar ACES" o "Cargar catálogo" con un ACES cargado
  (si no, esos clics reemplazaban el ACES sin preguntar); al recargar así se
  conserva la selección (archivo y hoja). Arnés con robot de diálogos
  (`%TEMP%\aces-gui\ArnesTask3.java`, 23 comprobaciones): todo OK; contra HEAD
  fallan 14. Siguiente: 004.

- **2026-12-01**: 002 cerrado. `AuditSession` (sin Swing) guarda catálogo, ACES,
  resultados y la operación en curso; `MainWindow` delega en ella y recalcula los
  botones en el mismo evento. 16 pruebas nuevas (suite 120 → 136). Arnés de GUI
  fuera del repo (`%TEMP%\aces-gui\ArnesTask2.java`, 10 comprobaciones): todo OK
  con el código nuevo; contra HEAD fallan 7 (doble auditoría con 2 entradas de
  Historial y filas duplicadas, "Ejecutar" activo durante una carga, el ACES no se
  descarta al cambiar de catálogo y AttrX sale faltante en 3 de 3 filas: punto 1
  reproducido). Desviaciones menores: una carga fallida de catálogo o ACES oculta
  su tarjeta de "cargado correctamente" (quedaba visible y engañaba); si los
  archivos cambiaran durante una carga o auditoría (no debería pasar), el resultado
  se descarta. Siguiente: 003.

- **2026-12-01**: 001 cerrado. Datos medidos con HEAD sobre copias ([memo](memo-perfil-datos.md)).
  Radec (160 MB, primera ejecución) se lee sin errores: hojas `ACES` (878 575 apps),
  `Errores` (8 127) y `Manijauto` (447 097); 95 + 68 faltantes, todos
  `TransmissionControlType` de `Manual Transmission Shift Knob`. Desviación: se
  perfilaron las tres hojas de Radec (el plan decía "por cada ACES"). Hallazgos que
  confirman el alcance: N/A = 92 % de Radec `ACES` y no sale en las tarjetas; 191
  grupos de `Product` donde hay 174; R6 marcará 31 celdas `-` (EngineLiters); no hay
  errores de Excel ni espacios invisibles reales; el catálogo real es todo texto.
  `compareAll` varía ×2 entre corridas: PARADA por tiempo se medirá HEAD vs nuevo
  en la misma sesión. Suite: 120/120. Siguiente: 002.
- **2026-12-01**: esfuerzo planificado y aprobado por el usuario. Siguiente: 001.

## Considerado y descartado

- Leer siempre todas las columnas del ACES para no depender del catálogo: más memoria; con el catálogo primero y el descarte del ACES al cambiarlo basta.
- Contar los valores sospechosos como faltantes: el usuario pidió no cambiar el compliance.

## Diferido

Resto de la revisión de 2026-12-01 (numeración de la conversación):

- (7) Posible doble escalado en HiDPI (`MainWindow.S` más el escalado propio de Java 9+) y alto mínimo que no cabe a 150 %.
- (8) Ventana sin minimizar/maximizar ni redimensionar por los bordes.
- (9) Tablas sin ordenar ni filtrar (`RowSorter`).
- (10) Reporte en una sola hoja y todos los valores como texto.
- (11) "Directorio de exportación por defecto" no afecta al reporte principal.
- (12) Contraste bajo (≈2,4:1 en botones naranjas, rojo ≈4,0:1) y sin atajos de teclado.
- (13) Sin registro de errores a archivo.
- (14) Runtime de jpackage con ~55 módulos (`jdeps`, `--add-modules`, `--strip-debug`).
- (15) Tests dentro del JAR de producción; Ant con `source`/`target` en vez de `release`.
- (18) Req 6 y 7 de `.kiro/specs/validador-atributos-aces/requirements.md` sin cumplir ni descartar.
- (19) `equals`/`hashCode` de `Application` por nombre; ~1,6 M de objetos `Attribute`; `readSheetNames` duplicado.
- M5-6 de `mejora.md`: carrera entre dos selecciones rápidas de archivo (lectura de hojas).
- El punto 16 (licencia "sin verificar" en `README.md`) se resuelve en 010.
