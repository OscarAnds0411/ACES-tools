# Plan 010: Verificación con datos reales, documentación y cierre

> **Instrucciones para el ejecutor**: sigue el plan paso a paso, respeta las
> condiciones de PARADA del [índice](README.md) y actualiza su fila al terminar.
> No hagas commit ni push. Datos reales: solo copias en `%TEMP%\aces-data\`.

## Estado

- **Esfuerzo**: M · **Riesgo**: BAJO · **Depende de**: 001–009
- **Planificado en**: `7612590` (rama `fix/gui-and-parsers`), 2026-12-01

## Objetivo

Confirmar con los tres archivos reales que solo cambió lo previsto y dejar la
documentación al día.

## Cómo

- Suite completa y `ant test` en verde.
- Repetir el programa de 001 con el código nuevo: CRC por aplicación igual a la
  línea base; advertencias nuevas = valores sospechosos medidos; grupos = los
  medidos sin distinguir mayúsculas; `compareAll` sin pasar del doble de la
  línea base.
- Radec (P3): revisar las aplicaciones anotadas en 001 contra sus celdas.
- Documentación: `LOGICA_DEL_PROGRAMA.md` (§4.1, 4.2, 4.3, 4.4, 4.6, 4.7, 6),
  `README.md` (uso con catálogo recordado y confirmaciones; licencia de
  fastexcel Apache-2.0), `CLAUDE.md` (línea base de tests), `README.md` de los
  paquetes tocados y de `tests/`, `mejora.md` (P2 y P3; M5-7 en parte) y
  `plans/mejoras-producto/README.md` (001 y 002 deben re-verificar sus líneas).
- Normalizar a CRLF y cerrar el índice.
- Lista de prueba manual para el usuario: carga automática del catálogo;
  catálogo no encontrado; diálogo de cambio de ACES (seguir / cargar el nuevo /
  mismo archivo); diálogo de cambio de catálogo; doble clic en "Ejecutar";
  "Cargar ACES" sin catálogo; tarjetas que suman el total; reporte con la
  sección nueva; exportar sobre el ACES (rechaza) y sobre un reporte existente
  (confirma).

## Pruebas

Todas las anteriores; ninguna nueva obligatoria.

## Demo

El registro de cierre muestra las cifras antes y después de los tres archivos,
el resultado de Radec y la lista para la prueba manual.
