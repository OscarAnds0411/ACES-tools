# Memo: perfil de los datos reales (línea base de hardening 2)

Medido el 2026-12-01 con el código de `7612590` (HEAD compilado aparte desde
`git archive`), sobre **copias** en `%TEMP%\aces-data\` (los originales no se
tocaron; sus SHA-256 están en `%TEMP%\aces-data\original-hashes.txt`). El
programa sigue el flujo de la GUI: catálogo → ACES con
`catalog.getAllAttributeNames()` → `compareAll` → agrupación por `Product` tal
cual. Solo conteos y valores de ejemplo; el detalle (CRC por aplicación,
muestras con fila) está fuera del repo, en `%TEMP%\aces-data\perfil\` y
`%TEMP%\aces-data\baseline.txt`.

## Catálogo (`Product Line ACES Attributes`)

- 38 265 líneas, 42 atributos, 12 984 `Required`; 25 964 líneas sin ningún
  requerido. Sin nombres duplicados (normalizados), 0 avisos del parser.
- **0 celdas que no sean texto** (encabezado y datos, columnas B en adelante) y 0
  fórmulas: el punto 4 de la revisión no se manifiesta en el catálogo real; la
  Task 5 lo cubre con datos sintéticos.
- Otra hoja del libro: `Legend` (no se usa).

## ACES

Radec tiene tres hojas válidas (`ACES`, `Errores`, `Manijauto`); ninguna se
llama `Applications`, así que la GUI propone la primera (`ACES`).

| Métrica (definiciones del reporte actual) | Keep on Green | Radec `ACES` | Radec `Errores` | Radec `Manijauto` |
|---|---:|---:|---:|---:|
| Aplicaciones | 81 886 | 878 575 | 8 127 | 447 097 |
| Filas omitidas (sin Make) | 0 | 1 883 | 0 | 0 |
| 100 % compliance | 74 515 | 61 165 | 1 321 | 12 460 |
| Con faltantes (celdas faltantes) | 0 (0) | 95 (95) | 0 (0) | 68 (68) |
| Sin clasificar (productos distintos) | 0 | 5 252 (4) | 0 | 3 181 (2) |
| **Sin requeridos (N/A)** — hoy no aparecen en ninguna tarjeta | **7 371** | **812 063** | **6 806** | **431 388** |
| Compliance promedio | 100,0 % | 99,84 % | 100,0 % | 99,46 % |
| Grupos por `Product` tal cual → sin distinguir mayúsculas/espacios | 27 → 27 | **191 → 174** | 31 → 31 | **64 → 57** |
| Claves con varias grafías (aplicaciones afectadas) | 0 | 17 (237 117) | 0 | 7 (165 183) |
| Clasificadas cuyo `Product` no se escribe igual que la línea | 0 | 786 472 | 8 127 | 408 915 |
| Valores sospechosos en `Required` (R6) | 0 | **29** (`-` en EngineLiters) | 0 | **2** (`-` en EngineLiters) |
| `-` en cualquier columna de atributo (informativo) | 40 631 | 882 461 | 738 | 448 003 |
| `compareAll`, mínimo de 5 (ms) | 69 | 252 | 37 | 124 |
| Lectura del ACES (ms) / heap tras leer (MB) | 843 / 211 | 15 934 / 550 | 137 / 75 | 5 927 / 312 |

Observaciones:

- **Punto 6**: las tarjetas de hoy suman 66 512 de 878 575 en Radec `ACES`; las
  812 063 N/A no aparecen en ninguna.
- **Punto 5**: en Radec las Estadísticas muestran 191 líneas donde hay 174, y la
  mayoría de las aplicaciones muestran la grafía del ACES (p. ej. en mayúsculas)
  en lugar del nombre del catálogo.
- **R6**: no hay errores de Excel ni espacios invisibles en ninguna hoja; solo
  `-` (y en columnas no requeridas, 30 `+` y 30 `!` por hoja de Radec). El `-`
  es un marcador masivo de "no aplica" en columnas opcionales o no requeridas;
  como R6 solo revisa `Required`, se marcarán 29 + 2 celdas. Ningún `Required`
  contiene `N/A`, `NA`, `TBD`, `NULL`, `NONE` ni similares.
- Radec solo tiene 23 columnas de atributos, 7 de ellas del catálogo (faltan 35
  de los 42 atributos del catálogo como columnas). `Model` (columna D) y `Year`
  (columna F) vienen como celdas numéricas en muchas filas; se leen bien como
  texto.
- Las 95 + 68 aplicaciones con faltantes son todas de la línea `Manual
  Transmission Shift Knob`, atributo `TransmissionControlType` (columna P).
  Muestras para revisar en la Task 10: Radec `ACES` filas 640 628–640 632;
  `Manijauto` filas 316 515–316 519. Todas las hojas tienen el encabezado en la
  fila 1 y la numeración física coincide con el orden de las aplicaciones (la
  primera es la fila 2).
- Los tiempos de `compareAll` varían hasta ×2 entre corridas (en una corrida
  previa Radec `ACES` dio 562 ms); para la condición de PARADA se comparará
  HEAD contra el código nuevo en la misma sesión, con el mínimo de 5 corridas.

## Línea base para 008 y 010

CRC32 combinado de (nombre, total, válidos, inválidos, sin clasificar, errores)
por aplicación: Keep `7cd05234`, Radec `ACES` `d6d7a38`, `Errores` `f9563da2`,
`Manijauto` `50b8cf98`. El CRC no incluye advertencias de valor, así que debe
seguir igual después de 008.
