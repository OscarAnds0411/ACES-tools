# Plan 007: Métricas comunes y tarjeta N/A

> **Instrucciones para el ejecutor**: sigue el plan paso a paso, respeta las
> condiciones de PARADA del [índice](README.md) y actualiza su fila al terminar.
> No hagas commit ni push.

## Estado

- **Esfuerzo**: S · **Riesgo**: BAJO · **Depende de**: 006
- **Planificado en**: `7612590` (rama `fix/gui-and-parsers`), 2026-12-01

## Objetivo

Punto 6 de la revisión: pantalla y reporte muestran las mismas cifras y las
tarjetas suman el total.

## Cómo

- Nuevo `comparison/BatchSummary.of(Map<String, List<ComparisonResult>>)` con
  total, 100 %, con faltantes, sin clasificar, N/A, compliance promedio (solo
  clasificadas con requeridos; sin ninguna → "N/A") y líneas auditadas, con las
  definiciones actuales del reporte: sin clasificar = advertencia
  `PRODUCT_LINE_NOT_FOUND`; N/A = clasificada con 0 requeridos; con faltantes =
  aplicable con inválidos > 0; 100 % = aplicable sin inválidos.
- `ExcelReportGenerator.buildBatchSummarySection` y `ValidationPanel` lo usan.
- Tarjetas: 6; se añade "Sin requeridos (N/A)" y "Con errores" pasa a "Con
  faltantes".

## Pruebas

`BatchSummaryTest` (registrada): lote mixto (conteos, total = suma de las
cuatro categorías, promedio), lote vacío; el resumen del reporte coincide con
`BatchSummary`; las pruebas actuales del reporte siguen pasando.

## Demo

Las tarjetas suman el total y coinciden con el resumen del reporte exportado.
