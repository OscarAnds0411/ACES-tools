# Plan 009: Valores sospechosos en la tabla y en el reporte

> **Instrucciones para el ejecutor**: sigue el plan paso a paso, respeta las
> condiciones de PARADA del [índice](README.md) y actualiza su fila al terminar.
> No hagas commit ni push.

## Estado

- **Esfuerzo**: M · **Riesgo**: BAJO · **Depende de**: 008
- **Planificado en**: `7612590` (rama `fix/gui-and-parsers`), 2026-12-01

## Objetivo

R6: el usuario ve dónde están los valores sospechosos.

## Cómo

- Extraer el armado de filas de `ValidationPanel.populateUI` a
  `gui/ResultTableRows` (sin Swing; respeta el máximo de filas y devuelve los
  conteos).
- Filas nuevas con Estado "Error de Excel (#N/A)", "Solo símbolos (-)" o "Solo
  espacios invisibles"; la columna "Atributo Faltante" pasa a "Atributo"; el
  Estado sospechoso en `MainWindow.CHELSEA_GEM` negrita (≈5,7:1 sobre blanco);
  el título de la tabla desglosa faltantes, sospechosos y sin clasificar.
- `ExcelReportGenerator`: sección "Valores Sospechosos en Atributos Requeridos"
  tras la de faltantes (Aplicacion, Linea de Producto, Atributo, Tipo, Valor);
  si no hay, una fila "Sin valores sospechosos en atributos requeridos".

## Pruebas

`ResultTableRowsTest` (registrada: contenido, orden, tope de filas);
`ExcelReportGeneratorTest` pasa de 4 a 5 secciones; prueba que escribe el
reporte, lo abre con fastexcel-reader y encuentra la sección y una fila.

## Demo

La tabla muestra filas "Error de Excel (#N/A)" y el reporte exportado tiene la
sección nueva.
