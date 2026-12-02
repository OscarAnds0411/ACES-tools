# Plan 004: Catálogo recordado entre sesiones

> **Instrucciones para el ejecutor**: sigue el plan paso a paso, respeta las
> condiciones de PARADA del [índice](README.md) y actualiza su fila al terminar.
> No hagas commit ni push. Nunca toques el `~/.validador_aces_config.properties`
> real: ejecuta la app con `-Duser.home=<carpeta temporal>`.

## Estado

- **Esfuerzo**: M · **Riesgo**: MEDIO (arranque de la app) · **Depende de**: 002, 003
- **Planificado en**: `7612590` (rama `fix/gui-and-parsers`), 2026-12-01

## Objetivo

R2: el catálogo se carga una vez y la app lo vuelve a cargar sola al abrir
mientras el archivo siga en su ruta.

## Cómo

- Nuevo `gui/AppConfig` sin Swing, con el archivo inyectable y
  `AppConfig.forCurrentUser()`. Lee `maxTableRows` (por defecto 10 000;
  inválido → por defecto), `defaultExportDir` (por defecto `user.home`),
  `catalogPath` y `catalogSheet`. Guardar = leer el archivo, cambiar solo las
  claves propias y escribir.
- `ConfigDialog` usa `AppConfig`; `getMaxTableRows()` y `getDefaultExportDir()`
  se mantienen; guardar ya no borra las claves del catálogo.
- Tras una carga manual correcta, `CatalogLoadPanel` guarda ruta y hoja; si no
  puede, solo avisa en la barra de estado.
- Un solo punto de armado de la ventana para `Launcher` y `MainWindow.main`.
  Tras `setVisible(true)`, si hay ruta guardada, una operación comprueba en
  segundo plano que el archivo existe y lo lee con la hoja guardada. Éxito:
  tarjeta llena, avisos en la tarjeta y la barra de estado (sin ventana
  emergente), pantalla del ACES. No existe: aviso "No se encontró el catálogo
  guardado en: <ruta>…" y pantalla del catálogo. Falla al leer: mensaje con la
  causa y la ruta puesta. Nunca se borra la ruta guardada.
- "Comenzar" de la bienvenida lleva a la pantalla del ACES si ya hay catálogo.

## Pruebas

`AppConfigTest` (registrada) con carpeta temporal: sin archivo → valores por
defecto; guardar catálogo y luego configuración general conserva ambos (y al
revés); ruta con acentos y espacios ida y vuelta; `maxTableRows` inválido → 10 000.

## Demo

Con `-Duser.home` temporal: cargar el catálogo, cerrar y abrir → se carga solo y
aparece la pantalla del ACES; renombrar la copia → aviso y carga manual; guardar
la Configuración no borra la ruta.
