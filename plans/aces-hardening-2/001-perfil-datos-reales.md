# Plan 001: Registrar el trabajo y medir los datos reales

> **Instrucciones para el ejecutor**: sigue el plan paso a paso, respeta las
> condiciones de PARADA del [índice](README.md) y actualiza su fila al terminar.
> No hagas commit ni push. Datos reales: solo copias en `%TEMP%\aces-data\`.

## Estado

- **Esfuerzo**: S · **Riesgo**: BAJO (sin código de producto) · **Depende de**: —
- **Planificado en**: `7612590` (rama `fix/gui-and-parsers`), 2026-12-01

## Objetivo

Dejar el plan en el repo y medir, sin cambiar código de producto, cómo se
comportan hoy los tres archivos reales. La línea base sirve a 008 y 010.

## Cómo

- Crear este índice y un archivo por tarea (001–010).
- Copiar el catálogo, Keep on Green y Radec a `%TEMP%\aces-data\`; compilar HEAD
  a partir de `git archive HEAD src` en una carpeta temporal.
- Programa auxiliar fuera del repo que siga el flujo de la GUI (catálogo → ACES
  con `catalog.getAllAttributeNames()` → `compareAll` → agrupar por `Product` tal
  cual) y registre por cada ACES: totales (100 %, con faltantes, sin clasificar,
  N/A), compliance promedio, tiempo de `compareAll`, CRC32 por aplicación de
  (nombre, total, válidos, inválidos, códigos y atributos de error ordenados) y
  su combinación; grupos por `Product` tal cual vs. sin distinguir mayúsculas ni
  espacios extremos; valores que serían sospechosos (reglas de 008) en atributos
  Required de su línea, por tipo, y como dato informativo en todas las columnas
  de atributos. En el catálogo, contar las celdas no texto por columna y tipo.
- Radec (primera ejecución): si HEAD no lo puede leer, registrar el error y
  seguir; si tiene faltantes, anotar hasta 5 aplicaciones (fila de Excel y
  atributo) para revisarlas en 010.
- Guardar los conteos en [`memo-perfil-datos.md`](memo-perfil-datos.md) (sin
  volcar datos del negocio) y la línea base en `%TEMP%\aces-data\baseline.txt`.

## Pruebas

No aplica. La suite sigue en 120.

## Demo

El memo muestra, por archivo, las métricas actuales, cuántos valores
sospechosos y variantes de nombre hay, las celdas no texto del catálogo y el
primer resultado de Radec.
