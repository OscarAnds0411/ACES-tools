# Plan 008: Valores sospechosos en el motor de validación

> **Instrucciones para el ejecutor**: sigue el plan paso a paso, respeta las
> condiciones de PARADA del [índice](README.md) y actualiza su fila al terminar.
> No hagas commit ni push. PARADA si el compliance de alguna aplicación real
> cambia respecto a la línea base de 001.

## Estado

- **Esfuerzo**: M · **Riesgo**: MEDIO (toca el validador) · **Depende de**: 007
- **Planificado en**: `7612590` (rama `fix/gui-and-parsers`), 2026-12-01

## Objetivo

Punto 3 de la revisión y R6: los valores sospechosos de atributos Required
generan advertencias sin cambiar el compliance.

## Cómo

- Nuevo `validation/ValueQuality.classify(Object)` → OK, EXCEL_ERROR,
  SYMBOLS_ONLY, INVISIBLE_SPACES_ONLY. Orden: (1) error de Excel si el texto sin
  espacios extremos coincide, sin distinguir mayúsculas, con `#NULL!`,
  `#DIV/0!`, `#VALUE!`, `#REF!`, `#NAME?`, `#NUM!`, `#N/A`, `#GETTING_DATA`,
  `#SPILL!`, `#CALC!`, `#FIELD!`, `#BLOCKED!`, `#UNKNOWN!`, `#CONNECT!`,
  `#BUSY!`, `#PYTHON!`; (2) sin caracteres en blanco (`isWhitespace`,
  `isSpaceChar`, U+200B–U+200D, U+2060, U+FEFF) no queda nada → solo espacios
  invisibles; (3) lo que queda no tiene letras ni números Unicode → solo
  símbolos; (4) si no, OK. Valores no String → OK. Método para mostrar el valor
  (espacios invisibles por su código, p. ej. `U+00A0`).
- `AttributeValidator.validateResolved`: por cada Required presente y
  sospechoso, un `WARNING` con `EXCEL_ERROR_VALUE`, `SYMBOLS_ONLY_VALUE` o
  `INVISIBLE_SPACES_VALUE`, atributo, línea y valor en `invalidValue`. Optional
  y Not Required no se revisan.
- `BatchSummary` suma aplicaciones y celdas sospechosas; el resumen del reporte
  añade dos filas; `Comparator.recordBatchAudit` incluye "Valores sospechosos: N".

## Pruebas

Primero: `ValueQualityTest` (registrada) con tabla de casos (`½`, `-1`, `A-1`,
`N/A`, `TBD`, `0`, `2.5` → OK). `AttributeValidatorTest`: `#N/A`, `-` y U+00A0
en un Required → 0 errores, 1 advertencia con código y valor, compliance 100 %;
en Optional o Not Required → sin advertencia; solo espacios ASCII → faltante.
`ComparatorEquivalenceTest`: caso con valores sospechosos. Ida y vuelta con un
ACES escrito con fastexcel.

## Demo

Un ACES sintético con `#N/A`, `-` y U+00A0 en Required da el mismo compliance;
el Historial muestra "Valores sospechosos: 3". Con datos reales: CRC igual al de
001 y advertencias nuevas = lo medido.
