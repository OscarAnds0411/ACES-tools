# Plan 002: Sesión de auditoría y una operación a la vez

> **Instrucciones para el ejecutor**: sigue el plan paso a paso, respeta las
> condiciones de PARADA del [índice](README.md) y actualiza su fila al terminar.
> No hagas commit ni push.

## Estado

- **Esfuerzo**: M · **Riesgo**: MEDIO (GUI sin pruebas automáticas) · **Depende de**: 001
- **Planificado en**: `7612590` (rama `fix/gui-and-parsers`), 2026-12-01

## Objetivo

Corregir los puntos 1 y 2 de la revisión y R5: el ACES nunca queda filtrado por
otro catálogo y no pueden correr dos operaciones largas a la vez.

## Cómo

- Nuevo `gui/AuditSession`, sin imports de Swing ni AWT, documentado como "solo
  en el EDT". Estado: catálogo (con archivo y hoja), aplicaciones (con archivo
  ACES), resultados por línea y operación en curso. Métodos:
  `tryBeginOperation()`/`endOperation()`, `setCatalog(Catalog, File, String)`,
  `setAces(List<Application>, File)`, `discardAces()`,
  `setResults`/`getResults`/`invalidateResults()`, `hasCatalog()`, `hasAces()`,
  `canLoadAces()`, `canRun()`. Cambiar de catálogo (incluido a `null`) descarta
  el ACES y los resultados; reasignar la misma instancia no descarta nada.
  Oyentes síncronos: cambio de estado, resultados invalidados, ACES descartado.
- `MainWindow` crea la sesión, sus getters delegan en ella y recalcula los
  botones en el mismo evento (sin `invokeLater`): "Cargar catálogo" y "Salir"
  sin operación; "Cargar ACES" además con catálogo (tooltip "Cargue primero el
  catálogo"); "Ejecutar auditoría" si `canRun()`. Se eliminan
  `setButtonsEnabled`/`setRunEnabled`.
- Cada operación larga (carga de catálogo, carga de ACES, auditoría,
  exportación) empieza con `tryBeginOperation()` y termina con `endOperation()`
  en el `finally` de `done()`. Leer nombres de hoja no es operación larga.
- `ApplicationLoadPanel` toma el catálogo en el EDT antes del worker y se niega
  a cargar sin catálogo; al descartarse el ACES limpia su tarjeta, el archivo y
  el selector de hoja.
- `ValidationPanel.populateUI` vacía la tabla al empezar; Exportar y Nueva
  auditoría se desactivan durante una operación.

## Pruebas

`AuditSessionTest` (registrada en `TestRunner`): estado inicial; con catálogo →
`canLoadAces`; con ACES → `canRun`; otro catálogo o `null` descarta ACES y
resultados y avisa una vez a cada oyente; misma instancia no descarta; otro ACES
invalida resultados y conserva el catálogo; segundo `tryBeginOperation` → false;
`canRun`/`canLoadAces` false durante una operación; `endOperation` las restaura.

## Demo

Sin catálogo, "Cargar ACES" desactivado; doble clic en "Ejecutar" → una sola
auditoría; durante una carga, "Ejecutar" desactivado. Arnés temporal fuera del
repo con `MainWindow` y paneles sin mostrar, más control negativo contra HEAD.
