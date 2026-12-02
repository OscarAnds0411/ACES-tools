# Paquete: gui

Interfaz Swing. Punto de entrada: `com.validador.aces.Launcher`, que instala el look and feel (`Ui.installLookAndFeel()`, Nimbus con colores de la paleta), crea `MainWindow` y registra los paneles.

## Paleta y diseño

- La paleta está definida en `MainWindow` (`WHITE`, `MINE_SHAFT`, `FLUSH_ORANGE`, `SCI_BLUE`, etc.). Los grises neutros de fondos y bordes están en `Ui`.
- Los botones y tarjetas no usan el color de fondo de Nimbus, porque Nimbus lo ignora en `JButton`. Por eso cada variante de `Ui.Button` se pinta con su propio relleno, borde y estados (hover, presionado, deshabilitado, foco).
- El toolbar oscuro usa `Ui.Kind.DARK` (borde gris claro, texto claro) para que los botones sigan legibles sobre el fondo.
- `MainWindow.px(...)` escala tamaños y espacios al DPI del monitor; úsalo en vez de números fijos.

| Clase | Rol |
|---|---|
| `MainWindow` | Ventana principal con `CardLayout` (Bienvenida, Catálogo, ACES, Resultados, Estadísticas, Historial). `createAndShow()` es el único punto de armado (lo usan `Launcher` y `main`) y, tras mostrarla, carga el catálogo guardado. Delega el estado en `AuditSession`, guarda el historial de auditoría y activa los botones según la sesión |
| `AuditSession` | Estado de la sesión, **sin Swing**: catálogo (con archivo y hoja), ACES (con archivo), resultados y operación larga en curso; descarta el ACES al cambiar de catálogo y avisa a los paneles |
| `AppConfig` | Configuración (`~/.validador_aces_config.properties`), **sin Swing**: máximo de filas, directorio de exportación y ruta y hoja del último catálogo; cada guardado cambia solo sus claves |
| `CatalogLoadPanel` | Elegir archivo y hoja del catálogo, cargarlo, guardar su ruta y mostrar los avisos de lectura; `loadSavedCatalog()` lo carga al abrir. Con un ACES cargado, pide confirmación antes de cambiar de catálogo |
| `ApplicationLoadPanel` | Elegir archivo y hoja del ACES, cargarlo (solo las columnas que conoce el catálogo) y mostrar las filas omitidas. Con un ACES cargado, pregunta si cargar el nuevo o seguir con el actual |
| `ValidationPanel` | Ejecuta la auditoría y muestra las seis tarjetas (`BatchSummary`) y la tabla (`ResultTableRows`); exporta el reporte Excel |
| `ResultTableRows` | Filas de la tabla de resultados, **sin Swing**: faltantes, valores sospechosos y sin clasificar, con el tope de filas y los conteos del lote |
| `StatisticsPanel` | Estadísticas por línea de producto y detalle por número de parte |
| `AuditPanel` | Historial de auditorías de la sesión; exporta a CSV |
| `ConfigDialog` | Configuración: máximo de filas de la tabla y directorio de exportación (con `AppConfig`) |
| `FileDialogHelper` | Selector de archivos `.xlsx` con directorio recordado; hoy solo lo usa `AuditPanel` |
| `Ui` | Kit visual compartido: botones (`Ui.Button` con variantes `PRIMARY`, `SECONDARY`, `OUTLINE`, `DARK`), tarjetas redondeadas, campos, tablas y encabezados de página. Se pinta a mano para no depender de Nimbus |

## Comportamientos a tener en cuenta

- Leer Excel, comparar y exportar corren en un `SwingWorker`; la interfaz solo se toca en el hilo de Swing. `AuditSession` también es solo para el hilo de Swing.
- **Una operación larga a la vez** (carga de catálogo, carga de ACES, auditoría, exportación): cada una empieza con `session.tryBeginOperation()` y termina con `endOperation()` en el `finally` de `done()`. Los botones se recalculan en el mismo evento, así que un segundo clic ya los encuentra desactivados.
- Cambiar de catálogo **descarta el ACES** (y sus resultados); cambiar de ACES **descarta los resultados**. Los paneles escuchan a la sesión (`addResultsInvalidatedListener`, `addAcesDiscardedListener`) y vuelven a su estado vacío. El Historial no se toca.
- Exportar: no permite elegir el archivo ACES cargado, pide confirmación antes de reemplazar un archivo existente y, si falla porque el archivo está abierto en otro programa, lo explica.
- La lógica sin Swing (`AuditSession`, `AppConfig`, `ResultTableRows`) tiene pruebas automáticas; los paneles se probaron con arneses temporales fuera del repo (ver `plans/aces-hardening-2/README.md`).
- Para probar la app sin tocar la configuración real: `java -Duser.home=<carpeta temporal> …`.

Ver `LOGICA_DEL_PROGRAMA.md` §4.5–4.7.
