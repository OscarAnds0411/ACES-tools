# Plan 003: Confirmar el cambio de ACES o de catálogo

> **Instrucciones para el ejecutor**: sigue el plan paso a paso, respeta las
> condiciones de PARADA del [índice](README.md) y actualiza su fila al terminar.
> No hagas commit ni push.

## Estado

- **Esfuerzo**: S · **Riesgo**: BAJO · **Depende de**: 002
- **Planificado en**: `7612590` (rama `fix/gui-and-parsers`), 2026-12-01

## Objetivo

R3 y R4: el usuario decide si carga el archivo nuevo o sigue con el actual; si
carga el nuevo, no queda nada del anterior.

## Cómo

- `ApplicationLoadPanel.openFileChooser`: tras elegir archivo, si
  `session.hasAces()`, diálogo "Cambiar de archivo ACES" con el archivo actual y
  el elegido, opciones "Cargar el archivo nuevo" / "Seguir con el actual" (por
  defecto seguir; cerrar = seguir). Seguir: no tocar nada. Cargar:
  `session.discardAces()` antes de fijar el archivo nuevo y seguir el flujo
  normal. Mismo archivo: el texto habla de "volver a cargar".
- `CatalogLoadPanel.openFileChooser`: si `session.hasAces()`, diálogo "Cambiar
  de catálogo" / "Seguir con el actual" explicando que se descartan el ACES y los
  resultados. Confirmar → `session.discardAces()`; el catálogo se reemplaza al
  terminar la carga correcta.
- "Nueva auditoría" lleva a la pantalla del ACES con el estado "Elija el
  siguiente archivo ACES."
- El Historial no se toca.

## Pruebas

En `AuditSessionTest`: `discardAces()` conserva el catálogo, deja ACES (y su
archivo) y resultados en `null` y avisa a los oyentes; `hasAces()` false tras
descartarlo. Los diálogos se prueban a mano (lista de 010).

## Demo

Con un ACES auditado, elegir otro archivo muestra el diálogo; "Seguir con el
actual" deja todo igual; "Cargar el archivo nuevo" deja Resultados y
Estadísticas vacíos, conserva el Historial y carga el nuevo.
