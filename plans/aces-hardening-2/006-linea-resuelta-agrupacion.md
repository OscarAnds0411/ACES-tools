# Plan 006: Línea resuelta en cada resultado y agrupación común

> **Instrucciones para el ejecutor**: sigue el plan paso a paso, respeta las
> condiciones de PARADA del [índice](README.md) y actualiza su fila al terminar.
> No hagas commit ni push.

## Estado

- **Esfuerzo**: S–M · **Riesgo**: BAJO · **Depende de**: 001
- **Planificado en**: `7612590` (rama `fix/gui-and-parsers`), 2026-12-01

## Objetivo

Punto 5 de la revisión: las estadísticas agrupan por la misma línea que
encontró el comparador.

## Cómo

- `ComparisonResult` guarda `productLineName` (línea del catálogo; null si no se
  clasificó) y `productName` (`Product` del ACES); `Comparator.buildResult` los
  llena (en `compare` y `compareAll`).
- Nuevo `comparison/ResultGrouping.byProductLine(List<ComparisonResult>)` →
  `LinkedHashMap` en orden de aparición: clave = línea resuelta; sin clasificar
  = `Product` sin distinguir mayúsculas ni espacios extremos, con la primera
  grafía vista; vacío o null = "(sin producto)".
- `ValidationPanel` y `EndToEndTest` lo usan y dejan de depender de que
  resultados y aplicaciones vayan en el mismo orden. `ComplianceCalculator` usa
  `productLineName` cuando existe.

## Pruebas

`ResultGroupingTest` (registrada): "Brake Pad", "brake pad " y " BRAKE PAD" →
un grupo con el nombre del catálogo; dos variantes sin clasificar → un grupo;
vacío → "(sin producto)"; orden de aparición. En `ComparatorTest`: línea
resuelta y `Product` en una clasificada y una sin clasificar.

## Demo

Estadísticas muestra una fila por línea del catálogo aunque el ACES escriba el
producto de varias formas; con datos reales, el número de grupos coincide con
el medido sin distinguir mayúsculas en 001.
