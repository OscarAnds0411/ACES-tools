# Paquete: gui

Interfaz Swing. Punto de entrada: `com.validador.aces.Launcher`, que instala el look and feel (`Ui.installLookAndFeel()`, Nimbus con colores de la paleta), crea `MainWindow` y registra los paneles.

## Paleta y diseño

- La paleta está definida en `MainWindow` (`WHITE`, `MINE_SHAFT`, `FLUSH_ORANGE`, `SCI_BLUE`, etc.). Los grises neutros de fondos y bordes están en `Ui`.
- Los botones y tarjetas no usan el color de fondo de Nimbus, porque Nimbus lo ignora en `JButton`. Por eso cada variante de `Ui.Button` se pinta con su propio relleno, borde y estados (hover, presionado, deshabilitado, foco).
- El toolbar oscuro usa `Ui.Kind.DARK` (borde gris claro, texto claro) para que los botones sigan legibles sobre el fondo.
- `MainWindow.px(...)` escala tamaños y espacios al DPI del monitor; úsalo en vez de números fijos.

| Clase | Rol |
|---|---|
| `MainWindow` | Ventana principal con `CardLayout` (Bienvenida, Catálogo, ACES, Resultados, Estadísticas, Historial). Guarda el estado compartido: catálogo, aplicaciones, archivo ACES, últimos resultados e historial de auditoría |
| `CatalogLoadPanel` | Elegir archivo y hoja del catálogo, cargarlo y mostrar los avisos de lectura |
| `ApplicationLoadPanel` | Elegir archivo y hoja del ACES, cargarlo (solo las columnas que conoce el catálogo) y mostrar las filas omitidas |
| `ValidationPanel` | Ejecuta la auditoría y muestra métricas y tabla de faltantes; exporta el reporte Excel |
| `StatisticsPanel` | Estadísticas por línea de producto y detalle por número de parte |
| `AuditPanel` | Historial de auditorías de la sesión; exporta a CSV |
| `ConfigDialog` | Configuración: máximo de filas de la tabla y directorio de exportación (`~/.validador_aces_config.properties`) |
| `FileDialogHelper` | Selector de archivos `.xlsx` con directorio recordado; hoy solo lo usa `AuditPanel` |
| `Ui` | Kit visual compartido: botones (`Ui.Button` con variantes `PRIMARY`, `SECONDARY`, `OUTLINE`, `DARK`), tarjetas redondeadas, campos, tablas y encabezados de página. Se pinta a mano para no depender de Nimbus |

## Comportamientos a tener en cuenta

- Leer Excel, comparar y exportar corren en un `SwingWorker`; la interfaz solo se toca en el hilo de Swing.
- Cambiar el catálogo o el ACES (o que la carga falle) **descarta los resultados** de la auditoría anterior: `MainWindow` avisa a sus oyentes (`addResultsInvalidatedListener`) y `ValidationPanel`/`StatisticsPanel` vuelven a su estado vacío.
- Exportar: no permite elegir el archivo ACES cargado, pide confirmación antes de reemplazar un archivo existente y, si falla porque el archivo está abierto en otro programa, lo explica.
- No hay pruebas automáticas de la GUI.

Ver `LOGICA_DEL_PROGRAMA.md` §4.5–4.7.
