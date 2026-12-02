# Plan 005: Catálogo tolerante a tipos de celda

> **Instrucciones para el ejecutor**: sigue el plan paso a paso, respeta las
> condiciones de PARADA del [índice](README.md) y actualiza su fila al terminar.
> No hagas commit ni push.

## Estado

- **Esfuerzo**: S · **Riesgo**: BAJO · **Depende de**: 001
- **Planificado en**: `7612590` (rama `fix/gui-and-parsers`), 2026-12-01

## Objetivo

Punto 4 de la revisión y R7: una celda numérica o con fórmula ya no hace fallar
la carga del catálogo y los errores inesperados dicen la fila.

## Cómo

- En `ExcelCatalogParser`, reemplazar `getCellAsString` (lanza excepción si la
  celda no es de texto) por una lectura con `getCellText` en encabezados,
  nombre, categoría, subcategoría y requisitos. Mismo resultado para celdas de
  texto.
- Una celda de fórmula sin valor calculado genera un aviso y se trata como Not
  Required, igual que una vacía.
- En ambos parsers, una excepción inesperada al procesar una fila se convierte
  en `ParseException` con "fila N" (`Row.getRowNum()`, base 1).
- No extraer `columnLetter` (lo hará M1a).

## Pruebas

Primero, y deben fallar hoy: catálogo escrito con fastexcel con categoría
numérica, nombre de línea numérico y una celda de requisito con fórmula → se
carga, con el aviso de la fórmula y los valores esperados. Las pruebas con el
catálogo real siguen dando 38 265 líneas.

## Demo

Un catálogo con números y fórmulas carga en la GUI y muestra los avisos en lugar
de "Error inesperado".
