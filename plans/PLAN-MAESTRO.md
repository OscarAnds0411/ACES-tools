# Plan maestro: Validador de Atributos ACES

> Plan único del proyecto. Reúne en un solo documento los planes que estaban repartidos en tres carpetas de `plans/`. Cada plan original se incluye completo. Los únicos cambios mecánicos son que sus títulos bajaron dos niveles para encajar en la estructura, y que sus enlaces a otros archivos `.md` quedaron como texto, porque esos archivos ya no existen.
>
> En los textos originales, las rutas `plans/aces-hardening/…`, `plans/aces-hardening-2/…` y `plans/mejoras-producto/…` se refieren a las Partes 1, 2 y 3 de este documento.

## Cómo usar este documento

1. **Estado global**: qué está hecho y qué no.
2. **Próximos pasos**: lo pendiente, en orden.
3. **Parte 0**: reglas, comandos y convenciones que los planes repetían.
4. **Partes 1 a 3**: cada bloque con su índice (README) y sus planes originales. Las partes 1 y 2 son históricas. La parte 3 es ejecutable.
5. **Apéndices**: dónde quedó cada archivo original y cómo recuperar las carpetas.

## Estado global

Línea base de pruebas: **187 pasan, 0 fallan, 0 omitidos** (`ant test`, al cierre de la Parte 2). Pendiente: los dos planes de la Parte 3, una prueba manual de la GUI y regenerar el paquete instalable.

| ID | Parte | Archivo original | Título | Estado | Resultado |
|---|---|---|---|---|---|
| H1-001 | 1 | `001-reliable-test-gate.md` | Hacer del suite de pruebas una compuerta fiable | DONE | Suite 95/95. Los tests con datos reales se omiten, no fallan, si faltan los archivos |
| H1-002 | 1 | `002-clone-buildable-and-claude-md.md` | Clon compilable y `CLAUDE.md` con comandos verificados | DONE | `CLAUDE.md` y `lib/README.md` creados; jars visibles para git; `build.bat` encuentra Ant |
| H1-003 | 1 | `003-parser-correctness.md` | Parsers que leen fielmente catálogo y ACES | DONE | Suite 95 → 102. Sin desplazamiento de columnas; requisitos sin distinguir mayúsculas; avisos visibles |
| H1-004 | 1 | `004-comparator-single-path.md` | Resolver la línea una sola vez en el comparador | DONE | Suite 102 → 112. Con datos reales, `compareAll` pasa de 10,6 s a 0,18 s con resultados idénticos |
| H1-005 | 1 | `005-safe-report-export.md` | Exportación segura del reporte | DONE | Suite 112 → 120. Confirma el reemplazo, rechaza el ACES original y escribe de forma atómica |
| H1-006 | 1 | `006-invalidate-stale-results.md` | Invalidar resultados al cambiar de archivo | DONE | Suite 120. 21 comprobaciones de GUI sin clics pasan; contra HEAD fallan 10 |
| H1-007 | 1 | `007-remove-dead-code.md` | Eliminar código de producción que nadie llama | DONE | Suite sin cambios (120). Seis archivos retirados, recuperables desde git |
| H1-008 | 1 | `008-single-config-source.md` | Una sola fuente de configuración | DONE | `maxTableRows` controla la tabla; `application.properties` eliminado porque nadie lo leía |
| H1-009 | 1 | `009-docs-consolidation.md` | Documentación que coincide con el proyecto | DONE | Paquetes documentados; 13 documentos archivados (no borrados) |
| H2-001 | 2 | `001-perfil-datos-reales.md` | Registrar el trabajo y medir los datos reales | DONE | Línea base con los tres archivos reales; Radec se lee por primera vez sin errores |
| H2-002 | 2 | `002-sesion-una-operacion.md` | Sesión de auditoría y una operación a la vez | DONE | Suite 120 → 136. Un doble clic ya no duplica la auditoría; contra HEAD fallan 7 |
| H2-003 | 2 | `003-confirmar-cambio-archivo.md` | Confirmar el cambio de ACES o de catálogo | DONE | Suite 138. 23 comprobaciones de diálogos con robot pasan; contra HEAD fallan 14 |
| H2-004 | 2 | `004-catalogo-recordado.md` | Catálogo recordado entre sesiones | DONE | Suite 145. Carga automática al abrir; 20 comprobaciones con la app real; contra HEAD fallan 7 |
| H2-005 | 2 | `005-catalogo-tolerante-tipos.md` | Catálogo tolerante a tipos de celda | DONE | Suite 149. Un catálogo con números y fórmulas carga con avisos (en HEAD, error) |
| H2-006 | 2 | `006-linea-resuelta-agrupacion.md` | Línea resuelta y agrupación común | DONE | Suite 157. Grupos de Radec `ACES`: 191 → 174; CRC por aplicación sin cambios |
| H2-007 | 2 | `007-metricas-comunes-na.md` | Métricas comunes y tarjeta N/A | DONE | Suite 162. Las tarjetas suman el total y coinciden con el reporte; contra HEAD fallan 3 |
| H2-008 | 2 | `008-valores-sospechosos-motor.md` | Valores sospechosos en el motor de validación | DONE | Suite 179. 29 + 2 advertencias nuevas, lo medido; compliance sin cambios |
| H2-009 | 2 | `009-valores-sospechosos-salidas.md` | Valores sospechosos en la tabla y en el reporte | DONE | Suite 187. Filas nuevas en la tabla y sección nueva en el reporte; contra HEAD fallan 6 |
| H2-010 | 2 | `010-verificacion-docs-cierre.md` | Verificación con datos reales, documentación y cierre | DONE | Suite 187; `ant test` BUILD SUCCESSFUL. Queda pendiente la prueba manual de la GUI |
| M1a-001 | 3 | `001-source-row-model-parser.md` | Cada aplicación y resultado recuerdan su fila física de Excel | TODO | Sin ejecutar. Hay que re-verificar las líneas citadas antes de empezar |
| M1a-002 | 3 | `002-source-row-outputs.md` | La tabla y el reporte muestran "Fila Excel" y "Celda" | TODO | Sin ejecutar. Depende de M1a-001 |

## Próximos pasos

1. **Prueba manual de la GUI** (lista de 8 pasos en el registro de H2-010, Parte 2). La hace una persona con clics reales: los arneses de `%TEMP%` manejan la ventana pero no la miran.
2. **Regenerar el paquete instalable.** `installer/` es anterior a los cambios de la Parte 2. Usar `ant package-portable` (zip, sin WiX) o `ant package-installer` (`.msi`, requiere WiX 3.x). La Javadoc con `-Xdoclint:all` tiene un error previo a estos cambios (`MainWindow.java:64`).
3. **M1a-001** (Parte 3). Antes de ejecutarlo, re-verificar las líneas que cita (cambiaron en la Parte 2) y resolver su Paso 1: confirmar que `Row.getRowNum()` cuenta las filas vacías intercaladas como lo supone el plan.
4. **M1a-002** (Parte 3), después de M1a-001.
5. **Documentación pendiente** (P4 de `mejora.md`). `tasks.md` tiene TASK-048, TASK-049 y TASK-050 sin hacer (API, guía de usuario, guía de configuración). `.kiro/specs/validador-atributos-aces/design.md` menciona clases eliminadas.
6. **Decisiones del dueño** (`mejora.md` §5), sin respuesta registrada en los planes. Entre paréntesis, la recomendación de `mejora.md`:
   - Fila física y dirección de celda en los hallazgos (M1a; ambas).
   - Persistir el historial de auditoría en disco (M2; JSONL con tope de 1 000 entradas).
   - Copia del ACES con celdas resaltadas, o solo una hoja "Celdas a corregir" (M1b; hoja primero).
   - Dónde se declaran las reglas de valores (M3; un archivo aparte).
   - Si un valor inválido cuenta en el compliance (M3; no).
   - Código de salida del CLI con faltantes (M4; 0, y 2 con `--fallar-si-faltan`).
7. **Planes por escribir** (`mejora.md` §3, sin plan todavía): M2, M1b (spike primero), M4, M3 y M5. El orden recomendado en `mejora.md` §3.0 es M1a → M2 → M1b → M4 → M3.
8. **Puntos diferidos**: la sección "Diferido" del registro de la Parte 2 recoge lo que quedó fuera de la segunda ronda (HiDPI, ventana sin minimizar, tablas sin ordenar, reporte de una sola hoja, contraste, registro de errores, tamaño del runtime, tests dentro del JAR, requisitos 6 y 7 de la especificación, entre otros).
9. **Commits.** No se hace ningún commit ni push sin petición explícita.

## Parte 0. Reglas y comandos comunes

Esta parte reúne lo que los planes repetían. Los planes de las Partes 1 a 3 conservan su texto original, así que hay repetición menor en ellos.

### 0.1 Proyecto

- Aplicación de escritorio en Java 11 con Swing (paquete `com.validador.aces`). Audita archivos ACES (`.xlsx`) de autopartes contra un catálogo maestro y genera un reporte Excel de compliance. La lógica completa está en `LOGICA_DEL_PROGRAMA.md`.
- Entrada: `com.validador.aces.Launcher`. Paquetes: `models`, `parsers`, `validation`, `comparison`, `reporting`, `gui` y `tests`.
- Build con Apache Ant (`build.xml`, con ayudante `build.bat`). Sin Maven, Gradle ni JUnit: el ejecutor de pruebas es propio (`TestRunner`).
- Librerías en `lib/`: fastexcel y fastexcel-reader 0.20.2, con sus dependencias. Licencias en `THIRD-PARTY-LICENSES.md`.
- Repositorio: rama `fix/gui-and-parsers`, último commit `df879be`. Las revisiones citadas en cada plan son las de su planificación; cada parte indica la suya.

### 0.2 Comandos (PowerShell, desde la raíz del repo)

```powershell
# Compilar
$out="$env:TEMP\aces-out"; New-Item -ItemType Directory -Force $out | Out-Null
javac --release 11 -encoding UTF-8 -cp "lib/*" -d $out (Get-ChildItem -Recurse src -Filter *.java).FullName

# Suite de pruebas (línea base actual: 187)
java "-Dfile.encoding=UTF-8" -cp "lib\*;$out" com.validador.aces.tests.TestRunner

# Abrir la aplicación con configuración aislada (nunca la real)
java "-Duser.home=$env:TEMP\aces-home" -cp "lib\*;$out" com.validador.aces.Launcher
```

Con Ant (si `ant` no está en el PATH, usar `C:\opt\ant\bin\ant.bat`): `ant compile`, `ant test` (falla el build si algún test falla), `ant jar`, `ant run`, `ant clean` (borra `bin/`, `dist/` y `docs/`), `ant package-portable` (zip sin WiX) y `ant package-installer` (`.msi`, requiere WiX 3.x).

### 0.3 Datos reales

No están en git (`*.xlsx` está en `.gitignore`). Nunca se modifican: se trabaja con copias en `%TEMP%`.

- `catalogoDb/Atributos ACES por línea de producto.xlsx`: hoja `Product Line ACES Attributes`, 38 265 líneas, 42 atributos, 12 984 `Required`.
- `ACES/ACES Keep on Green 23.09.2026 - Copy.xlsx`: hoja `Applications`, 81 886 aplicaciones, 100 % de compliance.
- `ACES/ACES Radec 24.09.2026 - Copy.xlsx`: hojas `ACES` (878 575 aplicaciones, 1 883 sin Make), `Errores` (8 127) y `Manijauto` (447 097). Tiene faltantes reales: 95 en `ACES` y 68 en `Manijauto`, todos de `TransmissionControlType` en `Manual Transmission Shift Knob`.

### 0.4 Reglas de ejecución (acordadas en los planes)

- Leer el plan completo antes de empezar. Antes de tocar código, comprobar la **deriva**: si los archivos del alcance cambiaron desde la revisión del plan, comparar los extractos de "Estado actual" con el código vivo. Si no coinciden, es una condición de PARADA.
- **PARADA**: detenerse y escribir un **handback** (estado actual, resultado deseado, dudas) si la línea base no es la esperada, si un paso falla dos veces tras un arreglo razonable, si hace falta tocar archivos fuera del alcance o si aparece una bifurcación de diseño no prevista. El handback describe; no propone.
- No hacer commit ni push salvo petición explícita.
- Ejecutar la app y las pruebas de GUI siempre con `-Duser.home=<carpeta temporal>`. Nunca tocar `~/.validador_aces_config.properties` real.
- Medir el efecto de un cambio comparando HEAD (`git archive HEAD src` en otra carpeta) con el árbol nuevo, con un CRC32 por aplicación, para demostrar que los resultados no cambian.
- Pruebas: cada test es `public static void testXxx()` con `Assert.*`, en una clase `*Test` registrada en `TestRunner.java`. Los `.xlsx` de prueba se generan con fastexcel en temporales y se borran en un `finally`.
- Verificación de GUI sin clics: programa temporal fuera del repo que instancia `MainWindow` y los paneles sin mostrarlos, dispara `doClick()` y lee campos privados por reflexión. Se compara con un control negativo contra HEAD.
- Texto de interfaz, mensajes y Javadoc en español. Archivos nuevos en CRLF.
- Si el validador de comandos bloquea un comando (por ejemplo, uno con `Remove-Item` o con flags de `javac` que llevan dos puntos), escribir el script en la carpeta temporal y ejecutarlo con `powershell -File`.

### 0.5 Línea base de pruebas

- Parte 1: empieza en 95 (H1-001) y cierra en 120.
- Parte 2: empieza en 120 y cierra en 187. Cada plan fue sumando pruebas: 136, 138, 145, 149, 157, 162, 179 y 187.
- Hoy: 187 pasan, 0 fallan, 0 omitidos.

### 0.6 Mapa de identificadores

| Identificador en este documento | Identificador en código y comentarios | Origen |
|---|---|---|
| H1-001 … H1-009 | `[PLAN-003]` y `[PLAN-004]` en `TestRunner` | `plans/aces-hardening/` |
| H2-001 … H2-010 | `[H2-002]` … `[H2-009]` en `TestRunner` | `plans/aces-hardening-2/` |
| M1a-001 y M1a-002 | `[MEJORA-001]` previsto en el plan 001 | `plans/mejoras-producto/`, origen `mejora.md` §3.1 |
| TASK-001 … TASK-050 | (no aplica) | `tasks.md`, especificación original, fuera de `plans/` |

## Parte 1. Bloque H1: primera ronda de correcciones (`plans/aces-hardening/`)

> **Estado**: completado. 9 de 9 planes en DONE. Documento histórico.
>
> **Nota de vigencia**: las cifras de pruebas de este bloque (95, 102, 112 y 120) son las de cada momento; la línea base actual es 187 (ver Parte 0). Las referencias a la rama `fix/UI-UX` y a las revisiones `d185ef8` y `da151fc` son del momento de planificación.


### ACES-tools hardening (audit follow-up)

Goal: make the compliance numbers trustworthy, give the project a verification
gate and a buildable clone, protect the user's files on export, and remove code
and docs that do not match reality. Planned from an `improve` audit (standard
effort) of the repo at revision `d185ef8` (branch `fix/UI-UX`, 2026-10-09).
Audit tracks → plans: **A** (verification baseline) = 001–002, **B** (compliance
correctness) = 003, **C** (performance) = 004, **D** (data safety in the GUI) =
005–006, **E** (cleanup) = 007–009. Track order is deliberate: nothing else is
safe to change until the test gate is trustworthy (A); correctness fixes (B, C)
change the numbers users see, so they land before anything cosmetic.

Execute in the order below unless dependencies say otherwise. Each executor:
read the plan fully before starting, honor its STOP conditions, and update
your row when done. Do not commit or push unless the user asks.

Common commands (PowerShell, repo root; verified on JDK 25 with `--release 11`;
baseline **95 tests passing**):

```
$out="$env:TEMP\aces-out"; New-Item -ItemType Directory -Force $out | Out-Null
javac --release 11 -encoding UTF-8 -cp "lib/*" -d $out (Get-ChildItem -Recurse src -Filter *.java).FullName
java "-Dfile.encoding=UTF-8" -cp "lib\*;$out" com.validador.aces.tests.TestRunner
```

Ant is not on PATH on the planning machine; `ant` steps are verified only if it
is available (`C:\opt\ant\bin\ant.bat`).

#### Execution order & status

| Plan | Title | Effort | Depends on | Status |
|------|-------|--------|------------|--------|
| 001 | Make the test suite a reliable gate | S–M | — | DONE |
| 002 | Fresh clone builds; `CLAUDE.md` with verified commands | S | 001 | DONE |
| 003 | Parsers read catalog/ACES faithfully | M | 001 | DONE |
| 004 | Resolve product line once; fix duplicate-name divergence | M | 001 (run after 003) | DONE |
| 005 | Safe export: confirm overwrite, protect ACES, atomic write | S–M | 001 | DONE |
| 006 | Invalidate results when inputs change | S–M | 005 | DONE |
| 007 | Remove uncalled production code | S | 001, 004 | DONE |
| 008 | One config source; `maxTableRows` works | S | 006 | DONE |
| 009 | Docs match the project; archive history | M | 002, 007, 008 | DONE |

Status values: TODO | IN PROGRESS | DONE | BLOCKED (one-line reason) |
SUPERSEDED (one-line pointer to what replaced it)

#### Dependency notes

- **001 → everything**: later plans add tests and rely on a runner that fails
  loudly and skips real-data tests cleanly.
- **001 → 002**: `CLAUDE.md` documents the commands/skip behavior 001 establishes.
- **003 before 004**: both register new test classes in `TestRunner`; 003 is
  independent of 004 logically but keeping order avoids merge noise.
- **004 → 007**: 004 rewrites `Comparator`; 007 must confirm `ComparisonCache`
  is still uncalled after that.
- **005 → 006 → 008**: all three edit `ValidationPanel.java`; sequential to avoid conflicts.
- **002, 007, 008 → 009**: docs describe the final state (commands, deleted
  classes, config).
- **Behavior change to announce**: 003 and 004 can change compliance numbers
  on real data (shifted columns fixed, case-insensitive requirements, duplicate
  names first-wins). Tell the user before they compare with old reports.

#### Reconciliation log

(Newest first. A few lines per entry, hard cap.)

- **2026-10-09**: Plan 009 closed (working tree, not committed) — all 9 plans
  done. Deviations: package READMEs (comparison/reporting/validation/parsers/gui)
  and `tests/README.md` were not just stale but described classes that never
  existed (all `[TODO]`) → rewritten, not patched; `EXCEL_FORMAT_GUIDE.md`
  archived (describes sheets "Catalog/ProductLines" that don't match the real
  file); `models/README.md` spot-checked only (enums match code), left as is.
  Remaining stale-term hits outside `archive/`/`plans/` are intentional
  negations or annotated history in `tasks.md`. Out of scope and still stale:
  `.kiro/specs/.../design.md`. All README commands run as written, incl.
  `java -jar dist/validador-aces.jar`. 13 docs moved with `git mv`; none deleted.
- **2026-10-09**: Plans 007 + 008 closed (working tree, not committed). 007:
  six files + `utils/` deleted (all tracked and unmodified → recoverable with
  `git checkout -- <path>`), clean compile, suite unchanged at 120. 008:
  `ConfigDialog.getMaxTableRows()` now drives `ValidationPanel` (read once per
  render); `src/application.properties` deleted (no reader). Verified with a
  throwaway program using `-Duser.home` temp dirs (never touched the real user
  config): default → 3000/3000 rows; `maxTableRows=1000` → 1000 rows + label
  "(mostrando primeros 1.000)"; HEAD ignores the setting (negative control).
  Docs still mentioning removed items (input for 009): GENERATED_ARTIFACTS,
  IMPLEMENTATION_GUIDE, INDEX, LOGICA_DEL_PROGRAMA, PROGRESS, PROJECT_STRUCTURE,
  QUICK_START, README, REFERENCE, SETUP_COMPLETE, START_HERE, tasks.md,
  `.kiro/specs/.../design.md`. Next: 009.
- **2026-10-09**: Plan 006 closed (working tree, not committed). Deviation:
  small edit in `StatisticsPanel.refresh()` (out of the listed scope) — clears
  the stale detail text/summaries in the empty state. Instead of only a manual
  smoke, the real `MainWindow`+`ValidationPanel`+`StatisticsPanel` were driven
  headlessly by a throwaway program outside the repo (21 checks: invalidation on
  new ACES/catalog/failed load, same-instance reassign keeps results, stats
  empty state): all pass; same program against HEAD fails 10 checks (negative
  control). Not clicked by the executor: file dialogs, real load buttons.
  Suite unchanged at 120 (no Swing unit tests exist); `ant test` OK. Next: 007.
- **2026-10-09**: Plan 005 closed (working tree, not committed). 8 new tests
  (plan asked ≥4); the truncation defect was reproduced before the fix (failed
  render left the existing file truncated), suite 112 → 120, `ant test` OK.
  Deviation: added `describeExportError` in `ValidationPanel` (open-in-Excel →
  `AccessDeniedException` previously showed only the path; observed on Windows:
  original intact, no temp left). GUI guards (a)(b)(c) NOT operated by the
  executor; app starts. `AuditPanel` CSV export untouched (deferred). Next: 006.
- **2026-10-09**: Plan 004 closed (working tree, not committed). 10 new tests
  (8 equivalence passed before AND after; 2 duplicate-name tests failed before,
  pass now); suite 102 → 112, `ant test` OK. Real data (38 265 lines × 81 886
  apps): results identical to HEAD (same checksum) and `compareAll` 10.6 s →
  0.18 s; synthetic 20k×40k: 6.7 s → 0.21 s, identical checksum. Real catalog
  has 0 duplicate names, so first-wins changes nothing on it. Real ACES is 100 %
  compliant (0 missing), so missing-attribute behavior is covered only by
  synthetic tests. Heads-up: `ParserRegressionTest.java` and
  `ComparatorEquivalenceTest.java` are untracked while the committed
  `TestRunner` references them → commit them or HEAD's `tests/` won't compile.
  Next: 005.
- **2026-10-09**: Plan 003 closed (working tree, not committed). 7 regression
  tests (plan asked ≥4), seen failing before the fix (shift reproduced: `C` read
  REQUIRED instead of OPTIONAL); suite 95 → 102, all pass. Real catalog
  unchanged by the fix (38 265 lines, 12 984 REQUIRED, identical checksum vs
  HEAD) and 0 parser warnings on it → no compliance shift expected from 003
  on the real catalog. GUI smoke (steps 5) NOT operated by the executor: app
  starts, fixtures in `%TEMP%\aces-smoke\` (`catalogo_smoke.xlsx`,
  `aces_smoke.xlsx`) for the owner to click through. Next: 004.
- **2026-10-09**: Plan 002 closed (working tree, not committed). Deviations:
  `fastexcel`/`fastexcel-reader` license not declared in the jars → marked
  "sin verificar" in `lib/README.md` (owner to confirm upstream before
  redistributing); `README.md:79` and `IMPLEMENTATION_GUIDE.md:213` still tell
  users to use the deleted `manifest.txt` (fixed by Plan 009); `!manifest.txt`
  line left in `.gitignore`. `ant clean jar` + `ant test` verified (Ant 1.10.18).
  Next: 003.
- **2026-10-09**: Plan 001 closed (changes in working tree, not committed).
  Deviations: 19 real-data tests guarded (plan estimated ~15); fresh-clone
  simulation = 76 passed / 19 skipped / 0 failed; negative checks (failing test,
  empty suite) were run on a temp copy of `src`, not in the repo; `ant test`
  verified (Ant 1.10.18, BUILD SUCCESSFUL, 95/95). Next: 002.
- **2026-10-09**: Effort planned from the `improve` audit.

#### Considered and rejected

- Wiring Enum/Range/DateFormat validators now: product decision (where do rules
  live?) — kept as a direction, not planned; validators are kept in 007.
- Merging duplicate product names instead of first-wins: first-wins matches
  `Catalog.findProductByName` and the single-compare path; revisit only if real
  catalogs show conflicting duplicates (004 STOP condition).
- Replacing the custom `TestRunner` with JUnit: adds a dependency; out of
  proportion to the problem (001 fixes the actual gaps).
- Ant→Maven/Gradle migration: large change for 8 jars (002 centralizes the list).

#### Deferred

- Audit leads needing evidence: numeric cell text formatting (leading zeros /
  scientific notation), header row detection beyond row 1, accent/whitespace
  normalization, `Locale.ROOT`, duplicate catalog headers, large-file memory
  profile — see the audit findings in the conversation that created this effort.
- GUI worker cancellation / sheet-selection race; audit-history CSV export
  (quoting, UTF-8, overwrite) — noted in 005/006 maintenance notes.
- Directions for the owner to decide: value-level validation, per-row Excel
  location + highlighted fix-up export, headless/CLI mode, persisted audit
  history.
- `AuditSession` extraction from `MainWindow` (makes GUI state testable) — 006.




### Plan 001: Make the test suite a reliable gate (fails loudly, skips cleanly without real data)

> **Executor instructions**: Follow this plan step by step. Run every
> verification command and confirm the expected result before moving on.
> If anything in "STOP conditions" occurs, stop and write a handback —
> do not improvise. When done, update this plan's status row in
> `plans/aces-hardening/README.md`. Do not `git commit`/`git push` unless the
> user asks; leave changes in the working tree.
>
> **Drift check (run first)** (PowerShell, repo root):
> `git diff --stat d185ef8 -- src/com/validador/aces/tests build.xml`
> If in-scope files changed since this plan was written, compare the
> "Current state" excerpts against the live code before proceeding; on a
> mismatch, treat it as a STOP condition.

#### Status

- **Effort**: S–M
- **Risk**: LOW
- **Depends on**: none
- **Planned at**: revision `d185ef8` (branch `fix/UI-UX`), 2026-10-09

#### Why this matters

The project's only safety net is a hand-rolled runner (`TestRunner`) and every
later plan in this effort relies on it. Today it can report success while
running nothing, `ant test` can never fail the build (`failonerror="false"`),
test methods run in unspecified order, and ~15 tests read gitignored real
`.xlsx` files (`catalogoDb/`, `ACES/`) so they would *error* on any machine
without those files. After this plan a green run means something, and a run
without the real data reports those tests as SKIPPED instead of failing.

#### Current state

Language/tooling: Java 11 source level, Ant build (`build.xml`), custom tests
in `src/com/validador/aces/tests/` (no JUnit). Baseline on the planning
machine: **95 tests, 95 passed**, JDK 25 (`javac --release 11` works). Ant is
**not** on PATH on this machine; `build.bat` hardcodes `C:\opt\ant\bin\ant.bat`.

`src/com/validador/aces/tests/TestRunner.java`:
- Lines 31-68: a hand-maintained list of `runSuite("...", XTest.class)` calls.
- Lines 88-100 (`runSuite`): iterates `suiteClass.getDeclaredMethods()` (order
  unspecified), keeps `public static void test*()` with 0 params, silently
  ignores everything else. A suite with zero matching methods prints nothing
  and counts as success.
- Lines 79-83: `System.exit(1)` only when `failed > 0`.
- Lines 102-118 (`runTest`): catches `InvocationTargetException` and any
  `Throwable` → counts as failed.

`src/com/validador/aces/tests/Assert.java`: assertion helpers
(`assertEquals`, `assertTrue`, `assertNotNull`, `assertThrows`, and the
`ThrowingRunnable` interface used by the runner). Read it fully before editing.

`build.xml:112-125` (`test` target): `<java classname="com.validador.aces.tests.TestRunner" fork="true" dir="${basedir}" failonerror="false">`.

Tests that need real data (paths are relative to the repo root, so cwd must
be the repo root):
- `CatalogParserTest.java:20` → `catalogoDb/Atributos ACES por línea de producto.xlsx`
- `ApplicationParserTest.java:17` and `EndToEndTest.java:30-32` → `ACES/ACES Keep on Green 23.09.2026 - Copy.xlsx` (and a sibling file under `ACES/`)
- `.gitignore` ignores `*.xlsx`, so these files are never in a clone.

Convention to match: tests are `public static void testXxx()` methods in
`public final class XxxTest` with a private constructor, using `Assert.*`;
round-trip tests build their own temp `.xlsx` with fastexcel (exemplar:
`CatalogRoundTripTest.java:95-127`).

#### Commands you will need

Run these in **PowerShell** from the repo root (Git Bash splits the `;`
classpath separator).

| Purpose | Command | Expected on success |
|---|---|---|
| Compile | `$out="$env:TEMP\aces-out"; New-Item -ItemType Directory -Force $out \| Out-Null; javac --release 11 -encoding UTF-8 -cp "lib/*" -d $out (Get-ChildItem -Recurse src -Filter *.java).FullName` | no output, exit 0 |
| Tests (repo root cwd) | `java "-Dfile.encoding=UTF-8" -cp "lib\*;$out" com.validador.aces.tests.TestRunner` | summary `TODOS PASAN`, `$LASTEXITCODE` = 0 |
| Tests, "fresh clone" simulation | `$abs=(Resolve-Path lib).Path; Push-Location $env:TEMP; java "-Dfile.encoding=UTF-8" -cp "$abs\*;$out" com.validador.aces.tests.TestRunner; Pop-Location` | real-data tests listed as SKIPPED, no failures, exit 0 |
| Ant (only if available) | `& C:\opt\ant\bin\ant.bat test` | BUILD SUCCESSFUL |

(Console may show `?` for accents because of the Windows code page; that is
cosmetic.) The "fresh clone" run uses a different working directory, so
relative paths like `ACES/...` do not resolve — it never touches the user's
data files.

#### Scope

**In scope**:
- `src/com/validador/aces/tests/TestRunner.java`
- `src/com/validador/aces/tests/Assert.java` (add a skip mechanism)
- `src/com/validador/aces/tests/CatalogParserTest.java`, `ApplicationParserTest.java`, `EndToEndTest.java` (guard real-data access only)
- `build.xml` (the `test` target only)

**Out of scope**:
- Any production code under `src/com/validador/aces/` outside `tests/`.
- Adding JUnit or any dependency.
- Rewriting weak tests (e.g. `ExcelReportGeneratorTest.testDefaultReportFileFor_correctSuffix`) — deferred.
- `.gitignore`, `lib/`, `build.bat`, `CLAUDE.md` — Plan 002.

#### Steps

##### Step 1: Record the baseline
Run Compile then Tests. Note the exact final line (`95 tests: 95 passed`).

**Verify**: Tests → `TODOS PASAN`, 95 passed, 0 failed. If not 95/0, STOP.

##### Step 2: Add a skip mechanism
In `Assert.java` add an unchecked `TestSkippedException` (nested static class)
and a helper such as `Assert.assumeFileExists(File f)` that throws it with a
message naming the missing file. In `TestRunner.runTest`, catch it (also
unwrapped from `InvocationTargetException.getCause()`) → print `⊘ name (omitido: <msg>)`,
increment a new `skipped` counter, do **not** increment `failed`. Include the
skipped count in the summary line.

**Verify**: Compile → exit 0.

##### Step 3: Guard real-data tests
At the start of each test method (or in one shared private helper) in
`CatalogParserTest`, `ApplicationParserTest`, `EndToEndTest` that opens
`catalogoDb/...` or `ACES/...`, call `Assert.assumeFileExists(...)` for the
file it needs. Do not change any assertion.

**Verify**: Compile → exit 0; Tests (repo root cwd) → same 95 passed, 0 skipped.
Then the "fresh clone" simulation → those tests show as SKIPPED (expect roughly
15), `failed` = 0, exit 0.

##### Step 4: Make the runner fail on silent-nothing and run deterministically
In `TestRunner.runSuite`:
- sort the discovered methods by name before running;
- if a suite finds zero runnable `test*` methods, record a failure
  ("suite sin tests: <name>") — this catches renamed/non-static methods;
- additionally print a `WARNING` (not failure) for any `public` method named
  `test*` that was skipped because it is non-static or has parameters.

**Verify**: Tests → still 95 passed. Temporarily (in your head, not in the
repo) confirm by reading that an empty suite would now `failed++`; do not
commit a deliberately empty suite.

##### Step 5: Make `ant test` fail on test failure
`build.xml` `test` target: `failonerror="true"` on the `<java>` task. Update
the target's description/comment (drop the stale "(opcional)").

**Verify**: if Ant is available, `ant test` → BUILD SUCCESSFUL. If Ant is not
available, state that explicitly in your final report; do not claim this step
was run. The runner's exit code behavior is already verified by
`$LASTEXITCODE` in Step 1/3.

#### Test plan

No new product tests. Behavior is verified by the command runs above
(repo-root run, fresh-clone simulation) plus one deliberate-failure check:
add a throwaway `public static void testZZ_fails() { Assert.assertTrue(false, "x"); }`
to any existing suite in your working tree, recompile, run the tests and
confirm `$LASTEXITCODE` is 1; then remove it, recompile and confirm exit 0.

#### Done criteria

- [ ] Compile → exit 0
- [ ] Tests from repo root → `TODOS PASAN`, 95 passed, 0 failed, exit 0
- [ ] Fresh-clone simulation → 0 failed, real-data tests reported as skipped, exit 0
- [ ] A deliberately failing test makes the runner exit 1 (then removed)
- [ ] `git status --short` shows changes only under `src/com/validador/aces/tests/` and `build.xml` (plus `plans/`)

#### STOP conditions

Stop if:
- The baseline is not 95/0 (someone else broke something — hand back, don't fix).
- A "real-data" test turns out to need more files than the ones listed (record which and hand back).
- You find test classes not registered in `TestRunner` that you believe should be — report, do not silently register (could change the baseline).
- Fixing a step seems to require touching production code.

On stopping, write a **handback**: current state, desired outcome, lingering
questions. Descriptive, not prescriptive.

#### Maintenance notes

Every later plan adds tests and registers new classes in `TestRunner`; the
zero-test check makes forgetting a method visible. Reviewers should check that
SKIPPED stays rare on a machine that has the data. Deferred: scanning the
package to auto-register suites; replacing the runner with JUnit.




### Plan 002: Make a fresh clone buildable and document the verified commands in CLAUDE.md

> **Executor instructions**: Follow this plan step by step. Run every
> verification command and confirm the expected result before moving on.
> If anything in "STOP conditions" occurs, stop and write a handback —
> do not improvise. When done, update this plan's status row in
> `plans/aces-hardening/README.md`. Do not `git commit`/`git push` unless the
> user asks; leave changes in the working tree.
>
> **Drift check (run first)** (PowerShell, repo root):
> `git diff --stat d185ef8 -- build.xml build.bat manifest.txt .gitignore`
> If in-scope files changed since this plan was written, compare the
> "Current state" excerpts against the live code before proceeding; on a
> mismatch, treat it as a STOP condition.

#### Status

- **Effort**: S
- **Risk**: LOW
- **Depends on**: 001-reliable-test-gate.md
- **Planned at**: revision `d185ef8` (branch `fix/UI-UX`), 2026-10-09

#### Why this matters

A fresh `git clone` cannot compile: the 8 jars in `lib/` are untracked
(`.gitignore` has `*.jar`, and the later `!lib/` line does not re-include the
files inside), and nothing documents where they come from. The jar names are
also duplicated by hand in `build.xml:57` and `manifest.txt:6`, `build.bat`
only works if Ant lives at `C:\opt\ant`, and there is no `CLAUDE.md`, so an
agent (or newcomer) has no authoritative build/test command. After this plan,
a clone builds, the jar list lives in one place, and the commands verified in
Plan 001 are written down.

#### Current state

- `lib/` contains: `aalto-xml-1.4.0.jar`, `commons-compress-1.28.0.jar`,
  `commons-io-2.20.0.jar`, `commons-lang3-3.18.0.jar`, `fastexcel-0.20.2.jar`,
  `fastexcel-reader-0.20.2.jar`, `opczip-1.2.0.jar`, `stax2-api-4.2.2.jar`.
  `git ls-files lib` prints nothing today.
- `.gitignore`: contains `*.jar`, `bin/`, `dist/`, `docs/`, `*.xlsx`; near the
  end it has `!build.xml`, `!lib/`, `!manifest.txt`, `!build.bat`. Git cannot
  re-include a file whose parent *directory pattern* is not the exclusion, so
  `!lib/` does nothing for `lib/*.jar`.
- `build.xml`:
  - line 8: `<property name="test.dir" value="tests"/>` — never referenced.
  - ~line 57: the `jar` target writes a manifest whose `Class-Path` is a
    hardcoded string of the 8 jar names.
  - the `jar` target also copies `lib/*.jar` into `dist/lib`.
  - `clean` deletes `bin`, `dist` **and `docs`**.
- `manifest.txt` (root): static manifest with `X-Build-Date: 2024-01-01`; the
  Ant build generates its own manifest, so this file looks unused — confirm by
  grep before deleting.
- `build.bat:7`: `set "ANT_BIN=C:\opt\ant\bin\ant.bat"`; the script exits with
  an error if that path is missing.
- Target Java level: 11 (`source`/`target` in `build.xml`). Planning machine
  has JDK 25; `--release 11` works.
- No `CLAUDE.md` or `AGENTS.md` exists. No CI.

Convention: Spanish user-facing text in Ant `echo`/`description` and `.bat`
output; keep that.

#### Commands you will need

PowerShell, repo root. `$out` as defined below.

| Purpose | Command | Expected on success |
|---|---|---|
| Compile | `$out="$env:TEMP\aces-out"; New-Item -ItemType Directory -Force $out \| Out-Null; javac --release 11 -encoding UTF-8 -cp "lib/*" -d $out (Get-ChildItem -Recurse src -Filter *.java).FullName` | exit 0 |
| Tests | `java "-Dfile.encoding=UTF-8" -cp "lib\*;$out" com.validador.aces.tests.TestRunner` | `TODOS PASAN`, exit 0 |
| Jars visible to git | `git status --short lib` | 8 lines starting `??` (not hidden) |
| Jars not ignored | `git check-ignore -v lib/fastexcel-0.20.2.jar; $LASTEXITCODE` | no match output, exit code 1 |
| Ant (if present) | `& C:\opt\ant\bin\ant.bat jar` | BUILD SUCCESSFUL, `dist\validador-aces.jar` exists |

#### Scope

**In scope**:
- `.gitignore` (add the jar exception only)
- `build.xml` (Class-Path generation, drop unused `test.dir`, fix stale "(cuando estén listos)" text if present)
- `build.bat` (Ant discovery)
- `manifest.txt` (delete, if unused)
- `lib/README.md` (new: jar names, versions, upstream project, "licenses: Apache-2.0 for commons-*/fastexcel/aalto/opczip — verify before redistribution")
- `CLAUDE.md` (new)

**Out of scope**:
- Upgrading any jar version; Maven/Ivy migration (deferred, see Maintenance notes).
- `build.xml` `test` target (Plan 001 owns it).
- Documentation consolidation (Plan 009).

#### Steps

##### Step 1: Let git see the jars
Add `!lib/*.jar` **after** the `*.jar` rule (put it with the existing `!lib/`
line at the end). Do not `git add`/commit.

**Verify**: `git status --short lib` → 8 `??` lines; `git check-ignore -v lib/fastexcel-0.20.2.jar` → no output, exit code 1.

##### Step 2: One source of truth for the jar list
In `build.xml`, generate the manifest `Class-Path` from the contents of
`lib/*.jar` (Ant `<pathconvert>` over a `<fileset>` with a space separator and
a `lib/` prefix mapper, or equivalent) instead of the hardcoded string. Then
confirm `manifest.txt` is not referenced anywhere (`Grep manifest.txt` across
the repo, ignoring `plans/`) and delete it. Remove the unused `test.dir`
property.

**Verify**: if Ant is available, `ant jar` → BUILD SUCCESSFUL and
`jar xf`/`unzip -p dist\validador-aces.jar META-INF/MANIFEST.MF` shows all 8
jars in `Class-Path`. If Ant is not available, state that and verify by
reading the XML carefully; do not claim it ran.

##### Step 3: Make `build.bat` find Ant
Resolve Ant in this order: `%ANT_HOME%\bin\ant.bat`, `ant.bat` on PATH
(`where ant.bat`), then the current `C:\opt\ant\bin\ant.bat`. Keep the Spanish
help/error text and the existing targets table.

**Verify**: `cmd /c build.bat help` → prints help, exit 0. With none of the
three present the script must still print the "no encontrado" error and exit 1
(check by reading; do not uninstall anything).

##### Step 4: Write `lib/README.md` and `CLAUDE.md`
`CLAUDE.md` (short, factual) must contain: project one-liner; Java 11 source
level; the exact Compile and Tests commands from this plan (PowerShell) and
the Ant equivalents; "tests expect cwd = repo root; tests that need
`catalogoDb/`/`ACES/` real data are SKIPPED when absent (Plan 001)"; package
map (`models, parsers, validation, comparison, reporting, gui, tests`);
conventions (Spanish UI/Javadoc, tests are `public static void testXxx()` in
`*Test` classes registered in `TestRunner`, no JUnit); "do not edit generated
dirs `bin/`, `dist/`".

**Verify**: Compile and Tests commands copied from `CLAUDE.md` run as written
→ exit 0 / `TODOS PASAN`.

#### Test plan

No new tests. Verification is the command table above.

#### Done criteria

- [ ] `git status --short lib` → 8 `??` entries and `git check-ignore` exit code 1
- [ ] Compile and Tests succeed (`TODOS PASAN`)
- [ ] `build.xml` no longer contains the literal jar-name string; `manifest.txt` gone; `test.dir` gone
- [ ] `build.bat help` works and Ant lookup follows the order above
- [ ] `CLAUDE.md` and `lib/README.md` exist; commands in `CLAUDE.md` were run as written
- [ ] No files outside the in-scope list modified

#### STOP conditions

Stop if:
- `manifest.txt` is referenced by `build.xml`, `build.bat` or any script.
- Committing the jars looks unwelcome (repo owner policy unknown): leave them
  untracked-but-visible and say so; do **not** `git add` them.
- A jar's license cannot be established — still write `lib/README.md` but
  mark it "unverified" and hand back.
- Ant generation of `Class-Path` requires a newer Ant than the user's.

On stopping, write a **handback**: current state, desired outcome, lingering
questions. Descriptive, not prescriptive.

#### Maintenance notes

Upgrading a jar now means replacing one file in `lib/` and updating
`lib/README.md`. Deferred: moving to Ivy/Maven (bigger change), a vulnerability
check of the jar versions (not verified during planning; commons-lang3 3.18.0
is believed to contain a CVE-2025-48924 fix — confirm), and CI (blocked on the
real-data dependency being synthetic — Plan 001 only skips those tests).




### Plan 003: Make the parsers read the catalog and ACES files faithfully (no silent column shifts, case drift or dropped rows)

> **Executor instructions**: Follow this plan step by step. Run every
> verification command and confirm the expected result before moving on.
> If anything in "STOP conditions" occurs, stop and write a handback —
> do not improvise. When done, update this plan's status row in
> `plans/aces-hardening/README.md`. Do not `git commit`/`git push` unless the
> user asks; leave changes in the working tree.
>
> **Drift check (run first)** (PowerShell, repo root):
> `git diff --stat d185ef8 -- src/com/validador/aces/parsers src/com/validador/aces/models/AttributeRequirement.java src/com/validador/aces/gui/CatalogLoadPanel.java src/com/validador/aces/gui/ApplicationLoadPanel.java src/com/validador/aces/tests`
> If in-scope files changed since this plan was written, compare the
> "Current state" excerpts against the live code before proceeding; on a
> mismatch, treat it as a STOP condition.

#### Status

- **Effort**: M
- **Risk**: LOW–MED (changes numbers users see; that is the point)
- **Depends on**: 001-reliable-test-gate.md
- **Planned at**: revision `d185ef8` (branch `fix/UI-UX`), 2026-10-09

#### Why this matters

The compliance % is the product. Three parser defects silently falsify it:
(1) a blank header cell in the catalog shifts every attribute to its right onto
the wrong column, so Required/Optional flags land on the wrong attributes;
(2) requirement values are matched case-sensitively and anything unknown
becomes "Not Required", so `required` or `Req` removes an attribute from the
denominator and overstates compliance; (3) ACES rows with an empty `Make` are
dropped with only a `System.err` line (a desktop app has no console), so they
vanish from totals and reports. After this plan, (1) is fixed, (2) is matched
case-insensitively with unknown values reported, and (3) dropped-row counts and
catalog warnings are shown to the user.

#### Current state

Domain: the catalog Excel has one row per product line; columns 0–3 are fixed
(ID, name, category, subcategory) and from column 4 each header is an attribute
whose cell is `Required` / `Optional` / `Not Required`. The ACES Excel has one
row per application (Make, Model, Year, Product, optional PartNumber,
MfrLabel, Position) plus attribute columns.

`src/com/validador/aces/parsers/ExcelCatalogParser.java`
- `readAttributeHeaders` (lines 129-141) returns a compacted `List<String>`;
  a blank header does `continue` after a `System.err` message:
  ```java
  for (int i = FIRST_ATTRIBUTE_COLUMN; i < cellCount; i++) {
      String header = headerRow.getCellAsString(i).orElse(null);
      if (header == null || header.trim().isEmpty()) { System.err.println(...); continue; }
      headers.add(header);
  }
  ```
- `buildProductLine` (lines 143-166) reads the cell with the **list index**, not
  the original column — this is the bug:
  ```java
  for (int i = 0; i < attributeHeaders.size(); i++) {
      String headerName = attributeHeaders.get(i);
      String cellValue  = row.getCellAsString(FIRST_ATTRIBUTE_COLUMN + i).orElse("Not Required");
      pl.addAttribute(new Attribute(headerName, headerName, cellValue));
  }
  ```
- Rows with no ID are skipped silently (line 144-145); rows with an ID but no
  name are skipped with a `System.err` line (148-151).

`src/com/validador/aces/models/AttributeRequirement.java` lines 29-37:
`fromCellValue` does `switch (cellValue.trim())` on the exact strings
`"Required"`, `"Optional"`, `"Not Required"`; null and anything else →
`NOT_REQUIRED`. `Attribute` (models) builds its requirement from the cell
string via this method (see its String-arg constructor).

`src/com/validador/aces/parsers/ExcelApplicationParser.java`
- Public API used by tests and the GUI: `parse(File)`, `parse(File, String)`,
  `parse(File, String, Set<String>)` returning `List<Application>` — **do not
  change these signatures**.
- `processRows` (lines ~199-210): loop `buildApplication(...)`; a `null` result
  increments `skipped`; after the loop:
  `System.err.println("ExcelApplicationParser: " + skipped + " filas omitidas (Make vacío).");`
- `buildApplication` (line 227-230): `String make = cell(row, columns.core.get("make")); if (make == null) return null;`
- The GUI creates the parser inline:
  `ApplicationLoadPanel.java:460` → `return new ExcelApplicationParser().parse(file, sheet, interest);`
  inside a `SwingWorker<List<Application>, Void>` (lines 455-489); success is
  shown via `showSuccess(apps, sheet)` and `window.setStatus("✔  ACES cargado — N aplicaciones.", ...)`.
- Catalog GUI: `CatalogLoadPanel.java:493` → `new ExcelCatalogParser().parse(file, sheet)`;
  success handling around line 500 (`window.setLoadedCatalog(catalog)`).

Test conventions: `public static void testXxx()` in `public final class XxxTest`,
`Assert.*`, temp `.xlsx` written with fastexcel — exemplar
`tests/CatalogRoundTripTest.java:95-127` (`writeTmpCatalog`) and the writer
helper in `tests/ApplicationRoundTripTest.java` (read it before writing new
application fixtures). New suites must be registered in
`tests/TestRunner.java` (list at lines 30-68; Plan 001 makes an empty suite a
failure).

#### Commands you will need

PowerShell, repo root.

| Purpose | Command | Expected on success |
|---|---|---|
| Compile | `$out="$env:TEMP\aces-out"; New-Item -ItemType Directory -Force $out \| Out-Null; javac --release 11 -encoding UTF-8 -cp "lib/*" -d $out (Get-ChildItem -Recurse src -Filter *.java).FullName` | exit 0 |
| Tests | `java "-Dfile.encoding=UTF-8" -cp "lib\*;$out" com.validador.aces.tests.TestRunner` | `TODOS PASAN`, exit 0 |

#### Scope

**In scope**:
- `src/com/validador/aces/parsers/ExcelCatalogParser.java`
- `src/com/validador/aces/parsers/ExcelApplicationParser.java`
- `src/com/validador/aces/models/AttributeRequirement.java`
- `src/com/validador/aces/gui/CatalogLoadPanel.java`, `ApplicationLoadPanel.java` (display of warnings only)
- `src/com/validador/aces/tests/ParserRegressionTest.java` (new), `TestRunner.java` (register it)

**Out of scope**:
- Header detection beyond row 1, numeric/date cell formatting (`getCellText`), accent/whitespace normalization, duplicate catalog headers — all LOW-confidence audit leads, deferred.
- `Comparator` and validators (Plan 004).
- Treating unknown requirement text as an error: keep mapping unknown → `NOT_REQUIRED` (compat), but warn.

#### Steps

##### Step 1: Write the failing regression tests first
Create `ParserRegressionTest` with temp-file fixtures (delete in `finally`):
1. Catalog with a blank header cell at column 5 (headers `A`, blank, `C`) and
   one product row (`Required`, `Optional`, `Required`... choose values so a
   shift is detectable) → `C` must have the requirement written under `C`'s own
   column; the blank column produces no attribute.
2. Catalog cells `required`, `REQUIRED`, ` Optional `, `not required` →
   REQUIRED, REQUIRED, OPTIONAL, NOT_REQUIRED.
3. Catalog cell `Req` (non-empty, unrecognized) → attribute is NOT_REQUIRED **and**
   the parser exposes a warning mentioning the product, attribute and value.
4. ACES file with 5 data rows of which 2 have empty Make → 3 applications and
   the parser reports 2 skipped rows.
Register the suite in `TestRunner`.

**Verify**: Compile → exit 0; Tests → the new tests 1–4 FAIL (or do not compile
against the missing API — adding the minimal API stubs in Step 2 first is
acceptable), all pre-existing tests still pass.

##### Step 2: Fix the catalog column mapping
In `ExcelCatalogParser`, keep each header's original column index alongside its
name (e.g. a small private holder or parallel list) and read each row's cell
by that original index. Blank headers are still omitted, but no longer shift
anything. Surface the omission as a warning (Step 4), not only `System.err`.

**Verify**: test 1 passes; Tests → all pass.

##### Step 3: Match requirements case-insensitively and flag unknown values
`AttributeRequirement.fromCellValue`: compare with `equalsIgnoreCase` after
trim; keep null/unknown → `NOT_REQUIRED`. Add a small public static
`isRecognized(String)` (true for blank/null "treated as Not Required" **and**
the three known labels, false otherwise) so the catalog parser can detect
unknown non-empty values. In `ExcelCatalogParser.buildProductLine` collect a
warning for each unrecognized non-empty cell.

**Verify**: tests 2 and 3 pass; Tests → all pass.

##### Step 4: Expose warnings and skipped-row counts
Give each parser instance a read-only accessor for what happened during its
last parse — e.g. `List<String> getWarnings()` on `ExcelCatalogParser` (blank
headers, rows skipped for missing name, unrecognized requirement values,
capped at a sensible number with a "+N more" entry) and
`int getSkippedRowCount()` on `ExcelApplicationParser`. Existing `parse(...)`
signatures stay unchanged. Reset the state at the start of each `parse`.

**Verify**: test 4 passes; Tests → all pass.

##### Step 5: Show them to the user
`ApplicationLoadPanel`: create the parser instance in a local `final` before
the worker so `done()` can read `getSkippedRowCount()`; when > 0 add one line
to the success summary / status text ("N filas omitidas por Make vacío").
`CatalogLoadPanel`: when warnings exist, add a count line to the success
summary and make the full list reachable (tooltip, or a `JOptionPane` with a
scrollable text area — match what the panel already uses for messages). Keep
Spanish text and the panels' existing visual style.

**Verify**: Compile → exit 0. Manual smoke (record the result in your final
report; GUI has no automated tests): launch with
`java -cp "lib\*;$out" com.validador.aces.Launcher`, load a catalog written
with a blank header cell and an ACES file with blank-Make rows (generate them
with the test fixtures' writers into `$env:TEMP`), confirm the messages appear.

#### Test plan

New `ParserRegressionTest` as above (4 tests minimum). Existing tests are the
regression net: `CatalogParserTest`, `ApplicationParserTest`, the two
round-trip suites, `EndToEndTest` must stay green (real-data ones may show as
SKIPPED without the data after Plan 001 — on the planning machine they run).
**Verify**: Tests → `TODOS PASAN`; count ≥ 99 (95 baseline + 4).

#### Done criteria

- [ ] Compile → exit 0; Tests → `TODOS PASAN`, ≥ 99 passed, 0 failed
- [ ] `ParserRegressionTest` tests 1–4 exist, were seen failing before Steps 2–4, and pass now
- [ ] `parse(File)`, `parse(File,String)`, `parse(File,String,Set)` signatures unchanged (`git diff` shows no change to those lines' signatures)
- [ ] No files outside the in-scope list modified

#### STOP conditions

Stop if:
- Fixing the column index mapping changes the output of `CatalogParserTest`
  against the real catalog (`catalogoDb/...`) — that means the real file has
  blank headers *and* the numbers legitimately move; hand back with the
  before/after counts of Required attributes per line for the owner to judge.
- `Attribute`'s requirement construction does not go through
  `AttributeRequirement.fromCellValue` (then the case fix lands in the wrong
  place — describe what you found).
- The GUI success panels cannot show extra text without restructuring them.
- A design fork appears on how to expose warnings (instance accessor vs result
  object) that makes existing callers change.

On stopping, write a **handback**: current state, desired outcome, lingering
questions. Descriptive, not prescriptive.

#### Maintenance notes

Reviewer should scrutinize: that unknown requirement values still map to
`NOT_REQUIRED` (intentional, compat) and are only *reported*. Any real catalog
that previously had shifted columns will now produce different compliance
numbers — tell the user before they compare against old reports. Deferred:
header-row detection (banner rows), `Locale.ROOT` for `toLowerCase`,
whitespace/accent normalization shared by catalog and ACES, duplicate catalog
headers, numeric cell formatting.




### Plan 004: Resolve each application's product line once in the Comparator (fixes duplicate-name divergence and the O(apps × lines) scan)

> **Executor instructions**: Follow this plan step by step. Run every
> verification command and confirm the expected result before moving on.
> If anything in "STOP conditions" occurs, stop and write a handback —
> do not improvise. When done, update this plan's status row in
> `plans/aces-hardening/README.md`. Do not `git commit`/`git push` unless the
> user asks; leave changes in the working tree.
>
> **Drift check (run first)** (PowerShell, repo root):
> `git diff --stat d185ef8 -- src/com/validador/aces/comparison/Comparator.java src/com/validador/aces/validation src/com/validador/aces/models/Catalog.java src/com/validador/aces/tests`
> If in-scope files changed since this plan was written, compare the
> "Current state" excerpts against the live code before proceeding; on a
> mismatch, treat it as a STOP condition.

#### Status

- **Effort**: M
- **Risk**: MED (core compliance path; guarded by characterization tests)
- **Depends on**: 001-reliable-test-gate.md (003 is independent but both register tests in `TestRunner`; execute 003 first to avoid merge noise)
- **Planned at**: revision `d185ef8` (branch `fix/UI-UX`), 2026-10-09

#### Why this matters

`Comparator.compareAll` builds a name→`ProductLine` index and a
name→`ValidationSchema` cache so it never rescans the catalog per application —
but then calls `CompositeValidator.validate(application, catalog)`, whose
`AttributeValidator` re-resolves the line with a linear
`Catalog.findProductByName` and builds a fresh `ValidationSchema` for every
application. With the real data (~38k catalog lines × ~82k applications, per
`tasks.md`) that is on the order of billions of `equalsIgnoreCase` calls: the
optimization exists only on paper. The same split causes a correctness bug:
when two product lines share a name, the index keeps the **last**, while the
validator keeps the **first**, so `total` (from one line) and `invalid` (from
the other) can disagree and `total - invalid` can go negative, which makes
`ComplianceMetrics` throw. After this plan each application is resolved
exactly once and total/invalid come from the same line.

#### Current state

`src/com/validador/aces/comparison/Comparator.java`
- `compareAll` (≈ lines 150-175): builds `productIndex` and `schemaCache`, then
  per application:
  ```java
  String key = normalizeKey(application.getProductName());
  ProductLine line = key == null ? null : productIndex.get(key);
  ValidationSchema schema = key == null ? null : schemaCache.get(key);
  results.add(compareInternalOptimized(application, catalog, line, schema));
  ```
- `buildProductLineIndex` (185-194): `index.put(key, line)` → **last wins**.
- `compareInternalOptimized` (222-249): creates a new `CompositeValidator` +
  `AttributeValidator` per application, calls
  `compositeValidator.validate(application, catalog)` (re-resolves), then
  `total = schema.getRequiredAttributes().size()` (from the *index* line) and
  `missingCount = countErrorsByCode(allErrors, MISSING_REQUIRED_ATTRIBUTE)`
  (from the *validator's* line); `valid = total - missingCount`.
- `compare(...)` / `compareInternal` (≈ lines 115 and 258-300) is a second,
  near-duplicate path used for single applications.
- `normalizeKey` (251-256): `value.trim().toLowerCase()` or `null` if blank.

`src/com/validador/aces/validation/AttributeValidator.java:35-71`
`validate(Application, Catalog)`: null checks; `catalog.findProductByName(app.getProductName())`;
if `null` → one `WARNING` with code `PRODUCT_LINE_NOT_FOUND` (constant on the
class) and return; else `new ValidationSchema(line)`,
`schema.findMissingRequiredAttributes(application)` → one `ERROR` per name with
code `MISSING_REQUIRED_ATTRIBUTE` (message
`"El atributo requerido '<name>' no está presente en la aplicación"`,
`attributeName`, `line.getName()`).

`src/com/validador/aces/models/Catalog.java:120-126` `findProductByName`: stream,
`equalsIgnoreCase` on trimmed input, **`findFirst`** (first wins).

`src/com/validador/aces/comparison/ComplianceMetrics.java:47-49` throws
`IllegalArgumentException` if satisfied < 0 or > total.

Existing tests to keep green and imitate: `tests/ComparatorTest.java`
(in-memory data; helpers `buildMultiRequiredCatalog()`, `appWithAttrs(...)`;
shared `CMP = new Comparator("test")`), `tests/AttributeValidatorTest.java`,
`tests/CompositeValidatorTest.java`, `tests/ValidationIdempotenceTest.java`,
`tests/EndToEndTest.java`.

**Decision already taken (do not re-litigate):** duplicate product-line names
resolve **first-wins**, matching `Catalog.findProductByName` and the
single-application `compare` path.

#### Commands you will need

PowerShell, repo root.

| Purpose | Command | Expected on success |
|---|---|---|
| Compile | `$out="$env:TEMP\aces-out"; New-Item -ItemType Directory -Force $out \| Out-Null; javac --release 11 -encoding UTF-8 -cp "lib/*" -d $out (Get-ChildItem -Recurse src -Filter *.java).FullName` | exit 0 |
| Tests | `java "-Dfile.encoding=UTF-8" -cp "lib\*;$out" com.validador.aces.tests.TestRunner` | `TODOS PASAN`, exit 0 |

#### Scope

**In scope**:
- `src/com/validador/aces/comparison/Comparator.java`
- `src/com/validador/aces/validation/AttributeValidator.java` (add an overload; keep the existing `validate(Application, Catalog)` behavior byte-for-byte)
- `src/com/validador/aces/tests/ComparatorTest.java` or a new `ComparatorEquivalenceTest.java` (+ `TestRunner.java` registration)

**Out of scope**:
- `Catalog.findProductByName` (keep as is, still used by the single-app path and tests).
- Wiring Enum/Range/DateFormat validators, `ComparisonCache`, any GUI code.
- Changing compliance semantics (invalid = count of MISSING_REQUIRED errors stays).
- Adding progress/cancel to `compareAll`.

#### Steps

##### Step 1: Pin current behavior with equivalence tests
Add tests (in-memory data, no files) that compare `CMP.compare(app, catalog)`
against the corresponding entry of `CMP.compareAll(apps, catalog)` for the
same inputs and assert equal `totalAttributes`, `validAttributes`,
`invalidAttributes`, error codes/attribute names, `partNumber`, optional
attribute lists. Cover: all required present; some missing; unclassified
product (code `PRODUCT_LINE_NOT_FOUND`, totals 0); blank product; product with
different case/padding (`"  mulTi PRODUCT "`).

**Verify**: Tests → new tests pass on the unmodified code (this is a
characterization baseline). If any fails, that is a pre-existing divergence:
STOP and hand back.

##### Step 2: Add the failing duplicate-name test
Catalog with two lines named `"Dup"` (different ids) whose required sets
differ (line 1: `A`; line 2: `A`,`B`,`C`). Application with product `"dup"`
missing `A` only. Assert (first-wins): total = 1, invalid = 1, valid = 0 via
both `compare` and `compareAll`, and no exception from building
`ComplianceMetrics` from the result.

**Verify**: Tests → this new test FAILS on current code (total/invalid come
from different lines). Record the failure text in your report.

##### Step 3: Resolve once, count from the same source
- `buildProductLineIndex`: first wins (`putIfAbsent`).
- Add an `AttributeValidator` method taking the already-resolved
  `ProductLine` and `ValidationSchema` (name it e.g. `validateResolved`) that
  holds the logic currently inline in `validate`; make
  `validate(Application, Catalog)` resolve via `findProductByName`, build the
  schema, and delegate. Behavior of the old method must not change.
- In `compareAll`'s per-application work, call the resolved-variant directly
  (no `CompositeValidator`, no `catalog.findProductByName`, no
  `new ValidationSchema` per app). Derive `invalid` from the same `missing`
  list that produced the errors, and `total` from the same schema, so
  `0 ≤ invalid ≤ total` by construction.
- Merge `compareInternal` and `compareInternalOptimized` into one private
  method taking `(application, catalog, line, schema)` where `line`/`schema`
  may be null; the single-application `compare` resolves them via the same
  normalization (`normalizeKey`) used by `compareAll` — keep `compare`'s
  public behavior and its exception messages for null args.
- Keep `stopOnFirstCriticalError` working if it has a public setter/getter
  that tests use: if you can no longer honor it because there is only one
  validator, keep the API and document it as a no-op for a single validator —
  do not delete public methods used by tests.

**Verify**: Compile → exit 0; Tests → step-1 tests still pass, the duplicate
test now passes, all pre-existing tests pass.

##### Step 4: Prove the hot path is gone
Structural check: `Grep` for `findProductByName` and `new ValidationSchema`
under `src/com/validador/aces/comparison/` and `src/com/validador/aces/gui/`.

**Verify**: neither appears in the per-application code path of `compareAll`
(only in index/cache building and the single-app `compare` resolution).
Then run a one-off timing **outside the repo**: write a scratch class in
`$env:TEMP` that builds a catalog of 20 000 lines × 94 required attributes and
50 000 applications and times `compareAll`; report the number in your final
summary (no assertion, no committed benchmark). If it exceeds ~30 s, STOP and
hand back with the profile.

#### Test plan

Step 1 equivalence tests (≥ 5), Step 2 duplicate-name test (1), pattern:
`ComparatorTest.java` (in-memory fixtures). Register any new class in
`TestRunner`. **Verify**: Tests → `TODOS PASAN`, no test removed or weakened.

#### Done criteria

- [ ] Compile → exit 0; Tests → `TODOS PASAN`; test count = previous + new, none removed
- [ ] The duplicate-name test failed before Step 3 and passes after
- [ ] `AttributeValidator.validate(Application, Catalog)` outputs unchanged (its existing tests untouched and green)
- [ ] No per-application `findProductByName` / `new ValidationSchema` / `new CompositeValidator` in `compareAll`
- [ ] No files outside the in-scope list modified; timing figure reported

#### STOP conditions

Stop if:
- Step 1 tests expose a divergence between `compare` and `compareAll` today.
- Dropping `CompositeValidator` from the batch path changes any existing test
  result (this suggests behavior depended on it — describe, don't paper over).
- `ComparisonResult`/`ValidationError` need changes to carry the same data.
- Real catalogs contain duplicate names with different required sets and the
  owner might prefer "merge" over "first wins" — that is a product decision:
  hand back with an example from the real catalog if you can detect one
  (read-only).

On stopping, write a **handback**: current state, desired outcome, lingering
questions. Descriptive, not prescriptive.

#### Maintenance notes

First-wins is now the single rule for duplicate names; the duplicate should
ideally be reported to the user (catalog warning) — deferred to a follow-up
since it needs a place in the GUI. `AttributeValidator.validateResolved`
exists so future validators (Enum/Range) can also consume pre-resolved lines
without re-scanning. A reviewer should check that totals for non-duplicate
data are bit-identical to before (the Step 1 tests do exactly this).




### Plan 005: Make report export safe (confirm overwrite, never overwrite the ACES input, write atomically)

> **Executor instructions**: Follow this plan step by step. Run every
> verification command and confirm the expected result before moving on.
> If anything in "STOP conditions" occurs, stop and write a handback —
> do not improvise. When done, update this plan's status row in
> `plans/aces-hardening/README.md`. Do not `git commit`/`git push` unless the
> user asks; leave changes in the working tree.
>
> **Drift check (run first)** (PowerShell, repo root):
> `git diff --stat d185ef8 -- src/com/validador/aces/reporting/ExcelReportGenerator.java src/com/validador/aces/gui/ValidationPanel.java src/com/validador/aces/tests/ExcelReportGeneratorTest.java`
> If in-scope files changed since this plan was written, compare the
> "Current state" excerpts against the live code before proceeding; on a
> mismatch, treat it as a STOP condition.

#### Status

- **Effort**: S–M
- **Risk**: LOW
- **Depends on**: 001-reliable-test-gate.md
- **Planned at**: revision `d185ef8` (branch `fix/UI-UX`), 2026-10-09

#### Why this matters

The "export report" button lets the user pick any path. A plain `JFileChooser`
does not ask before overwriting, the generator opens the target with
`new FileOutputStream(outputFile)` (truncating it immediately), and nothing
stops the user from choosing the very ACES `.xlsx` they just loaded — which
would destroy their source data. The write is also not atomic: a failure
half-way leaves a truncated, unreadable file. The Javadoc even says the output
"must never be the original ACES" but nothing enforces it. After this plan,
overwriting asks first, the loaded ACES file cannot be chosen, and a failed
export leaves any existing target untouched.

#### Current state

`src/com/validador/aces/gui/ValidationPanel.java` (export handler, lines ≈ 436-488):
```java
File acesFile = window.getLoadedAcesFile();
File defaultOut = acesFile != null ? ExcelReportGenerator.defaultReportFileFor(acesFile)
                                   : new File(System.getProperty("user.home"), "Reporte_Auditoria_ACES.xlsx");
JFileChooser chooser = new JFileChooser(defaultOut.getParentFile());
... chooser.setSelectedFile(defaultOut); filter .xlsx; setAcceptAllFileFilterUsed(false);
if (chooser.showSaveDialog(window) != JFileChooser.APPROVE_OPTION) return;
File outputFile = chooser.getSelectedFile();
if (!outputFile.getName().toLowerCase().endsWith(".xlsx"))
    outputFile = new File(outputFile.getAbsolutePath() + ".xlsx");
final File finalOut = outputFile;
... new SwingWorker<Void, Void>() { doInBackground: new ExcelReportGenerator().generateAndWriteBatch(snapshot, finalOut); ... }
```
Errors from the worker are already surfaced (`ExecutionException` branch shows
a dialog with the cause message) — keep that.

`src/com/validador/aces/reporting/ExcelReportGenerator.java:295-316`
`writeReportToFile(Report, File)`: validates args, then
`try (OutputStream os = new FileOutputStream(outputFile)) { Workbook workbook = new Workbook(os, ...); ... workbook.finish(); }`.
`generateAndWriteBatch` (325-329) calls it. `defaultReportFileFor` (340-349)
returns a sibling `<base>_Reporte_Auditoria.xlsx`.

`MainWindow.getLoadedAcesFile()` returns the loaded ACES `File` (or null). The
catalog file is **not** stored in `MainWindow` (out of scope to add it).

`AuditPanel.java:171-198` has its own CSV export using `FileDialogHelper`
(`FileDialogHelper.java:42-51`, also without overwrite confirmation) — see
"Out of scope".

Test conventions: `tests/ExcelReportGeneratorTest.java` (temp `.xlsx` in the
system temp dir, `Assert.*`, `public static void testXxx()`).

#### Commands you will need

PowerShell, repo root.

| Purpose | Command | Expected on success |
|---|---|---|
| Compile | `$out="$env:TEMP\aces-out"; New-Item -ItemType Directory -Force $out \| Out-Null; javac --release 11 -encoding UTF-8 -cp "lib/*" -d $out (Get-ChildItem -Recurse src -Filter *.java).FullName` | exit 0 |
| Tests | `java "-Dfile.encoding=UTF-8" -cp "lib\*;$out" com.validador.aces.tests.TestRunner` | `TODOS PASAN`, exit 0 |

#### Scope

**In scope**:
- `src/com/validador/aces/reporting/ExcelReportGenerator.java` (`writeReportToFile` atomic write; a small public static same-path helper)
- `src/com/validador/aces/gui/ValidationPanel.java` (export handler only)
- `src/com/validador/aces/tests/ExcelReportGeneratorTest.java` (new tests)

**Out of scope**:
- `AuditPanel` CSV export and `FileDialogHelper` (a separate CSV-quality follow-up; note it in your report, don't touch).
- Storing/refusing the catalog file path.
- Report content/format.

#### Steps

##### Step 1: Atomic write in the generator
`writeReportToFile`: write the workbook to a temp file in the **same
directory** as `outputFile` (e.g. `Files.createTempFile(dir, base, ".tmp")`),
then `Files.move(tmp, outputFile, REPLACE_EXISTING)` (try `ATOMIC_MOVE`, fall
back to plain replace if the filesystem refuses). On any exception, delete the
temp file and rethrow; the original `outputFile` (if any) must be untouched.
Keep the method signature and the existing argument validation/messages.

**Verify**: Compile → exit 0; existing `ExcelReportGeneratorTest`/`EndToEndTest`/
`ReportCompletenessTest` still pass.

##### Step 2: Same-file guard helper
Add `public static boolean isSameFile(File a, File b)` (null-safe; compare
`toPath().toRealPath()` when both exist, else normalized absolute paths;
case-insensitive on Windows is handled by `Path.equals`/`Files.isSameFile` —
prefer `Files.isSameFile` when both exist). Place it in `ExcelReportGenerator`
so the GUI and tests share it.

**Verify**: Compile → exit 0.

##### Step 3: GUI guards
In the `ValidationPanel` export handler, after the `.xlsx` extension fix and
before starting the worker:
1. if `isSameFile(outputFile, window.getLoadedAcesFile())` → error dialog
   "No se puede sobrescribir el archivo ACES original…", return (do not start
   the worker, do not call `setButtonsEnabled(false)`);
2. else if `outputFile.exists()` → `JOptionPane.showConfirmDialog` (YES/NO,
   default NO) "El archivo ya existe. ¿Desea reemplazarlo?"; on NO return.
Spanish text, same dialog style as neighbours (`JOptionPane` with `window`
as parent).

**Verify**: Compile → exit 0. Manual smoke (GUI has no automated tests; report
the outcome): run `java -cp "lib\*;$out" com.validador.aces.Launcher`, load a
small catalog+ACES (fixtures from the test writers, written to `$env:TEMP`),
run the audit, export: (a) choose the ACES file → refused; (b) choose an
existing report → confirm dialog, NO leaves it intact; (c) new name → succeeds.

#### Test plan

New tests in `ExcelReportGeneratorTest`:
- writing to a path that already holds a (dummy) file replaces it with a valid
  workbook (re-open with the project's `ExcelCatalogParser`-style reader or
  `ReadableWorkbook` and assert the sheet exists);
- writing into a non-existent directory throws `IOException` and leaves no
  stray `*.tmp` in the parent;
- failed write to an existing target leaves the original bytes intact
  (e.g. induce failure by passing a `Report` whose rendering throws, or an
  `outputFile` whose parent is a read-only/nonexistent directory — pick what
  is reliable on Windows and explain it in a comment);
- `isSameFile` true for the same path spelled two ways (`a\.\b.xlsx` vs
  `a\b.xlsx`) and for a real file vs itself; false for different files; false
  when either is null.
**Verify**: Tests → `TODOS PASAN`, ≥ previous count + 4.

#### Done criteria

- [ ] Compile → exit 0; Tests → `TODOS PASAN` with the new tests
- [ ] `FileOutputStream(outputFile)` no longer appears in `writeReportToFile`
- [ ] Manual smoke (a)(b)(c) performed and reported
- [ ] No files outside the in-scope list modified

#### STOP conditions

Stop if:
- `Files.move` replace semantics are unreliable on the target filesystem
  (e.g. network drive) — describe what happened.
- The export handler has changed so the guard point is unclear.
- You find other save paths (besides `ValidationPanel` and `AuditPanel`) that
  write user-chosen files — report them, don't expand scope.

On stopping, write a **handback**: current state, desired outcome, lingering
questions. Descriptive, not prescriptive.

#### Maintenance notes

Follow-up (deferred): same overwrite confirmation and UTF-8/quoting fixes for
the audit-history CSV export (`AuditPanel.java:171-198`), and a
`FileDialogHelper`-based shared save dialog (Plan 007+ cleanup candidate).
Reviewer should check Windows-specific behavior of `Files.move` with a target
open in Excel (fails with an `IOException` — the existing error dialog shows it).




### Plan 006: Invalidate audit results when the catalog or ACES file changes

> **Executor instructions**: Follow this plan step by step. Run every
> verification command and confirm the expected result before moving on.
> If anything in "STOP conditions" occurs, stop and write a handback —
> do not improvise. When done, update this plan's status row in
> `plans/aces-hardening/README.md`. Do not `git commit`/`git push` unless the
> user asks; leave changes in the working tree.
>
> **Drift check (run first)** (PowerShell, repo root):
> `git diff --stat d185ef8 -- src/com/validador/aces/gui src/com/validador/aces/Launcher.java`
> If in-scope files changed since this plan was written, compare the
> "Current state" excerpts against the live code before proceeding; on a
> mismatch, treat it as a STOP condition.

#### Status

- **Effort**: S–M
- **Risk**: MED (GUI has no automated tests; manual smoke required)
- **Depends on**: 005-safe-report-export.md (both edit `ValidationPanel.java`; do 005 first)
- **Planned at**: revision `d185ef8` (branch `fix/UI-UX`), 2026-10-09

#### Why this matters

After an audit run, loading a different catalog or ACES file leaves the old
results in place: the Statistics tab, the Validation results table and the
Export button keep using the *previous* run, so a user can export a report that
does not correspond to the files currently loaded. Also, when an ACES load
fails, the stale `loadedAcesFile` remains, so the suggested export filename is
derived from the old file. After this plan, changing either input clears the
previous results everywhere and the UI returns to its idle state.

#### Current state

`src/com/validador/aces/gui/MainWindow.java` (lines 572-625) holds shared state:
```java
private Catalog loadedCatalog;
private List<Application> loadedApplications;
private File loadedAcesFile;
private Map<String, List<ComparisonResult>> lastComparisonResults;
public void setLoadedCatalog(Catalog catalog)       { this.loadedCatalog = catalog; checkCanRun(); }       // 586-589
public void setLoadedApplications(List<Application> apps) { this.loadedApplications = apps; checkCanRun(); } // 602-606
public void setLoadedAcesFile(File file)            { this.loadedAcesFile = file; }                       // 614
public void setLastComparisonResults(Map<...> results) { this.lastComparisonResults = results; }            // 618-621
```
`lastComparisonResults` is never cleared. Panels are wired in `Launcher.java:37-42`
(and `MainWindow.main` at ~671-674): `new ValidationPanel(mainWindow); new StatisticsPanel(mainWindow);`
and `mainWindow.setAuditPanel(auditPanel)` — the existing pattern for panel→window
registration is `setAuditPanel` (line 629).

`ValidationPanel.java`: states `ST_IDLE` (line 66), `ST_RUNNING`, `ST_RESULTS`;
`private void switchState(String state)` (line 492); fields `lastResults`,
`lastByProductLine`, `tableModel`; results are published with
`window.setLastComparisonResults(lastByProductLine)` (line 331).

`StatisticsPanel.java`: `refresh()` (line 108) reads
`window.getLastComparisonResults()` and is invoked from `componentShown`
(line 101), so clearing the window-level results is enough for it.

`ApplicationLoadPanel.java:455-489`: on success calls `setLoadedAcesFile(file)`
then `setLoadedApplications(apps)`; on failure (`ExecutionException`, line
478) only `setLoadedApplications(null)` — `loadedAcesFile` stays stale.
`CatalogLoadPanel.java:~500-514`: `setLoadedCatalog(catalog)` / `setLoadedCatalog(null)`.

#### Commands you will need

PowerShell, repo root.

| Purpose | Command | Expected on success |
|---|---|---|
| Compile | `$out="$env:TEMP\aces-out"; New-Item -ItemType Directory -Force $out \| Out-Null; javac --release 11 -encoding UTF-8 -cp "lib/*" -d $out (Get-ChildItem -Recurse src -Filter *.java).FullName` | exit 0 |
| Tests | `java "-Dfile.encoding=UTF-8" -cp "lib\*;$out" com.validador.aces.tests.TestRunner` | `TODOS PASAN`, exit 0 |
| Launch for smoke | `java -cp "lib\*;$out" com.validador.aces.Launcher` | window opens |

#### Scope

**In scope**:
- `src/com/validador/aces/gui/MainWindow.java`
- `src/com/validador/aces/gui/ValidationPanel.java`
- `src/com/validador/aces/gui/ApplicationLoadPanel.java`, `CatalogLoadPanel.java` (only if needed to call the invalidation)

**Out of scope**:
- Worker cancellation / sheet-selection race (audit lead BUG-04), error-message detail in workers — deferred.
- Extracting the state out of `MainWindow` into a testable class (larger refactor).
- Changing what is displayed on success.

#### Steps

##### Step 1: Central invalidation in `MainWindow`
Add a private `invalidateResults()` that sets `lastComparisonResults = null`
and notifies registered listeners. Add a listener registration following the
`setAuditPanel` precedent (e.g. `addResultsInvalidatedListener(Runnable)`).
Call `invalidateResults()` from `setLoadedCatalog` and `setLoadedApplications`
**whenever the value changes** (a no-op re-set to the same instance should not
wipe results; compare by reference). In `setLoadedApplications(null)` also null
`loadedAcesFile`, or have `ApplicationLoadPanel` do it on failure — one place,
not both.

**Verify**: Compile → exit 0.

##### Step 2: `ValidationPanel` resets itself
Register a listener in the `ValidationPanel` constructor that: clears
`tableModel`, nulls/clears `lastResults` and `lastByProductLine`, and calls
`switchState(ST_IDLE)`. It must run on the EDT (the setters are called from
`SwingWorker.done()`, already on the EDT; if you add any call from elsewhere,
wrap in `SwingUtilities.invokeLater`). Guard against the listener firing while
`ST_RUNNING` (an audit in flight): decide and document in a comment — the
simplest safe rule is that load panels already disable buttons while loading
(`window.setButtonsEnabled(false)`), so just confirm that and do nothing
special.

**Verify**: Compile → exit 0.

##### Step 3: Statistics and export follow
`StatisticsPanel.refresh()` must render its empty/"no results" state when
`getLastComparisonResults()` is null (read it; if it already does, no change).
The export handler already returns early when there are no results — confirm it
checks `lastByProductLine`/results emptiness (it did at the top of the handler,
before line 436) and that it reads the cleared state.

**Verify**: Compile → exit 0; Tests → `TODOS PASAN`.

##### Step 4: Manual smoke (record results)
Using small fixtures written to `$env:TEMP` (reuse the test writers), launch the
app and check:
1. Load catalog A + ACES → run audit → results table, Statistics tab populated.
2. Load a different ACES file → Validation panel returns to idle, Statistics
   tab empty, Export has nothing to export; run again → results appear.
3. Load a different catalog → same invalidation.
4. Load a *corrupt* ACES file (e.g. a renamed text file) → error dialog; the
   suggested export name no longer derives from the previous ACES file.

**Verify**: all four behave as described; report any that do not.

#### Test plan

No automated GUI tests exist (the Swing classes are not unit-tested). The unit
suite must stay green. If you can isolate the "should invalidate?" decision
(same instance vs different) into a tiny pure method, add a test for it in
`tests/`; otherwise manual smoke is the verification and you say so.
**Verify**: Tests → `TODOS PASAN`, count ≥ previous.

#### Done criteria

- [ ] Compile → exit 0; Tests → `TODOS PASAN`
- [ ] Manual smoke steps 1–4 performed and reported
- [ ] `lastComparisonResults` is nulled when catalog or applications change
- [ ] No files outside the in-scope list modified

#### STOP conditions

Stop if:
- Another component besides `ValidationPanel`/`StatisticsPanel` caches results
  (grep `getLastComparisonResults` / `setLastComparisonResults` callers; the
  plan expects only those two).
- Invalidation causes an audit in progress to lose its results (race) and the
  fix is not a one-liner.
- The panels' construction order in `Launcher` vs `MainWindow.main` means a
  listener can be registered too late — describe the ordering.

On stopping, write a **handback**: current state, desired outcome, lingering
questions. Descriptive, not prescriptive.

#### Maintenance notes

The "stale state" class of bug exists because shared state lives in a Swing
frame. Deferred cleanup: move the four state fields into a plain
`AuditSession` class that panels observe (makes this testable). A reviewer
should scrutinize the reference-equality check in the setters (reloading the
same file produces a *new* list, so it invalidates — that is intended).




### Plan 007: Remove production code that nothing calls

> **Executor instructions**: Follow this plan step by step. Run every
> verification command and confirm the expected result before moving on.
> If anything in "STOP conditions" occurs, stop and write a handback —
> do not improvise. When done, update this plan's status row in
> `plans/aces-hardening/README.md`. Do not `git commit`/`git push` unless the
> user asks; leave changes in the working tree.
>
> **Drift check (run first)** (PowerShell, repo root):
> `git diff --stat d185ef8 -- src/com/validador/aces/comparison src/com/validador/aces/reporting src/com/validador/aces/utils DebugSheets.java`
> If in-scope files changed since this plan was written, compare the
> "Current state" excerpts against the live code before proceeding; on a
> mismatch, treat it as a STOP condition.

#### Status

- **Effort**: S
- **Risk**: LOW
- **Depends on**: 004-comparator-single-path.md (004 edits `Comparator`; this plan must see its final shape), 001-reliable-test-gate.md
- **Planned at**: revision `d185ef8` (branch `fix/UI-UX`), 2026-10-09

#### Why this matters

About 700 lines of production classes have no caller in the app: they cost
reading time, drift from the real code, and `tasks.md` claims they are
"COMPLETADO / Verificado" features users can reach. Deleting them applies the
"deletion test": removing them concentrates no complexity anywhere else.
Removing them also stops contributors from extending the wrong report class.
(Everything stays recoverable from git history.)

#### Current state

Verified by grep over `src/` during planning (re-run before deleting — see
Step 1):

| File | Lines | Referenced by |
|---|---|---|
| `src/com/validador/aces/comparison/ComparisonCache.java` | 170 | only itself |
| `src/com/validador/aces/reporting/ReportFilter.java` | 198 | only itself (no test) |
| `src/com/validador/aces/reporting/ExcelExporter.java` | 195 | only itself; `ReportPrinter` mentions it in a comment |
| `src/com/validador/aces/reporting/ReportPrinter.java` | 166 | only itself and a comment in `ExcelExporter` (no test) |
| `src/com/validador/aces/utils/README.md` | 114 | package has **no** `.java` files; README documents `Logger`, `StringUtils`, … that do not exist |
| `DebugSheets.java` (repo root) | ~20 | nothing; default package; hardcodes `ACES/ACES Keep on Green 23.09.2026 - Copy.xlsx` |

**Keep (do not delete)**: `EnumValidator`, `RangeValidator`, `DateFormatValidator`
(`validation/`) — used only by tests today but they are the planned
extension point for value-level validation (a direction the owner has not
decided yet); `ReportGenerator` and `ExcelReportGenerator` (the live report
path, called from `ValidationPanel`); `Report`/`ReportSection` (used by the
generator); `ComplianceCalculator`/`ComplianceMetrics`/`ProductLineSummary`.

Conventions: nothing special; this is deletion. Tests live in
`src/com/validador/aces/tests/` and register in `TestRunner.java`.

#### Commands you will need

PowerShell, repo root.

| Purpose | Command | Expected on success |
|---|---|---|
| Compile | `$out="$env:TEMP\aces-out"; Remove-Item -Recurse -Force $out -ErrorAction SilentlyContinue; New-Item -ItemType Directory -Force $out \| Out-Null; javac --release 11 -encoding UTF-8 -cp "lib/*" -d $out (Get-ChildItem -Recurse src -Filter *.java).FullName` | exit 0 (clean output dir so no stale `.class` hides a missing reference) |
| Tests | `java "-Dfile.encoding=UTF-8" -cp "lib\*;$out" com.validador.aces.tests.TestRunner` | `TODOS PASAN`; same pass count as before |

#### Scope

**In scope** (delete only): the six files in the table above (and the now
empty `utils/` directory).

**Out of scope**:
- Any file in "Keep".
- Updating `tasks.md`, READMEs and other docs that mention these classes — Plan 009 does all doc updates (leave dangling doc references for now; note them).
- Wiring validators or caches instead of deleting (a product decision).

#### Steps

##### Step 1: Re-verify there are no callers
For each class name (`ComparisonCache`, `ReportFilter`, `ExcelExporter`,
`ReportPrinter`) `Grep` across `src/` (all `*.java`, including `tests/`),
excluding the file itself. Also `Grep` the root and `build.xml` for
`DebugSheets` and `utils`.

**Verify**: the only hits are the files themselves and comments. If any
`new X(`, `X.` static call, `import`, or test references exist → STOP.

##### Step 2: Record the baseline
Clean compile and run Tests; note the passed count N (95 + tests added by
earlier plans).

**Verify**: `TODOS PASAN`.

##### Step 3: Delete
Delete the six files listed (use `git rm` is **not** needed; plain deletion is
fine — do not commit). Remove the empty `utils` directory.

**Verify**: clean Compile → exit 0; Tests → `TODOS PASAN` with the same N.

#### Test plan

No new tests; the guard is "same count, still green, clean compile". Because
`ReportFilter` and `ReportPrinter` had no tests, no test removal occurs. If a
test *does* reference a deleted class, that is a STOP.

#### Done criteria

- [ ] Clean Compile → exit 0; Tests → `TODOS PASAN`, count == baseline N
- [ ] The six files no longer exist; `src/com/validador/aces/utils/` gone
- [ ] `git status --short` shows only those deletions (plus `plans/`)
- [ ] Final report lists docs that still mention deleted classes (input for Plan 009)

#### STOP conditions

Stop if:
- Any caller/test/reference to a to-be-deleted class exists.
- Plan 004 changed `Comparator` to use `ComparisonCache` (then the premise is false).
- `build.xml` or a script references `DebugSheets` or `utils`.

On stopping, write a **handback**: current state, desired outcome, lingering
questions. Descriptive, not prescriptive.

#### Maintenance notes

If the owner later wants an LRU result cache, a report filter, or a console /
single-application Excel export, recover the code from git history
(`git log --diff-filter=D -- <path>`) rather than keeping unreachable code
around. A reviewer should check that no reflection-based loading
(`Class.forName`) refers to these names (grep showed none).




### Plan 008: Have exactly one configuration source, and make its setting actually work

> **Executor instructions**: Follow this plan step by step. Run every
> verification command and confirm the expected result before moving on.
> If anything in "STOP conditions" occurs, stop and write a handback —
> do not improvise. When done, update this plan's status row in
> `plans/aces-hardening/README.md`. Do not `git commit`/`git push` unless the
> user asks; leave changes in the working tree.
>
> **Drift check (run first)** (PowerShell, repo root):
> `git diff --stat d185ef8 -- src/application.properties src/com/validador/aces/gui/ValidationPanel.java src/com/validador/aces/gui/ConfigDialog.java`
> If in-scope files changed since this plan was written, compare the
> "Current state" excerpts against the live code before proceeding; on a
> mismatch, treat it as a STOP condition.

#### Status

- **Effort**: S
- **Risk**: LOW
- **Depends on**: 006-invalidate-stale-results.md (both edit `ValidationPanel.java`)
- **Planned at**: revision `d185ef8` (branch `fix/UI-UX`), 2026-10-09

#### Why this matters

`src/application.properties` declares ~40 settings (validators, cache, theme,
audit file, max file size, API/DB placeholders…) and says "Este archivo se
carga automáticamente al iniciar la aplicación". **Nothing loads it.** The
real configuration is the Settings dialog, which stores two keys in
`~/.validador_aces_config.properties`; one of them (`maxTableRows`) is also
ignored because `ValidationPanel` hardcodes `10_000`. Users and admins who
edit either file see no effect, and settings such as `file.max-size-mb` and
`validation.active-validators=…range,enum,date-format` suggest protections
and features that do not exist. After this plan there is one real config
source and the one setting the UI exposes works.

#### Current state

- `src/application.properties` (181 lines): sections for validation, cache,
  report, GUI, audit, logging, files, export, DB/API (commented), advanced,
  app info. A grep for `application.properties` and `getResourceAsStream` in
  `src/**/*.java` finds **no reader**. `build.xml:71` would include
  `**/*.properties` from `bin/` into the jar, but `javac` does not copy
  resources, so the file is not even packaged.
- `src/com/validador/aces/gui/ConfigDialog.java`:
  - lines 48-56: `CONFIG_FILE = new File(user.home, ".validador_aces_config.properties")`,
    keys `maxTableRows` (default 10 000) and `defaultExportDir`.
  - lines 89-97: `public static int getMaxTableRows()` (**zero callers**) and
    `public static String getDefaultExportDir()` (used by `AuditPanel.java:174`).
  - the spinner is `new SpinnerNumberModel(maxRows, 1_000, 50_000, 1_000)`.
- `src/com/validador/aces/gui/ValidationPanel.java:63`:
  `private static final int MAX_TABLE_ROWS = 10_000;` used at lines ~373, 390,
  423, 425 (row cap for the results table and its "mostrando primeros N" label).
- Docs that mention `application.properties`: README.md (lines 29, 193), and
  many root `.md` files (Plan 009 rewrites/archives docs — do **not** edit docs
  here).

**Decision already taken**: keep the Settings-dialog file as the single source;
delete `src/application.properties`. (It is recoverable from git history if the
owner later wants a classpath-defaults file.)

#### Commands you will need

PowerShell, repo root.

| Purpose | Command | Expected on success |
|---|---|---|
| Compile | `$out="$env:TEMP\aces-out"; New-Item -ItemType Directory -Force $out \| Out-Null; javac --release 11 -encoding UTF-8 -cp "lib/*" -d $out (Get-ChildItem -Recurse src -Filter *.java).FullName` | exit 0 |
| Tests | `java "-Dfile.encoding=UTF-8" -cp "lib\*;$out" com.validador.aces.tests.TestRunner` | `TODOS PASAN`, exit 0 |
| No reader check | `Select-String -Path (Get-ChildItem -Recurse src -Filter *.java).FullName -Pattern 'application\.properties','getResourceAsStream'` | no matches |

#### Scope

**In scope**:
- `src/com/validador/aces/gui/ValidationPanel.java` (use the configured row cap)
- `src/application.properties` (delete)
- `src/com/validador/aces/gui/ConfigDialog.java` (only if needed: a Javadoc note that this is the single config source)

**Out of scope**:
- Implementing any other declared setting (theme, audit log persistence, size limit, validators) — those are product directions, not bugs.
- Documentation edits (Plan 009).
- Changing the dialog's UI.

#### Steps

##### Step 1: Re-verify nothing reads `application.properties`
Run the "No reader check" command, and `Grep` `build.xml`/`build.bat` for it.

**Verify**: no matches in Java sources; `build.xml:71` (`**/*.properties`) is a
generic include and is fine. If any code reads it → STOP.

##### Step 2: Make `maxTableRows` effective
Replace the `MAX_TABLE_ROWS` constant in `ValidationPanel` by a value read once
per results rendering from `ConfigDialog.getMaxTableRows()` (read at the start
of `populateUI`, store in a local `final int maxRows`, use it in all four
places, including the "mostrando primeros N" label). Do not read the file per
row. Keep the 10 000 default (already `DEFAULT_MAX_ROWS`).

**Verify**: Compile → exit 0; `Select-String` for `MAX_TABLE_ROWS` in
`ValidationPanel.java` → no matches (or only the Javadoc, updated).

##### Step 3: Delete the dead file
Delete `src/application.properties`.

**Verify**: Compile → exit 0; Tests → `TODOS PASAN`; the app starts
(`java -cp "lib\*;$out" com.validador.aces.Launcher` opens the window — it never
loaded the file).

##### Step 4: Manual smoke (record the result)
Launch the app, run an audit with a result set larger than the cap (use test
writers to produce, e.g., 3 000 applications with a low cap by setting
`maxTableRows` to 1 000 in the Settings dialog): the table shows 1 000 rows and
the label says "(mostrando primeros 1 000)". Restore the setting afterwards.

**Verify**: observed as described; note that the dialog spinner bounds are
1 000–50 000.

#### Test plan

No unit test (GUI code). If you extract the "cap rows" decision into a pure
function, add a test in `tests/`; otherwise the smoke check in Step 4 is the
verification and you say so. **Verify**: Tests → `TODOS PASAN`.

#### Done criteria

- [ ] Compile → exit 0; Tests → `TODOS PASAN`
- [ ] No code reads `application.properties`; the file is gone
- [ ] `ValidationPanel` honors `ConfigDialog.getMaxTableRows()` (smoke Step 4 reported)
- [ ] No files outside the in-scope list modified (docs untouched)

#### STOP conditions

Stop if:
- Any code path (including scripts or docs the build relies on) loads `application.properties`.
- Reading config on every `populateUI` is slow (it re-reads the user file each call; should be negligible) — report if measurable.
- The owner's intent for the declared-but-unimplemented settings is unclear and
  they might want the file kept as a roadmap — hand back; the deletion is the
  only irreversible-looking step (recoverable from git).

On stopping, write a **handback**: current state, desired outcome, lingering
questions. Descriptive, not prescriptive.

#### Maintenance notes

Future settings go through `ConfigDialog` (add a key + default + dialog field +
static getter). If a real defaults file is wanted later, load it explicitly at
startup from the classpath and add an `ant` step that copies resources into
`bin/`. Docs still describing `application.properties` are fixed in Plan 009.




### Plan 009: Make the documentation match the project (one README, one logic doc, history archived)

> **Executor instructions**: Follow this plan step by step. Run every
> verification command and confirm the expected result before moving on.
> If anything in "STOP conditions" occurs, stop and write a handback —
> do not improvise. When done, update this plan's status row in
> `plans/aces-hardening/README.md`. Do not `git commit`/`git push` unless the
> user asks; leave changes in the working tree. This plan changes only
> documentation; **do not edit any `.java` file.**
>
> **Drift check (run first)** (PowerShell, repo root):
> `git diff --stat d185ef8 -- '*.md' tasks.md`
> Expect changes from Plans 002 (adds `CLAUDE.md`, `lib/README.md`), 007 and
> 008 (deleted files). If other docs changed, re-read them before editing.

#### Status

- **Effort**: M
- **Risk**: LOW
- **Depends on**: 002-clone-buildable-and-claude-md.md, 007-remove-dead-code.md, 008-single-config-source.md
- **Planned at**: revision `d185ef8` (branch `fix/UI-UX`), 2026-10-09

#### Why this matters

The repo root has 13 overlapping Markdown files (README, START_HERE, INDEX,
QUICK_START, REFERENCE, SETUP_COMPLETE, ANT_SETUP, GENERATED_ARTIFACTS,
PROGRESS, PROJECT_STRUCTURE, IMPLEMENTATION_GUIDE, XLSX_ANALYSIS_REPORT,
XLSX_STRUCTURE_ANALYSIS) plus `tasks.md` and an untracked
`LOGICA_DEL_PROGRAMA.md` (the accurate description of the program's logic).
Several are wrong: `PROGRESS.md` says 22/54 tasks and "next: Reportes" though
reports, GUI and tests exist; `README.md` tells users to run `App.java`
(removed; the entry point is `com.validador.aces.Launcher`) with a classpath
that does not work on Windows; `tests/README.md` marks everything `[TODO]` and
cites JUnit; `tasks.md` claims classes are integrated that nothing calls. A
newcomer cannot tell what is true. After this plan the docs agree with the code.

#### Current state

(Facts from the audit; re-confirm each before editing.)

- `README.md`: structure tree lists `src/application.properties` (line ~29,
  and a section at ~193 describing it); says "Java 11 or higher" (line ~43);
  compile snippet `javac -cp lib/*:. ... src/**/*.java` (line ~73, invalid on
  Windows and plain sh); "Ejecuta `App.java`" (line ~87); lists testing and
  caching as future work (lines ~151-166) though tests exist (95) and
  `ComparisonCache` was removed in Plan 007.
- `PROJECT_STRUCTURE.md` lines ~16, 257, 312 list `src/App.java` as launcher.
- `SETUP_COMPLETE.md:5` and `ANT_SETUP.md:9` record JDK 25.0.4.1; build target is Java 11.
- `src/com/validador/aces/tests/README.md`: all tests `[TODO]`, cites JUnit 4/5 and `resources/test-data/`; reality: custom `TestRunner`, no JUnit, tests registered in `TestRunner.java`.
- `tasks.md`: line ~894 says "47/54"; only TASK-048/049/050 are unchecked (so 51/54). Marks `ComparisonCache`, `ExcelExporter`, `ReportFilter`, `ReportPrinter` as done/verified (deleted in Plan 007) and `FileDialogHelper` as used by `ValidationPanel` (only `AuditPanel` uses it), `ConfigDialog.getMaxTableRows` as readable everywhere (wired in Plan 008).
- `LOGICA_DEL_PROGRAMA.md` (untracked): accurate and Spanish; sections 4.3 and 6 mention validators "no conectados" and `application.properties` (now deleted) and `ComparisonCache` (deleted).
- Module READMEs under `src/com/validador/aces/*/README.md` (comparison, gui, models, parsers, reporting, validation) — read before declaring them stale; some may reference deleted classes.
- No `.md` is referenced by `build.xml`/`build.bat` (grep to confirm in Step 1).
- Archive location: **`archive/`** at repo root. Do **not** use `docs/` — it is
  gitignored and `ant clean` deletes it.

#### Commands you will need

| Purpose | Command | Expected on success |
|---|---|---|
| Find stale mentions | `Select-String -Path (Get-ChildItem -Recurse -Filter *.md -Exclude plans -File).FullName -Pattern 'App\.java','application\.properties','ComparisonCache','ExcelExporter','ReportPrinter','ReportFilter','JUnit','\[TODO\]'` | after the plan: hits only under `archive/` |
| Compile sanity (no Java edits expected) | `git status --short -- '*.java'` | no `.java` changes from this plan |

#### Scope

**In scope**:
- `README.md` (rewrite to be correct and short), `tasks.md` (status/count fixes), `src/com/validador/aces/tests/README.md`, the module READMEs that mention deleted/nonexistent classes
- `LOGICA_DEL_PROGRAMA.md` (fix sections 4.3/6; it is untracked — leave it untracked unless the user says to add it)
- Move to `archive/` (with `git mv` for tracked files): `START_HERE.md`, `INDEX.md`, `QUICK_START.md`, `REFERENCE.md`, `SETUP_COMPLETE.md`, `GENERATED_ARTIFACTS.md`, `PROGRESS.md`, `PROJECT_STRUCTURE.md`, `IMPLEMENTATION_GUIDE.md`, `ANT_SETUP.md`
- Keep at root: `README.md`, `CLAUDE.md` (Plan 002), `LOGICA_DEL_PROGRAMA.md`, `tasks.md`, and `EXCEL_FORMAT_GUIDE.md` if Step 1 finds it accurate for the real input formats
- `XLSX_ANALYSIS_REPORT.md` and `XLSX_STRUCTURE_ANALYSIS.md`: move to `archive/` and link them from README as "análisis histórico de los archivos de entrada"

**Out of scope**:
- Deleting any documentation outright (archive, don't delete).
- Any `.java` or build file.
- `.kiro/specs/*` (design/requirements history; leave).

#### Steps

##### Step 1: Inventory and truth-check
For each root `.md` and each module README, read it and tag: KEEP-FIX,
ARCHIVE, or OK. Run the "Find stale mentions" command to build the list of
lines to fix. Confirm no build script references a `.md`.

**Verify**: you have a table (put it in your final report) of file → decision →
reason. Anything ambiguous → STOP condition below.

##### Step 2: Rewrite `README.md`
Keep it ≤ ~120 lines, Spanish: what the tool does (point to
`LOGICA_DEL_PROGRAMA.md` for details); requirements (JDK 11+; Ant optional);
**how to build and test** — copy the exact verified commands from `CLAUDE.md`
(PowerShell compile/test, Ant equivalents); how to run (`com.validador.aces.Launcher`,
or `java -jar dist/validador-aces.jar` after `ant jar`); that `lib/` jars come
from the repo (see `lib/README.md`); that tests needing real data are skipped
without `catalogoDb/`/`ACES/`; configuration = the Settings dialog
(`~/.validador_aces_config.properties`); project layout (actual packages); link
to `archive/` for history.

**Verify**: the commands in README run as written (run them: compile, tests,
Launcher starts).

##### Step 3: Fix the logic doc and the tests README
`LOGICA_DEL_PROGRAMA.md`: update the paragraph on unwired validators/cache
(cache removed; validators exist for tests/extension) and section 6
(configuration). `tests/README.md`: describe the real runner, how to add a test
(public static `testXxx()` in a `*Test` class + register in `TestRunner`), the
skip behavior, and delete the `[TODO]`/JUnit content.

**Verify**: the stale-mentions command shows no hits for these two files.

##### Step 4: Fix `tasks.md` and module READMEs
`tasks.md`: correct the totals (recount unchecked tasks), mark removed
classes as "implementado y retirado (Plan 007, sin integrar)", and fix the
`FileDialogHelper`/`ConfigDialog` claims. Module READMEs: remove references to
deleted classes (`ComparisonCache`, `ReportFilter`, `ExcelExporter`,
`ReportPrinter`, the `utils` package).

**Verify**: stale-mentions command → hits only under `archive/` and `plans/`.

##### Step 5: Archive the rest
Create `archive/` and move the files marked ARCHIVE (use `git mv` for tracked
files so history follows). Add a 5-line `archive/README.md` saying these are
historical planning/setup notes, possibly outdated.

**Verify**: `git status --short` shows renames (R) into `archive/`, no deletions
of documentation; `Get-ChildItem *.md` at root lists only the KEEP set.

#### Test plan

Docs only. Verification is: every command written in README/CLAUDE.md was
executed once and worked; stale-mention search is clean outside `archive/` and
`plans/`; no `.java` changes.

#### Done criteria

- [ ] Stale-mention search → hits only in `archive/` and `plans/`
- [ ] README commands executed successfully (compile, tests, launcher starts)
- [ ] Root contains only the KEEP set of `.md` files; archived files moved (not deleted)
- [ ] `git status --short -- '*.java'` → no changes from this plan
- [ ] `tasks.md` totals match a recount of checked/unchecked boxes

#### STOP conditions

Stop if:
- A root document turns out to be the only record of a requirement or decision not found elsewhere (e.g. `.kiro/specs`) — hand back before archiving it.
- README facts you need are unverifiable (a command doesn't run) — report instead of documenting a guess.
- The owner might want the many onboarding files kept for non-technical users (hand back with the inventory table).

On stopping, write a **handback**: current state, desired outcome, lingering
questions. Descriptive, not prescriptive.

#### Maintenance notes

New decisions should go in `CLAUDE.md` (conventions/commands) or a short ADR
under `docs-adr/` (not `docs/`, which `ant clean` deletes and `.gitignore`
ignores). A reviewer should skim `archive/` moves for accidental content
changes (renames only). Deferred: consolidating module READMEs into Javadoc,
publishing the logic doc under README.



## Parte 2. Bloque H2: segunda ronda de correcciones (`plans/aces-hardening-2/`)

> **Estado**: completado. 10 de 10 tareas en DONE. Documento histórico, salvo la prueba manual pendiente que describe el registro de reconciliación del README.
>
> **Nota de vigencia**: los planes de tarea (001 a 010) se escribieron al planificar. Los resultados reales están en el registro de reconciliación del README de esta parte. La línea base al empezar era 120 y al cerrar, 187. El memo de datos reales es el anexo final de la parte.


### Hardening 2 (correcciones de la revisión de 2026-12-01)

Objetivo: que los números de la auditoría sean confiables y que el flujo sea
"cargar el catálogo una vez e ir cambiando de ACES". Corrige seis fallas que dan
resultados equivocados o bloquean la carga, recuerda el catálogo entre sesiones,
pide confirmación al cambiar de archivo y marca aparte los valores sospechosos
(errores de Excel, solo símbolos, solo espacios invisibles) sin tocar el
compliance. Planificado sobre la revisión `7612590` (rama `fix/gui-and-parsers`),
2026-12-01, a partir de una revisión del código hecha en la conversación.

Ejecuta en el orden de abajo salvo que las dependencias indiquen otra cosa.
Cada ejecutor: lee el plan completo antes de empezar, respeta sus condiciones de
PARADA y actualiza su fila al terminar. No hagas commit ni push salvo que el
usuario lo pida.

Comandos comunes (PowerShell, raíz del repo; línea base al planificar **120 tests**, al
cerrar **187**):

```
$out="$env:TEMP\aces-out"; New-Item -ItemType Directory -Force $out | Out-Null
javac --release 11 -encoding UTF-8 -cp "lib/*" -d $out (Get-ChildItem -Recurse src -Filter *.java).FullName
java "-Dfile.encoding=UTF-8" -cp "lib\*;$out" com.validador.aces.tests.TestRunner
# App con configuración aislada (nunca la real)
java "-Duser.home=$env:TEMP\aces-home" -cp "lib\*;$out" com.validador.aces.Launcher
```

#### Decisiones del usuario

- Alcance: primero los puntos 1–6 de la revisión, antes de M1a y del resto de `mejora.md`.
- Errores de Excel: advertencia aparte, sin cambiar el compliance; solo en atributos Required de la línea.
- Marcar igual (advertencia, sin tocar el compliance) las celdas con únicamente caracteres especiales o únicamente espacios.
- Catálogo: se carga una sola vez y se guarda la ruta, que se usa hasta que el archivo no se encuentre en esa ruta. Cambiarlo en la sesión sigue siendo posible, con confirmación si hay un ACES cargado.
- Cambio de ACES: dar la opción de cargar el archivo nuevo o seguir trabajando con el actual.
- Verificar con los tres archivos reales (copias en `%TEMP%`), incluido Radec.

#### Requisitos

- **R1. Alcance**: correcciones 1–6 de la revisión.
- **R2. Catálogo recordado**: tras la primera carga correcta se guardan ruta y hoja en `~/.validador_aces_config.properties`. Al abrir, la app lo carga sola en segundo plano y abre la pantalla del ACES. Si el archivo no está en la ruta o no se puede leer, avisa y se carga a mano. La ruta guardada solo se reemplaza con otra carga correcta; no se borra si falla.
- **R3. Cambiar de catálogo** en la sesión: permitido; si hay un ACES cargado, pide confirmación ("Cambiar de catálogo" / "Seguir con el actual") y, si se confirma, descarta el ACES y los resultados.
- **R4. Cambiar de ACES**: si hay uno cargado y se elige otro archivo (o el mismo), la app pregunta "Cargar el archivo nuevo" / "Seguir con el actual" (por defecto, seguir; cerrar el diálogo = seguir). Cargar el nuevo descarta en ese momento aplicaciones, resultados y estadísticas del anterior; el Historial se conserva. "Nueva auditoría" lleva a la pantalla del ACES.
- **R5. Orden y concurrencia**: "Cargar ACES" desactivado sin catálogo; una sola operación larga a la vez (carga de catálogo, carga de ACES, auditoría, exportación).
- **R6. Valores sospechosos** en atributos Required de la línea: errores de Excel, solo símbolos y solo espacios invisibles. Cuentan como presentes (el compliance no cambia) y generan una advertencia aparte, visible en la tabla, en una sección del reporte y en el resumen. Las celdas con solo espacios ASCII siguen contando como faltantes. `N/A`, `TBD` y demás textos con letras no se marcan.
- **R7. Lectura tolerante**: el catálogo acepta celdas de texto, número o fórmula; si una fila no se puede leer, el mensaje dice cuál (también en el ACES).
- **R8. Estadísticas y métricas**: agrupar por la línea resuelta del catálogo; métricas comunes para pantalla y reporte; tarjeta "Sin requeridos (N/A)"; "Con errores" pasa a "Con faltantes".
- **R9. Verificación y registro**: verificar con los tres archivos reales (copias); sin commits.

#### Orden de ejecución y estado

| Plan | Título | Esfuerzo | Depende de | Estado |
|------|--------|----------|------------|--------|
| 001 | Registrar el trabajo y medir los datos reales | S | — | DONE |
| 002 | Sesión de auditoría y una operación a la vez | M | 001 | DONE |
| 003 | Confirmar el cambio de ACES o de catálogo | S | 002 | DONE |
| 004 | Catálogo recordado entre sesiones | M | 002, 003 | DONE |
| 005 | Catálogo tolerante a tipos de celda | S | 001 | DONE |
| 006 | Línea resuelta en cada resultado y agrupación común | S–M | 001 | DONE |
| 007 | Métricas comunes y tarjeta N/A | S | 006 | DONE |
| 008 | Valores sospechosos en el motor de validación | M | 007 | DONE |
| 009 | Valores sospechosos en la tabla y en el reporte | M | 008 | DONE |
| 010 | Verificación con datos reales, documentación y cierre | M | 001–009 | DONE |

Valores de estado: TODO | IN PROGRESS | DONE | BLOCKED (motivo) | SUPERSEDED (puntero)

#### Notas de dependencia

- **001 → todo**: la línea base (CRC por aplicación, conteos, tiempos) de `%TEMP%\aces-data\baseline.txt` es la referencia de 008 y 010.
- **002 → 003 → 004**: los tres tocan `MainWindow`, `CatalogLoadPanel` y `ApplicationLoadPanel`; 003 y 004 usan `AuditSession`.
- **006 → 007 → 008 → 009**: 007 calcula las métricas sobre la agrupación de 006; 008 añade conteos a `BatchSummary`; 009 muestra en tabla y reporte las advertencias de 008.
- **Planes M1a** (`plans/mejoras-producto/001` y `002`): citan líneas que este esfuerzo cambia; deben re-verificarlas antes de ejecutarse.

#### Registro de reconciliación

Más reciente primero; pocas líneas por entrada.

- **2026-12-01**: 010 cerrado; **esfuerzo terminado** (sin commits). Suite 120 → 187, todas
  pasan; `ant test` BUILD SUCCESSFUL. Perfil final contra la línea base de 001 (copias en
  `%TEMP%\aces-data\`; originales con el mismo SHA-256):

  | Hoja | Aplicaciones | CRC distintos | Grupos antes → ahora | Advertencias nuevas | `compareAll` (ms, mín.) |
  |---|---:|---:|---:|---:|---:|
  | Keep `Applications` | 81 886 | 0 | 27 → 27 | 0 | 69 → 71 |
  | Radec `ACES` | 878 575 | 0 | 191 → 174 | 29 (`-`) | 252 → 249 |
  | Radec `Errores` | 8 127 | 0 | 31 → 31 | 0 | 37 → 32 |
  | Radec `Manijauto` | 447 097 | 0 | 64 → 57 | 2 (`-`) | 124 → 126 |

  En la misma sesión (10 corridas) el código nuevo tarda ×1,1–1,2 lo de HEAD. Radec
  (P3): las muestras de 001 (filas 640 628–640 632 de `ACES` y 316 515–316 519 de
  `Manijauto`) tienen la columna P (`TransmissionControlType`) vacía y el catálogo la marca
  Required en `Manual Transmission Shift Knob`: faltantes reales; ninguna fila de esa línea
  la llena en ninguna hoja. Docs al día: `LOGICA_DEL_PROGRAMA.md`, `README.md` (uso,
  configuración, licencia), `CLAUDE.md`, README de `gui`, `comparison`, `validation`,
  `parsers`, `reporting`, `models` y `tests`, `mejora.md` (P2 y P3 resueltos, M5-7 en
  parte) y `plans/mejoras-producto/README.md`. Sin verificar: clics reales de una persona
  (los arneses de `%TEMP%\aces-gui\` manejan la GUI real pero no la miran), el aspecto en
  HiDPI y el paquete: `installer/` es anterior a estos cambios (rehacer con
  `ant package-portable` o `ant package-installer`). La Javadoc con `-Xdoclint:all` da un
  error previo a este esfuerzo (`MainWindow.java:64`, tabla sin título).

  **Prueba manual pendiente (P1 ampliada)**, con la app empaquetada o `ant run`:
  1. Cargar el catálogo, cerrar y abrir: se carga solo y aparece la pantalla del ACES.
  2. Mover o renombrar el catálogo y abrir: aviso "No se encontró el catálogo guardado…"
     y pantalla del catálogo; "Cargar ACES" desactivado hasta cargar uno.
  3. Con un ACES auditado, elegir otro archivo: "Seguir con el actual" no cambia nada;
     "Cargar el archivo nuevo" deja Resultados y Estadísticas vacíos y el Historial igual.
     Elegir el mismo archivo ofrece "Volver a cargarlo"; con Radec, cambiar de hoja y
     pulsar "Cargar ACES" ofrece "Cargar la otra hoja".
  4. Con un ACES cargado, elegir otro catálogo: pregunta "Cambiar de catálogo" / "Seguir
     con el actual".
  5. Doble clic rápido en "Ejecutar auditoría": una sola entrada en el Historial.
  6. Radec `ACES`: las tarjetas suman el total (61 165 + 95 + 5 252 + 812 063 = 878 575);
     Estadísticas muestra 174 líneas con el nombre del catálogo; la tabla tiene 29 filas
     "Solo símbolos (-)".
  7. Exportar: el reporte trae "Valores Sospechosos en Atributos Requeridos"; elegir el
     ACES cargado se rechaza y elegir un reporte existente pide confirmación (Cancelar lo
     deja intacto).
  8. Guardar la Configuración y reabrir: el catálogo se sigue cargando solo.

- **2026-12-01**: 009 cerrado. `gui/ResultTableRows` (sin Swing) arma las filas:
  faltantes, valores sospechosos ("Error de Excel (#N/A)", "Solo símbolos (-)", "Solo
  espacios invisibles", en `CHELSEA_GEM`) y sin clasificar, con el tope de la
  Configuración y conteos del lote completo; la columna pasa a "Atributo" y el título
  desglosa "N registros: X faltantes · Y valores sospechosos · Z sin clasificar". El
  reporte tiene la sección "Valores Sospechosos en Atributos Requeridos" tras la de
  faltantes (5 secciones). 8 pruebas nuevas, una de ellas abre el `.xlsx` escrito (suite
  187). Arnés de GUI con exportación real (`ArnesTask9.java`): todo OK; contra HEAD fallan
  6. Desviación menor: el título ahora da el total real aunque se recorte la tabla (antes
  mostraba el número de filas visibles). Siguiente: 010.

- **2026-12-01**: 008 cerrado. `ValueQuality` clasifica (error de Excel, solo símbolos,
  solo espacios invisibles) y `AttributeValidator` añade una `WARNING`
  (`EXCEL_ERROR_VALUE` / `SYMBOLS_ONLY_VALUE` / `INVISIBLE_SPACES_VALUE`, valor en
  `invalidValue`) por cada requerido presente y sospechoso; `BatchSummary` los cuenta,
  el resumen del reporte suma dos filas y el Historial dice "Valores sospechosos: N".
  17 pruebas nuevas, entre ellas una ida y vuelta con una celda de error real (`t="e"`)
  y un BUSCARV con resultado `#N/A` (suite 179). Datos reales: CRC por aplicación igual
  a 001 en las cuatro hojas; advertencias nuevas = lo medido (29 + 2 `-` en
  EngineLiters); `compareAll` ×1,1–1,2 frente a HEAD en la misma sesión (mínimo de 10:
  Radec `ACES` 195–199 → 217–231 ms; Keep 53–57 → 59–60 ms). Arnés de GUI
  (`ArnesTask8.java`): Historial "Valores sospechosos: 3", compliance 100 % y conteos en
  el reporte; contra HEAD fallan 3. Desviación: un código de error rodeado de espacios
  invisibles también cuenta como error de Excel (el plan decía "sin espacios en los
  extremos"; no hay ninguno en los datos reales). Siguiente: 009.

- **2026-12-01**: 007 cerrado. `BatchSummary.of(...)` calcula las métricas del lote
  con las definiciones del reporte; lo usan el resumen del reporte y las tarjetas
  (ahora 6: se añade "Sin requeridos (N/A)" y "Con errores" pasa a "Con faltantes";
  cada etiqueta lleva su texto completo en el tooltip por si se corta). 5 pruebas
  nuevas (suite 162). Arnés de GUI con exportación real (`ArnesTask7.java`): las
  tarjetas suman el total y coinciden fila a fila con el resumen del `.xlsx`; contra
  HEAD fallan 3 (sin tarjeta N/A, las tarjetas suman 4 de 5). Siguiente: 008.

- **2026-12-01**: 006 cerrado. `ComparisonResult` guarda `productName` y
  `productLineName` (los llena `Comparator.buildResult`); `ResultGrouping.byProductLine`
  agrupa por la línea resuelta (sin clasificar: por `Product` normalizado con la primera
  grafía). La usan `ValidationPanel` (también para las filas de la tabla, que ya no leen
  la lista de aplicaciones) y `EndToEndTest`; `ComplianceCalculator.calculate` toma la
  línea resuelta. 8 pruebas nuevas (suite 157). Datos reales: grupos 27 / 174 / 31 / 57
  = los medidos sin distinguir mayúsculas en 001 (antes 27 / 191 / 31 / 64); CRC por
  aplicación sin cambios en las cuatro hojas y catálogo igual (38 265 líneas, 12 984
  `Required`). Siguiente: 007.

- **2026-12-01**: 005 cerrado. `ExcelCatalogParser` lee encabezados, nombre,
  categoría, subcategoría y requisitos con el texto de la celda sea cual sea su tipo
  (helper nuevo `parsers/ExcelRows`); una fórmula sin valor calculado avisa y cuenta
  como Not Required. En ambos parsers, un error inesperado dice la fila ("No se pudo
  procesar la fila N…") o, si la hoja deja de poder leerse, "…después de la fila N"
  (la fila que falla aún no se leyó, así que no se conoce su número). 4 pruebas nuevas,
  vistas fallar antes con el "Error inesperado al procesar el catálogo Excel" del punto
  4 (suite 149). Arnés de GUI (`ArnesTask5.java`): el catálogo con números y una
  fórmula carga y muestra el aviso; en HEAD, diálogo "Error de carga". Siguiente: 006.

- **2026-12-01**: 004 cerrado. `AppConfig` (sin Swing) lee y guarda la configuración
  sin borrar claves ajenas; `ConfigDialog` la usa; `MainWindow.createAndShow()` es el
  único punto de armado (Launcher y `main`) y, tras mostrar la ventana, carga el
  catálogo guardado en segundo plano. 7 pruebas nuevas (suite 145). Arnés con la app
  real en JVM separadas y `user.home` temporal (`%TEMP%\aces-gui\ArnesTask4.java`, 5
  fases, 20 comprobaciones, con el catálogo real en una ruta con acentos y espacios):
  todo OK. Contra HEAD fallan 7 (no guarda la ruta, no carga nada al abrir y guardar
  la Configuración borra una ruta escrita a mano). Desviaciones: `maxTableRows` fuera
  de 1 000–50 000 también vale 10 000 (antes, un valor así hacía fallar el diálogo de
  Configuración al abrirlo); el botón "Comenzar" de la bienvenida pasa a "Continuar:
  cargar ACES" cuando ya hay catálogo; si el catálogo guardado no se puede leer, la
  pantalla del catálogo queda con la ruta y sus hojas para reintentar. Siguiente: 005.

- **2026-12-01**: 003 cerrado. Diálogos "Cambiar de archivo ACES" (cargar el nuevo /
  volver a cargarlo / cargar la otra hoja vs. seguir con el actual) y "Cambiar de
  catálogo"; "Nueva auditoría" lleva a la pantalla del ACES. 2 pruebas nuevas de
  `discardAces` (suite 138). Desviación: además de al elegir archivo, también se
  pregunta al volver a pulsar "Cargar ACES" o "Cargar catálogo" con un ACES cargado
  (si no, esos clics reemplazaban el ACES sin preguntar); al recargar así se
  conserva la selección (archivo y hoja). Arnés con robot de diálogos
  (`%TEMP%\aces-gui\ArnesTask3.java`, 23 comprobaciones): todo OK; contra HEAD
  fallan 14. Siguiente: 004.

- **2026-12-01**: 002 cerrado. `AuditSession` (sin Swing) guarda catálogo, ACES,
  resultados y la operación en curso; `MainWindow` delega en ella y recalcula los
  botones en el mismo evento. 16 pruebas nuevas (suite 120 → 136). Arnés de GUI
  fuera del repo (`%TEMP%\aces-gui\ArnesTask2.java`, 10 comprobaciones): todo OK
  con el código nuevo; contra HEAD fallan 7 (doble auditoría con 2 entradas de
  Historial y filas duplicadas, "Ejecutar" activo durante una carga, el ACES no se
  descarta al cambiar de catálogo y AttrX sale faltante en 3 de 3 filas: punto 1
  reproducido). Desviaciones menores: una carga fallida de catálogo o ACES oculta
  su tarjeta de "cargado correctamente" (quedaba visible y engañaba); si los
  archivos cambiaran durante una carga o auditoría (no debería pasar), el resultado
  se descarta. Siguiente: 003.

- **2026-12-01**: 001 cerrado. Datos medidos con HEAD sobre copias (memo).
  Radec (160 MB, primera ejecución) se lee sin errores: hojas `ACES` (878 575 apps),
  `Errores` (8 127) y `Manijauto` (447 097); 95 + 68 faltantes, todos
  `TransmissionControlType` de `Manual Transmission Shift Knob`. Desviación: se
  perfilaron las tres hojas de Radec (el plan decía "por cada ACES"). Hallazgos que
  confirman el alcance: N/A = 92 % de Radec `ACES` y no sale en las tarjetas; 191
  grupos de `Product` donde hay 174; R6 marcará 31 celdas `-` (EngineLiters); no hay
  errores de Excel ni espacios invisibles reales; el catálogo real es todo texto.
  `compareAll` varía ×2 entre corridas: PARADA por tiempo se medirá HEAD vs nuevo
  en la misma sesión. Suite: 120/120. Siguiente: 002.
- **2026-12-01**: esfuerzo planificado y aprobado por el usuario. Siguiente: 001.

#### Considerado y descartado

- Leer siempre todas las columnas del ACES para no depender del catálogo: más memoria; con el catálogo primero y el descarte del ACES al cambiarlo basta.
- Contar los valores sospechosos como faltantes: el usuario pidió no cambiar el compliance.

#### Diferido

Resto de la revisión de 2026-12-01 (numeración de la conversación):

- (7) Posible doble escalado en HiDPI (`MainWindow.S` más el escalado propio de Java 9+) y alto mínimo que no cabe a 150 %.
- (8) Ventana sin minimizar/maximizar ni redimensionar por los bordes.
- (9) Tablas sin ordenar ni filtrar (`RowSorter`).
- (10) Reporte en una sola hoja y todos los valores como texto.
- (11) "Directorio de exportación por defecto" no afecta al reporte principal.
- (12) Contraste bajo (≈2,4:1 en botones naranjas, rojo ≈4,0:1) y sin atajos de teclado.
- (13) Sin registro de errores a archivo.
- (14) Runtime de jpackage con ~55 módulos (`jdeps`, `--add-modules`, `--strip-debug`).
- (15) Tests dentro del JAR de producción; Ant con `source`/`target` en vez de `release`.
- (18) Req 6 y 7 de `.kiro/specs/validador-atributos-aces/requirements.md` sin cumplir ni descartar.
- (19) `equals`/`hashCode` de `Application` por nombre; ~1,6 M de objetos `Attribute`; `readSheetNames` duplicado.
- M5-6 de `mejora.md`: carrera entre dos selecciones rápidas de archivo (lectura de hojas).
- El punto 16 (licencia "sin verificar" en `README.md`) se resuelve en 010.




### Plan 001: Registrar el trabajo y medir los datos reales

> **Instrucciones para el ejecutor**: sigue el plan paso a paso, respeta las
> condiciones de PARADA del índice y actualiza su fila al terminar.
> No hagas commit ni push. Datos reales: solo copias en `%TEMP%\aces-data\`.

#### Estado

- **Esfuerzo**: S · **Riesgo**: BAJO (sin código de producto) · **Depende de**: —
- **Planificado en**: `7612590` (rama `fix/gui-and-parsers`), 2026-12-01

#### Objetivo

Dejar el plan en el repo y medir, sin cambiar código de producto, cómo se
comportan hoy los tres archivos reales. La línea base sirve a 008 y 010.

#### Cómo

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
- Guardar los conteos en `memo-perfil-datos.md` (sin
  volcar datos del negocio) y la línea base en `%TEMP%\aces-data\baseline.txt`.

#### Pruebas

No aplica. La suite sigue en 120.

#### Demo

El memo muestra, por archivo, las métricas actuales, cuántos valores
sospechosos y variantes de nombre hay, las celdas no texto del catálogo y el
primer resultado de Radec.




### Plan 002: Sesión de auditoría y una operación a la vez

> **Instrucciones para el ejecutor**: sigue el plan paso a paso, respeta las
> condiciones de PARADA del índice y actualiza su fila al terminar.
> No hagas commit ni push.

#### Estado

- **Esfuerzo**: M · **Riesgo**: MEDIO (GUI sin pruebas automáticas) · **Depende de**: 001
- **Planificado en**: `7612590` (rama `fix/gui-and-parsers`), 2026-12-01

#### Objetivo

Corregir los puntos 1 y 2 de la revisión y R5: el ACES nunca queda filtrado por
otro catálogo y no pueden correr dos operaciones largas a la vez.

#### Cómo

- Nuevo `gui/AuditSession`, sin imports de Swing ni AWT, documentado como "solo
  en el EDT". Estado: catálogo (con archivo y hoja), aplicaciones (con archivo
  ACES), resultados por línea y operación en curso. Métodos:
  `tryBeginOperation()`/`endOperation()`, `setCatalog(Catalog, File, String)`,
  `setAces(List<Application>, File)`, `discardAces()`,
  `setResults`/`getResults`/`invalidateResults()`, `hasCatalog()`, `hasAces()`,
  `canLoadAces()`, `canRun()`. Cambiar de catálogo (incluido a `null`) descarta
  el ACES y los resultados; reasignar la misma instancia no descarta nada.
  Oyentes síncronos: cambio de estado, resultados invalidados, ACES descartado.
- `MainWindow` crea la sesión, sus getters delegan en ella y recalcula los
  botones en el mismo evento (sin `invokeLater`): "Cargar catálogo" y "Salir"
  sin operación; "Cargar ACES" además con catálogo (tooltip "Cargue primero el
  catálogo"); "Ejecutar auditoría" si `canRun()`. Se eliminan
  `setButtonsEnabled`/`setRunEnabled`.
- Cada operación larga (carga de catálogo, carga de ACES, auditoría,
  exportación) empieza con `tryBeginOperation()` y termina con `endOperation()`
  en el `finally` de `done()`. Leer nombres de hoja no es operación larga.
- `ApplicationLoadPanel` toma el catálogo en el EDT antes del worker y se niega
  a cargar sin catálogo; al descartarse el ACES limpia su tarjeta, el archivo y
  el selector de hoja.
- `ValidationPanel.populateUI` vacía la tabla al empezar; Exportar y Nueva
  auditoría se desactivan durante una operación.

#### Pruebas

`AuditSessionTest` (registrada en `TestRunner`): estado inicial; con catálogo →
`canLoadAces`; con ACES → `canRun`; otro catálogo o `null` descarta ACES y
resultados y avisa una vez a cada oyente; misma instancia no descarta; otro ACES
invalida resultados y conserva el catálogo; segundo `tryBeginOperation` → false;
`canRun`/`canLoadAces` false durante una operación; `endOperation` las restaura.

#### Demo

Sin catálogo, "Cargar ACES" desactivado; doble clic en "Ejecutar" → una sola
auditoría; durante una carga, "Ejecutar" desactivado. Arnés temporal fuera del
repo con `MainWindow` y paneles sin mostrar, más control negativo contra HEAD.




### Plan 003: Confirmar el cambio de ACES o de catálogo

> **Instrucciones para el ejecutor**: sigue el plan paso a paso, respeta las
> condiciones de PARADA del índice y actualiza su fila al terminar.
> No hagas commit ni push.

#### Estado

- **Esfuerzo**: S · **Riesgo**: BAJO · **Depende de**: 002
- **Planificado en**: `7612590` (rama `fix/gui-and-parsers`), 2026-12-01

#### Objetivo

R3 y R4: el usuario decide si carga el archivo nuevo o sigue con el actual; si
carga el nuevo, no queda nada del anterior.

#### Cómo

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

#### Pruebas

En `AuditSessionTest`: `discardAces()` conserva el catálogo, deja ACES (y su
archivo) y resultados en `null` y avisa a los oyentes; `hasAces()` false tras
descartarlo. Los diálogos se prueban a mano (lista de 010).

#### Demo

Con un ACES auditado, elegir otro archivo muestra el diálogo; "Seguir con el
actual" deja todo igual; "Cargar el archivo nuevo" deja Resultados y
Estadísticas vacíos, conserva el Historial y carga el nuevo.




### Plan 004: Catálogo recordado entre sesiones

> **Instrucciones para el ejecutor**: sigue el plan paso a paso, respeta las
> condiciones de PARADA del índice y actualiza su fila al terminar.
> No hagas commit ni push. Nunca toques el `~/.validador_aces_config.properties`
> real: ejecuta la app con `-Duser.home=<carpeta temporal>`.

#### Estado

- **Esfuerzo**: M · **Riesgo**: MEDIO (arranque de la app) · **Depende de**: 002, 003
- **Planificado en**: `7612590` (rama `fix/gui-and-parsers`), 2026-12-01

#### Objetivo

R2: el catálogo se carga una vez y la app lo vuelve a cargar sola al abrir
mientras el archivo siga en su ruta.

#### Cómo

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

#### Pruebas

`AppConfigTest` (registrada) con carpeta temporal: sin archivo → valores por
defecto; guardar catálogo y luego configuración general conserva ambos (y al
revés); ruta con acentos y espacios ida y vuelta; `maxTableRows` inválido → 10 000.

#### Demo

Con `-Duser.home` temporal: cargar el catálogo, cerrar y abrir → se carga solo y
aparece la pantalla del ACES; renombrar la copia → aviso y carga manual; guardar
la Configuración no borra la ruta.




### Plan 005: Catálogo tolerante a tipos de celda

> **Instrucciones para el ejecutor**: sigue el plan paso a paso, respeta las
> condiciones de PARADA del índice y actualiza su fila al terminar.
> No hagas commit ni push.

#### Estado

- **Esfuerzo**: S · **Riesgo**: BAJO · **Depende de**: 001
- **Planificado en**: `7612590` (rama `fix/gui-and-parsers`), 2026-12-01

#### Objetivo

Punto 4 de la revisión y R7: una celda numérica o con fórmula ya no hace fallar
la carga del catálogo y los errores inesperados dicen la fila.

#### Cómo

- En `ExcelCatalogParser`, reemplazar `getCellAsString` (lanza excepción si la
  celda no es de texto) por una lectura con `getCellText` en encabezados,
  nombre, categoría, subcategoría y requisitos. Mismo resultado para celdas de
  texto.
- Una celda de fórmula sin valor calculado genera un aviso y se trata como Not
  Required, igual que una vacía.
- En ambos parsers, una excepción inesperada al procesar una fila se convierte
  en `ParseException` con "fila N" (`Row.getRowNum()`, base 1).
- No extraer `columnLetter` (lo hará M1a).

#### Pruebas

Primero, y deben fallar hoy: catálogo escrito con fastexcel con categoría
numérica, nombre de línea numérico y una celda de requisito con fórmula → se
carga, con el aviso de la fórmula y los valores esperados. Las pruebas con el
catálogo real siguen dando 38 265 líneas.

#### Demo

Un catálogo con números y fórmulas carga en la GUI y muestra los avisos en lugar
de "Error inesperado".




### Plan 006: Línea resuelta en cada resultado y agrupación común

> **Instrucciones para el ejecutor**: sigue el plan paso a paso, respeta las
> condiciones de PARADA del índice y actualiza su fila al terminar.
> No hagas commit ni push.

#### Estado

- **Esfuerzo**: S–M · **Riesgo**: BAJO · **Depende de**: 001
- **Planificado en**: `7612590` (rama `fix/gui-and-parsers`), 2026-12-01

#### Objetivo

Punto 5 de la revisión: las estadísticas agrupan por la misma línea que
encontró el comparador.

#### Cómo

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

#### Pruebas

`ResultGroupingTest` (registrada): "Brake Pad", "brake pad " y " BRAKE PAD" →
un grupo con el nombre del catálogo; dos variantes sin clasificar → un grupo;
vacío → "(sin producto)"; orden de aparición. En `ComparatorTest`: línea
resuelta y `Product` en una clasificada y una sin clasificar.

#### Demo

Estadísticas muestra una fila por línea del catálogo aunque el ACES escriba el
producto de varias formas; con datos reales, el número de grupos coincide con
el medido sin distinguir mayúsculas en 001.




### Plan 007: Métricas comunes y tarjeta N/A

> **Instrucciones para el ejecutor**: sigue el plan paso a paso, respeta las
> condiciones de PARADA del índice y actualiza su fila al terminar.
> No hagas commit ni push.

#### Estado

- **Esfuerzo**: S · **Riesgo**: BAJO · **Depende de**: 006
- **Planificado en**: `7612590` (rama `fix/gui-and-parsers`), 2026-12-01

#### Objetivo

Punto 6 de la revisión: pantalla y reporte muestran las mismas cifras y las
tarjetas suman el total.

#### Cómo

- Nuevo `comparison/BatchSummary.of(Map<String, List<ComparisonResult>>)` con
  total, 100 %, con faltantes, sin clasificar, N/A, compliance promedio (solo
  clasificadas con requeridos; sin ninguna → "N/A") y líneas auditadas, con las
  definiciones actuales del reporte: sin clasificar = advertencia
  `PRODUCT_LINE_NOT_FOUND`; N/A = clasificada con 0 requeridos; con faltantes =
  aplicable con inválidos > 0; 100 % = aplicable sin inválidos.
- `ExcelReportGenerator.buildBatchSummarySection` y `ValidationPanel` lo usan.
- Tarjetas: 6; se añade "Sin requeridos (N/A)" y "Con errores" pasa a "Con
  faltantes".

#### Pruebas

`BatchSummaryTest` (registrada): lote mixto (conteos, total = suma de las
cuatro categorías, promedio), lote vacío; el resumen del reporte coincide con
`BatchSummary`; las pruebas actuales del reporte siguen pasando.

#### Demo

Las tarjetas suman el total y coinciden con el resumen del reporte exportado.




### Plan 008: Valores sospechosos en el motor de validación

> **Instrucciones para el ejecutor**: sigue el plan paso a paso, respeta las
> condiciones de PARADA del índice y actualiza su fila al terminar.
> No hagas commit ni push. PARADA si el compliance de alguna aplicación real
> cambia respecto a la línea base de 001.

#### Estado

- **Esfuerzo**: M · **Riesgo**: MEDIO (toca el validador) · **Depende de**: 007
- **Planificado en**: `7612590` (rama `fix/gui-and-parsers`), 2026-12-01

#### Objetivo

Punto 3 de la revisión y R6: los valores sospechosos de atributos Required
generan advertencias sin cambiar el compliance.

#### Cómo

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

#### Pruebas

Primero: `ValueQualityTest` (registrada) con tabla de casos (`½`, `-1`, `A-1`,
`N/A`, `TBD`, `0`, `2.5` → OK). `AttributeValidatorTest`: `#N/A`, `-` y U+00A0
en un Required → 0 errores, 1 advertencia con código y valor, compliance 100 %;
en Optional o Not Required → sin advertencia; solo espacios ASCII → faltante.
`ComparatorEquivalenceTest`: caso con valores sospechosos. Ida y vuelta con un
ACES escrito con fastexcel.

#### Demo

Un ACES sintético con `#N/A`, `-` y U+00A0 en Required da el mismo compliance;
el Historial muestra "Valores sospechosos: 3". Con datos reales: CRC igual al de
001 y advertencias nuevas = lo medido.




### Plan 009: Valores sospechosos en la tabla y en el reporte

> **Instrucciones para el ejecutor**: sigue el plan paso a paso, respeta las
> condiciones de PARADA del índice y actualiza su fila al terminar.
> No hagas commit ni push.

#### Estado

- **Esfuerzo**: M · **Riesgo**: BAJO · **Depende de**: 008
- **Planificado en**: `7612590` (rama `fix/gui-and-parsers`), 2026-12-01

#### Objetivo

R6: el usuario ve dónde están los valores sospechosos.

#### Cómo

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

#### Pruebas

`ResultTableRowsTest` (registrada: contenido, orden, tope de filas);
`ExcelReportGeneratorTest` pasa de 4 a 5 secciones; prueba que escribe el
reporte, lo abre con fastexcel-reader y encuentra la sección y una fila.

#### Demo

La tabla muestra filas "Error de Excel (#N/A)" y el reporte exportado tiene la
sección nueva.




### Plan 010: Verificación con datos reales, documentación y cierre

> **Instrucciones para el ejecutor**: sigue el plan paso a paso, respeta las
> condiciones de PARADA del índice y actualiza su fila al terminar.
> No hagas commit ni push. Datos reales: solo copias en `%TEMP%\aces-data\`.

#### Estado

- **Esfuerzo**: M · **Riesgo**: BAJO · **Depende de**: 001–009
- **Planificado en**: `7612590` (rama `fix/gui-and-parsers`), 2026-12-01

#### Objetivo

Confirmar con los tres archivos reales que solo cambió lo previsto y dejar la
documentación al día.

#### Cómo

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

#### Pruebas

Todas las anteriores; ninguna nueva obligatoria.

#### Demo

El registro de cierre muestra las cifras antes y después de los tres archivos,
el resultado de Radec y la lista para la prueba manual.




### Memo: perfil de los datos reales (línea base de hardening 2)

Medido el 2026-12-01 con el código de `7612590` (HEAD compilado aparte desde
`git archive`), sobre **copias** en `%TEMP%\aces-data\` (los originales no se
tocaron; sus SHA-256 están en `%TEMP%\aces-data\original-hashes.txt`). El
programa sigue el flujo de la GUI: catálogo → ACES con
`catalog.getAllAttributeNames()` → `compareAll` → agrupación por `Product` tal
cual. Solo conteos y valores de ejemplo; el detalle (CRC por aplicación,
muestras con fila) está fuera del repo, en `%TEMP%\aces-data\perfil\` y
`%TEMP%\aces-data\baseline.txt`.

#### Catálogo (`Product Line ACES Attributes`)

- 38 265 líneas, 42 atributos, 12 984 `Required`; 25 964 líneas sin ningún
  requerido. Sin nombres duplicados (normalizados), 0 avisos del parser.
- **0 celdas que no sean texto** (encabezado y datos, columnas B en adelante) y 0
  fórmulas: el punto 4 de la revisión no se manifiesta en el catálogo real; la
  Task 5 lo cubre con datos sintéticos.
- Otra hoja del libro: `Legend` (no se usa).

#### ACES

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

#### Línea base para 008 y 010

CRC32 combinado de (nombre, total, válidos, inválidos, sin clasificar, errores)
por aplicación: Keep `7cd05234`, Radec `ACES` `d6d7a38`, `Errores` `f9563da2`,
`Manijauto` `50b8cf98`. El CRC no incluye advertencias de valor, así que debe
seguir igual después de 008.



## Parte 3. Bloque M: mejoras de producto (`plans/mejoras-producto/`)

> **Estado**: pendiente. Ningún plan de esta parte se ha ejecutado (M1a-001 y M1a-002 en TODO).
>
> **Nota de vigencia**: estos planes citan líneas de `ExcelApplicationParser`, `Comparator`, `ComparisonResult`, `ValidationPanel`, `ExcelReportGenerator` y `MainWindow`, que cambiaron en la Parte 2. Re-verificarlas antes de ejecutar. Las cifras de pruebas (120) son de la fecha de planificación; la línea base actual es 187.


### Mejoras de producto (M1a: fila y celda de Excel en cada hallazgo)

Objetivo: que cada atributo faltante diga **en qué fila y celda del ACES** está,
en la tabla de resultados y en el reporte Excel, para corregirlo sin buscarlo a
mano. Planificado desde `mejora.md` §3.1 (M1a) sobre la
revisión `1ad2131` (rama `main`), 2026-10-12. Las demás mejoras de `mejora.md`
(M2, M1b, M4, M3, M5) no están planificadas aún; se añadirán aquí con el
siguiente número.

Se divide en dos unidades: **001** prepara los datos (parser y modelos, sin
cambios visibles) y **002** cambia las salidas (GUI y reporte), para que cada
cambio sea revisable por separado y la suite siga en verde entre ambos.

Ejecuta en el orden de abajo salvo que las dependencias indiquen otra cosa.
Cada ejecutor: lee el plan completo antes de empezar, respeta sus condiciones de
PARADA y actualiza su fila al terminar. No hagas commit ni push salvo que el
usuario lo pida.

Comandos comunes (PowerShell, raíz del repo; línea base **187 tests** desde
`plans/aces-hardening-2`; los planes se escribieron con 120):

```
$out="$env:TEMP\aces-out"; New-Item -ItemType Directory -Force $out | Out-Null
javac --release 11 -encoding UTF-8 -cp "lib/*" -d $out (Get-ChildItem -Recurse src -Filter *.java).FullName
java "-Dfile.encoding=UTF-8" -cp "lib\*;$out" com.validador.aces.tests.TestRunner
```

#### Orden de ejecución y estado

| Plan | Título | Esfuerzo | Depende de | Estado |
|------|--------|----------|------------|--------|
| 001 | Cada aplicación y resultado recuerdan su fila física de Excel | S–M | — | TODO |
| 002 | La tabla y el reporte muestran "Fila Excel" y "Celda" | M | 001 | TODO |

Valores de estado: TODO | IN PROGRESS | DONE | BLOCKED (motivo) | SUPERSEDED (puntero)

#### Notas de dependencia

- **001 → 002**: 002 lee `Application.getSourceRow`, `ComparisonResult.getSourceRow`,
  `ExcelApplicationParser.getAttributeColumns` y `ExcelColumns.cellAddress`, que crea 001.

#### Registro de reconciliación

Más reciente primero; pocas líneas por entrada.

- **2026-12-01**: `plans/aces-hardening-2` cambió archivos que 001 y 002 citan; antes de
  ejecutarlos, re-verificar las líneas de "Estado actual". Cambios relevantes:
  `MainWindow` ya no guarda el estado (delega en `gui/AuditSession`: el mapa
  atributo→columna de 002 debería ir ahí, junto al ACES, y descartarse con él);
  `ValidationPanel.populateUI` arma las filas con `gui/ResultTableRows` (4 columnas: la
  tercera se llama "Atributo" y también hay filas de valores sospechosos);
  `ExcelReportGenerator` tiene 5 secciones (nueva: "Valores Sospechosos en Atributos
  Requeridos"); `ExcelApplicationParser.processRows` recorre las filas con
  `parsers/ExcelRows` (ya usa `Row.getRowNum()`, que es base 1 según el fuente de
  fastexcel-reader 0.20.2); `ComparisonResult` ganó `productName` y `productLineName`;
  línea base de tests: 187.
- **2026-10-12**: planes 001 y 002 escritos desde `mejora.md` (M1a). Nota: `mejora.md`
  fue escrito sobre `da151fc`/`fix/UI-UX`; el árbol actual está en `1ad2131`/`main`
  y las líneas citadas se re-verificaron. Siguiente: 001.

#### Considerado y descartado

- Guardar el mapa atributo→columna dentro de cada `ComparisonResult`: se duplicaría
  por cada una de ~80 000 aplicaciones; es un dato por archivo.

#### Diferido

- Fila en `PartNumberGap` y hoja "Celdas a corregir" (`mejora.md` §3.3, alternativa a M1b).
- Encabezado en una fila distinta de la 1 (`mejora.md` M5-2): `sourceRow` ya es físico, así que seguirá siendo correcto.




### Plan 001: Cada aplicación y cada resultado recuerdan su fila física de Excel

> **Instrucciones para el ejecutor**: sigue el plan paso a paso. Ejecuta cada
> comando de verificación y confirma el resultado esperado antes de seguir.
> Si ocurre algo de "Condiciones de PARADA", detente y escribe un handback; no
> improvises. Al terminar, actualiza la fila de este plan en `README.md` del
> esfuerzo. No hagas commit ni push salvo que el usuario lo pida.
>
> **Comprobación de deriva (ejecutar primero)**:
> `git diff --stat 1ad2131 -- src/com/validador/aces/models src/com/validador/aces/parsers src/com/validador/aces/comparison src/com/validador/aces/tests`
> Si hay cambios en esos archivos desde la revisión del plan, compara los
> extractos de "Estado actual" con el código vivo; si no coinciden, es una
> condición de PARADA.

#### Estado

- **Esfuerzo**: S–M
- **Riesgo**: BAJO
- **Depende de**: ninguno
- **Planificado en**: revisión `1ad2131` (rama `main`), 2026-10-12

#### Por qué importa

El reporte y la tabla dicen *aplicación / línea / atributo*, pero no *dónde
está* en el Excel; quien corrige ~80 000 filas busca cada hueco a mano. Este
plan solo prepara los datos: la fila física de origen viaja de la hoja ACES a
cada `ComparisonResult`, y el parser expone en qué columna está cada atributo.
Las salidas (GUI y reporte) las cambia el plan 002.

#### Estado actual

Archivos relevantes:

- `src/com/validador/aces/models/Application.java` — fila del ACES. Campos
  `make/model/year/product/partNumber/mfrLabel/position`, `data`; **sin fila de
  origen**. Implementa `Serializable` (`serialVersionUID = 1L`); hoy nada lo
  serializa a disco (comprobar con `grep -rn "ObjectOutputStream" src` → vacío).
- `src/com/validador/aces/parsers/ExcelApplicationParser.java`:
  - `processRows(...)` (≈línea 203) lee la fila 0 como encabezado y luego
    `while (rows.hasNext()) { Application app = buildApplication(rows.next(), columns, attributeColumns); ... }`.
  - `buildApplication(Row row, HeaderColumns columns, Map<String,Integer> attributeColumns)`
    (≈línea 243) crea la `Application`; **no conserva el número de fila**.
  - `selectAttributeColumns(...)` devuelve `Map<String,Integer>` **nombre canónico
    (el del catálogo) → índice de columna 0-based**. Es justo el mapa que se
    necesita exponer; hoy es local a `processRows`.
  - Ya existe el patrón de "estado de la última lectura" con
    `skippedRowCount` / `getSkippedRowCount()` (se reinicia en cada `parse`).
    Imítalo.
- `src/com/validador/aces/parsers/ExcelCatalogParser.java:197` — método privado
  `columnLetter(int index)` (0 → A, 5 → F, 26 → AA). Se usa en la línea ≈187.
- `src/com/validador/aces/models/ComparisonResult.java` — tiene
  `partNumber` con getter/setter (≈línea 236); mismo estilo para el nuevo campo.
- `src/com/validador/aces/comparison/Comparator.java:241` `buildResult(...)`
  hace `result.setPartNumber(application.getPartNumber());`. Es el **único**
  punto que construye `ComparisonResult` en producción (lo usan `compare` y
  `compareAll`).
- `fastexcel-reader 0.20.2`: `Row.getRowNum()` existe (`javap` lo confirma:
  `public int getRowNum()`). **Falta confirmar si es 1-based** y qué hace con
  filas vacías intercaladas: es el primer paso.

Convenciones: Java 11; texto de interfaz, mensajes y Javadoc en **español**;
tests = clases `*Test` con `public static void testXxx()` y `Assert.*`
(no hay JUnit), registradas en `TestRunner.java`. Ejemplo para construir un
`.xlsx` sintético con fastexcel: `ApplicationRoundTripTest.writeTmpAces`
(`src/com/validador/aces/tests/ApplicationRoundTripTest.java`, al final del
archivo). Los `.java` del repo usan **CRLF**: la herramienta Edit lo respeta;
un archivo nuevo creado con Write sale en LF y hay que normalizarlo (ver Paso 6).

#### Comandos que necesitarás

Desde la raíz del repo, en **PowerShell** (no Git Bash: parte el `;` del classpath).

| Propósito | Comando | Esperado |
|---|---|---|
| Compilar | `$out="$env:TEMP\aces-out"; New-Item -ItemType Directory -Force $out \| Out-Null; javac --release 11 -encoding UTF-8 -cp "lib/*" -d $out (Get-ChildItem -Recurse src -Filter *.java).FullName` | sin errores |
| Tests | `java "-Dfile.encoding=UTF-8" -cp "lib\*;$out" com.validador.aces.tests.TestRunner` | todos pasan (línea base: **120**) |
| Tests con Ant (opcional) | `ant test` | BUILD SUCCESSFUL |

#### Alcance

**Dentro**:
- `src/com/validador/aces/models/Application.java`
- `src/com/validador/aces/models/ComparisonResult.java`
- `src/com/validador/aces/parsers/ExcelApplicationParser.java`
- `src/com/validador/aces/parsers/ExcelCatalogParser.java` (solo para usar la utilidad compartida)
- nueva utilidad compartida `src/com/validador/aces/parsers/ExcelColumns.java`
- `src/com/validador/aces/comparison/Comparator.java` (solo `buildResult`)
- nuevo `src/com/validador/aces/tests/SourceRowTest.java` y su registro en `TestRunner.java`

**Fuera** (no tocar):
- `gui/*` y `reporting/*` — son el plan 002.
- `ApplicationParser.java` (clase base abstracta): no cambies su contrato; el
  mapa de columnas se expone solo en `ExcelApplicationParser`.
- Los `.xlsx` reales de `catalogoDb/` y `ACES/`: solo lectura, nunca modificarlos.

#### Pasos

##### Paso 1: confirmar la base de `Row.getRowNum()`

Escribe un programa temporal **fuera del repo** (carpeta scratchpad, no en
`src/`) que cree con fastexcel un `.xlsx` de 4 filas (encabezado en la fila 1,
una fila de datos en la 2, **una fila totalmente vacía en la 3** —déjala sin
escribir—, datos en la 4), lo relea con `ReadableWorkbook` y escriba
`getRowNum()` de cada `Row` que devuelve `openStream()`. Debes poder afirmar:
(a) si la fila 1 de Excel devuelve 1 o 0; (b) si la fila vacía intermedia
desaparece del stream **pero la siguiente conserva su número físico (4)**.

**Verifica**: la salida muestra los números; anótalos en el handback si no son
`1, 2, 4`. Si son `0, 1, 3`, la base es 0 y el plan suma 1 (documéntalo en el
Javadoc del campo). Si el número de la fila tras el hueco **no** es el físico
(p. ej. se renumera `1,2,3`) → PARADA.

##### Paso 2: utilidad compartida `columnLetter`

Crea `ExcelColumns` (clase final, constructor privado) en `parsers` con
`public static String columnLetter(int zeroBasedIndex)` — mueve ahí el cuerpo
de `ExcelCatalogParser.columnLetter` sin cambiar su comportamiento, y haz que
`ExcelCatalogParser` la llame (borra su copia privada). Añade en la misma clase
`public static String cellAddress(int zeroBasedColumn, int excelRow)` →
`"H1532"` (letra + fila); el plan 002 la usa.

**Verifica**: compila sin errores; la suite sigue en 120 pruebas, todas pasan
(el aviso de "columna F vacía" del catálogo depende de `columnLetter`).

##### Paso 3: `Application.sourceRow`

Añade a `Application` un campo `int sourceRow` (0 = desconocida) con
`getSourceRow()` / `setSourceRow(int)`. Javadoc en español: "fila física de la
hoja de Excel de la que proviene (la que ve el usuario en el margen,
contando la fila de encabezado); 0 si no se conoce". Mantén `equals`/`hashCode`
como están (no incluyas el campo: dos aplicaciones iguales en contenido siguen
siendo iguales). No subas `serialVersionUID`.

**Verifica**: compila.

##### Paso 4: el parser asigna la fila y expone el mapa de columnas

En `ExcelApplicationParser`:
- `buildApplication` asigna `app.setSourceRow(row.getRowNum())` (ajustado a
  1-based según el Paso 1).
- Guarda el mapa de columnas seleccionado en un campo de instancia que se
  reinicia en cada `parse` (igual que `skippedRowCount`) y expónlo con
  `public Map<String,Integer> getAttributeColumns()`: **vista no modificable**,
  nombre canónico → índice 0-based; vacío (no `null`) si no hubo lectura.
  Javadoc: es por archivo, no por aplicación.

**Verifica**: compila; la suite sigue en 120, todas pasan.

##### Paso 5: el resultado conserva la fila

En `ComparisonResult` añade `int sourceRow` (0 = desconocida) con getter y
setter, al estilo de `partNumber`. En `Comparator.buildResult` añade
`result.setSourceRow(application.getSourceRow());` junto a `setPartNumber`.
`equals`/`hashCode`/`toString` de `ComparisonResult` no cambian.

**Verifica**: compila; la suite sigue en 120, todas pasan.

##### Paso 6: tests y normalización

Crea `SourceRowTest` (patrón: `ApplicationRoundTripTest`) y regístrala en
`TestRunner.java` (`runSuite("[MEJORA-001] SourceRowTest", SourceRowTest.class);`
junto a las demás). Normaliza a CRLF los archivos nuevos (`SourceRowTest.java`,
`ExcelColumns.java`) con
`[regex]::Replace($t,'(?<!\r)\n',"`r`n")` y escríbelos en UTF-8.

**Verifica**: la suite pasa con los tests nuevos incluidos (ver Plan de pruebas).

#### Plan de pruebas

En `SourceRowTest` (todo con `.xlsx` temporales vía fastexcel, borrándolos en `finally`):

1. **Numeración física**: encabezado en fila 1, datos en 2, 3, 5 y 6 con una
   **fila con Make vacío** en la 4 (se omite) y otra completamente vacía
   intercalada. Las aplicaciones devueltas tienen `getSourceRow()` = 2, 3, 5, 6
   (según lo confirmado en el Paso 1) y `getSkippedRowCount()` = 1.
2. **Mapa de columnas**: con encabezados `Make, Model, Year, Product, Attr1, Attr2`
   y `headersOfInterest = {"attr2"}`, `getAttributeColumns()` contiene solo la
   clave **canónica** `"attr2"` (la que vino en `headersOfInterest`) → índice 5;
   sin `headersOfInterest` contiene ambos atributos; el mapa devuelto no se
   puede modificar (`assertThrows(UnsupportedOperationException.class, …)`).
3. **Reinicio**: un segundo `parse` con otro archivo no arrastra el mapa del primero.
4. **Viaja al resultado**: `Comparator.compare` y `compareAll` copian
   `sourceRow` de la aplicación a su `ComparisonResult` (mismo número en ambos
   caminos; ver `ComparatorEquivalenceTest` como patrón para comparar los dos caminos).
5. **`ExcelColumns`**: `columnLetter(0)="A"`, `(5)="F"`, `(25)="Z"`, `(26)="AA"`,
   `(701)="ZZ"`, `(702)="AAA"`; `cellAddress(7,1532)="H1532"`.

**Verifica**: comando de tests → todos pasan, **120 + los nuevos**.

Prueba con el ACES real (se omite si el archivo no existe; **no lo modifiques**):
programa temporal fuera del repo que haga
`new ExcelApplicationParser().parse("ACES/ACES Keep on Green 23.09.2026 - Copy.xlsx")`
y compruebe `apps.get(0).getSourceRow() == 2` y que la fila de la **última**
aplicación es `81887` (81 886 aplicaciones, encabezado en la fila 1) — salvo que
el contador de filas de Excel diga otra cosa, en cuyo caso gana el contador de Excel.

#### Criterios de terminado

- [ ] Compilación sin errores y suite completa en verde (≥ 120 + nuevos).
- [ ] `grep -rn "private static String columnLetter" src` → sin resultados (una sola copia, en `ExcelColumns`).
- [ ] `SourceRowTest` está registrada en `TestRunner.java`.
- [ ] `git status` no muestra archivos fuera del alcance modificados.
- [ ] Los `.java` nuevos terminan en CRLF (`git diff --stat` no avisa de mezcla; en PowerShell: `(Get-Content src\...\SourceRowTest.java -Raw) -match "(?<!\r)\n"` → `False`).

#### Condiciones de PARADA

Detente si:

- El código en "Estado actual" no coincide con los extractos.
- `getRowNum()` no devuelve el número físico tras una fila vacía (Paso 1) o
  resulta inconsistente: entrega un handback con el ejemplo concreto.
- Un paso falla dos veces tras un intento razonable de arreglo.
- Cambiar `Application` rompe algo que la serialice (el `grep` de arriba no estaba vacío).
- Hace falta tocar un archivo fuera del alcance (`gui/`, `reporting/`).
- Surge una bifurcación de diseño no prevista (p. ej. dónde guardar el mapa de columnas fuera del parser).

Al detenerte, escribe un **handback** para quien planificó: estado actual del
trabajo, resultado deseado y dudas pendientes. Descriptivo, no prescriptivo.

#### Notas de mantenimiento

- `sourceRow` asume que el encabezado está en la **primera fila** de la hoja
  (así lo lee hoy `processRows`; ver M5-2 en `mejora.md`). Si algún día se
  soporta otra fila de encabezado, el número seguirá siendo el físico porque
  viene de `Row.getRowNum()`, no de un contador propio.
- El mapa atributo→columna es por **archivo**; el plan 002 lo guarda en
  `MainWindow` junto a la lista de aplicaciones.
- Diferido: fila en `PartNumberGap` (ver plan 002, opcional).




### Plan 002: La tabla y el reporte muestran "Fila Excel" y "Celda" de cada faltante

> **Instrucciones para el ejecutor**: sigue el plan paso a paso. Ejecuta cada
> comando de verificación y confirma el resultado esperado antes de seguir.
> Si ocurre algo de "Condiciones de PARADA", detente y escribe un handback; no
> improvises. Al terminar, actualiza la fila de este plan en `README.md` del
> esfuerzo. No hagas commit ni push salvo que el usuario lo pida.
>
> **Comprobación de deriva (ejecutar primero)**:
> `git diff --stat 1ad2131 -- src/com/validador/aces/gui src/com/validador/aces/reporting src/com/validador/aces/tests`
> y confirma que el plan 001 está `DONE` en `README.md` (existen
> `Application.getSourceRow`, `ComparisonResult.getSourceRow`,
> `ExcelApplicationParser.getAttributeColumns` y `ExcelColumns.cellAddress`).
> Si hay cambios en esos archivos, compara los extractos de "Estado actual" con
> el código vivo; si no coinciden, es una condición de PARADA.

#### Estado

- **Esfuerzo**: M
- **Riesgo**: BAJO
- **Depende de**: 001-source-row-model-parser.md
- **Planificado en**: revisión `1ad2131` (rama `main`), 2026-10-12

#### Por qué importa

Con la fila ya disponible (plan 001), quien corrige el ACES necesita verla donde
trabaja: en la tabla de resultados de la GUI y en el reporte Excel. Con la
columna "Fila Excel" y la "Celda" (p. ej. `H1532`) puede saltar directo a cada
hueco en vez de buscarlo entre decenas de miles de filas. Esto también cumple
parte de lo que prometían los requisitos 5 y 8 de `requirements.md`.

#### Estado actual

- `src/com/validador/aces/reporting/ExcelReportGenerator.java`
  - `generateBatchReport(Map<String,List<ComparisonResult>>)` (≈línea 122) arma
    4 secciones; `generateAndWriteBatch(results, File)` (≈línea 376) la llama.
  - `buildBatchMissingAttributesSection` (≈línea 189) tiene 3 encabezados:
    `"Aplicacion"`, `"Linea de Producto"`, `"Atributo Faltante"`, y por cada
    error con código `AttributeValidator.MISSING_REQUIRED_ATTRIBUTE` añade
    `row(r.getApplicationName(), productLine, attr)`; si no hay faltantes añade
    una fila `row("-", "-", "Sin atributos requeridos faltantes en el lote")`.
  - `applyColumnWidths(Worksheet)` (≈línea 477) fija anchos de columnas 0–4
    (compartidos por todas las secciones, que se escriben una bajo otra en la
    misma hoja).
  - Constantes públicas de títulos: `MISSING_ATTRIBUTES_SECTION`,
    `PART_NUMBER_GAPS_SECTION`.
- `src/com/validador/aces/gui/ValidationPanel.java`
  - Constructor (≈línea 105): `new DefaultTableModel(new String[]{"Aplicación", "Línea de Producto", "Atributo Faltante", "Estado"}, 0)`.
  - `populateUI(results, apps)` (≈línea 373) arma `List<Object[]> rows` con
    **tres** sitios de `new Object[]{ … }` de 4 elementos (sin clasificar, faltante
    y, en el medio, el `continue` para N/A): ≈líneas 391 y 408. Hay un
    `buildTable()` con renderizadores/anchos por índice de columna: revisa que
    no queden desalineados al insertar una columna.
  - El export llama `new ExcelReportGenerator().generateAndWriteBatch(snapshot, finalOut)` (≈línea 502).
- `src/com/validador/aces/gui/MainWindow.java` — guarda `loadedApplications`
  (`setLoadedApplications` ≈línea 605, que llama a `invalidateResults()` si la
  lista cambia) y `loadedAcesFile`.
- `src/com/validador/aces/gui/ApplicationLoadPanel.java` ≈líneas 460-490 — crea
  el `ExcelApplicationParser`, y en `done()` llama `window.setLoadedApplications(apps)`.
- Tests que asumen el reporte actual: `ExcelReportGeneratorTest`
  (`testGenerateBatch_hasThreSections` espera 4 secciones, no mira columnas),
  `ReportCompletenessTest` (secciones del reporte **individual**, no cambian) y
  `EndToEndTest` (genera y relee un reporte real). Exemplar para abrir un
  `.xlsx` generado y leer celdas: `EndToEndTest` ≈línea 95 (`ReadableWorkbook`).

Decisión ya tomada (de `mejora.md` §3.1): se muestra la **fila física** y la
**dirección de celda completa**. El mapa atributo→columna es por archivo y debe
llegar a ambos destinos sin guardarse dentro de cada `ComparisonResult`.

#### Comandos que necesitarás

Igual que el plan 001 (PowerShell desde la raíz del repo): compilar con `javac --release 11 …` y correr
`java "-Dfile.encoding=UTF-8" -cp "lib\*;$out" com.validador.aces.tests.TestRunner` → todas pasan.
Para GUI: el patrón de verificación sin clics está en `mejora.md` §1 (programa
temporal **fuera del repo** que instancia `MainWindow` + paneles sin mostrarlos,
dispara `getBtnRun().doClick()` y lee campos privados por reflexión; usa
`-Duser.home=<carpeta temporal>` para no tocar `~/.validador_aces_config.properties`).

#### Alcance

**Dentro**:
- `src/com/validador/aces/reporting/ExcelReportGenerator.java`
- `src/com/validador/aces/gui/MainWindow.java`
- `src/com/validador/aces/gui/ApplicationLoadPanel.java`
- `src/com/validador/aces/gui/ValidationPanel.java`
- tests: `ExcelReportGeneratorTest.java` y/o un nuevo `SourceRowReportTest.java` (registrado en `TestRunner.java`); ajustes mínimos a `EndToEndTest.java` solo si algo se rompe

**Fuera**:
- `models/*`, `parsers/*`, `comparison/*` (plan 001; si falta algo ahí → PARADA).
- `reporting/ReportGenerator.java` (reporte individual, otra estructura).
- La copia del ACES con celdas resaltadas (M1b) y cualquier cambio de cifras de compliance.
- `ProductLineSummary.PartNumberGap` (opcional, ver Notas).

#### Pasos

##### Paso 1: el generador acepta el mapa de columnas

En `ExcelReportGenerator` añade sobrecargas que reciban el mapa
`Map<String,Integer> attributeColumns` (nombre canónico → índice 0-based; puede ser
`null`):
`generateBatchReport(results, attributeColumns)` y
`generateAndWriteBatch(results, attributeColumns, File)`. Las firmas actuales
**se conservan** y delegan con `null` (no rompen a quienes ya las llaman).
El mapa se pasa por parámetro hasta `buildBatchMissingAttributesSection`; no lo
guardes en un campo del generador (es una instancia que se crea por exportación,
pero no dejes estado oculto).

**Verifica**: compila; suite en verde sin cambiar ningún test (aún no se usa).

##### Paso 2: la sección de faltantes gana "Fila Excel" y "Celda"

Cambia `buildBatchMissingAttributesSection` a 5 encabezados, en este orden:
`Aplicacion`, `Linea de Producto`, `Atributo Faltante`, `Fila Excel`, `Celda`.
Reglas:
- `Fila Excel`: `String.valueOf(r.getSourceRow())`, o `"-"` si es 0.
- `Celda`: `ExcelColumns.cellAddress(col, r.getSourceRow())` cuando el mapa
  tiene el atributo **y** la fila es > 0; `"-"` en cualquier otro caso (mapa
  `null`, atributo ausente del mapa, fila desconocida). Nunca lanzar excepción
  por un mapa incompleto.
- La fila "Sin atributos requeridos faltantes en el lote" debe seguir teniendo
  el mismo número de celdas que los encabezados (rellena con `"-"`).
- Revisa `applyColumnWidths`: las dos columnas nuevas caen en los índices 3 y 4
  (hoy anchos 22 y 55, pensados para otras secciones). Elige anchos que no
  deformen las demás secciones; es una decisión de presentación, no cambies los
  anchos de las columnas 0–2.

**Verifica**: compila; los tests existentes siguen pasando (`testGenerateBatch_hasThreSections`
cuenta secciones, no columnas).

##### Paso 3: la GUI guarda el mapa por archivo y lo pasa al exportar

- `MainWindow`: añade `Map<String,Integer> loadedAttributeColumns` con
  getter/setter (o amplía `setLoadedApplications`; decide lo más simple). Debe
  **limpiarse junto con las aplicaciones** cuando la carga falla o se descarta
  (`apps == null`), igual que `loadedAcesFile`. No debe disparar
  `invalidateResults()` por sí solo si las aplicaciones no cambiaron.
- `ApplicationLoadPanel.done()`: tras cargar, entrega a la ventana
  `parser.getAttributeColumns()` (el parser ya está en el scope; se usa para
  `getSkippedRowCount()`).
- `ValidationPanel` (export, ≈línea 502): llama a la sobrecarga nueva con
  `window.getLoadedAttributeColumns()`.
- Importante: si el usuario cambia de ACES o de catálogo se vuelve a parsear
  (los atributos de interés dependen del catálogo), así que el mapa siempre
  corresponde al último parseo; el patrón de invalidación del plan 006 de
  `aces-hardening` (resultados vacíos al cambiar de ACES) debe seguir intacto.

**Verifica**: compila; suite en verde.

##### Paso 4: la tabla de la GUI muestra "Fila Excel"

En `ValidationPanel`:
- Añade la columna **"Fila Excel"** al modelo, justo después de "Aplicación"
  (o la posición que mejor lea; deja el orden documentado en el Javadoc de la
  clase). Cada `new Object[]{…}` de `populateUI` debe tener el mismo número de
  elementos que el encabezado: para filas sin clasificar usa la fila de la
  aplicación; para faltantes usa `r.getSourceRow()` (o `"-"` si 0).
- Para que la tabla **ordene numéricamente** la columna, el valor debe ser un
  `Integer` y el modelo debe devolver `Integer.class` para esa columna
  (`getColumnClass`), o el ordenador del `TableRowSorter`; si ya hay un sorter,
  respétalo. Revisa `buildTable()` por anchos/renderizadores indexados.
- No cambies el tope `ConfigDialog.getMaxTableRows()` ni la lógica de conteo.

**Verifica**: con el patrón de GUI sin clics (arriba) y un `.xlsx` sintético
con faltantes conocidos en las filas 3 y 7: tras `getBtnRun().doClick()`, el
`tableModel` tiene las filas esperadas y la columna "Fila Excel" contiene 3 y 7.
**Control negativo**: compilar `git archive HEAD src` en otra carpeta
(sin `tests/`) y comprobar que ese mismo programa falla ahí.

##### Paso 5: pruebas de salida

Ver Plan de pruebas. Registra la suite nueva en `TestRunner.java` y normaliza a
CRLF los archivos nuevos (`[regex]::Replace($t,'(?<!\r)\n',"`r`n")`).

#### Plan de pruebas

En un nuevo `SourceRowReportTest` (patrón: `EndToEndTest` para generar y reabrir
el `.xlsx`; datos sintéticos con fastexcel, como `ApplicationRoundTripTest.writeTmpAces`):

1. **Cabecera y valores**: parsear un ACES sintético (encabezado en fila 1,
   datos desde la 2, **filas sin Make intercaladas** para forzar numeración
   física no consecutiva) con un catálogo sintético
   (`CatalogRoundTripTest.writeTmpCatalog`), comparar, generar el reporte con el
   mapa del parser, abrirlo con `ReadableWorkbook` y comprobar: la fila de
   encabezados de la sección "Atributos Faltantes por Aplicacion" contiene
   `Fila Excel` y `Celda`; el faltante de la aplicación en la fila física 5 trae
   `5` y, p. ej., `F5` si su atributo está en la columna F.
2. **Mapa nulo**: `generateBatchReport(results)` (firma antigua) produce `-`
   en `Celda` y no lanza excepción.
3. **Atributo fuera del mapa** → `Celda = "-"`, `Fila Excel` sigue viniendo.
4. **Sin faltantes**: la fila informativa tiene tantas celdas como encabezados.
5. **Compatibilidad**: los tests existentes de `ExcelReportGeneratorTest`,
   `ReportCompletenessTest` y `EndToEndTest` pasan sin cambios (si alguno asumía
   3 columnas, ajústalo mínimamente y anótalo en el cierre).

Prueba con el ACES real (si existe; **no modificarlo**, trabajar con una copia
en `%TEMP%` si hace falta escribir): `ACES Keep on Green` cumple al 100 %, así
que no tiene faltantes; para ejercitar casos reales usa `ACES Radec 24.09.2026 - Copy.xlsx`
si el usuario ya lo verificó (pendiente P3 de `mejora.md`), o un `.xlsx`
sintético con faltantes. En el reporte generado, abre una fila con faltante en
Excel y confirma que la celda indicada en "Celda" está efectivamente vacía.

**Verifica**: comando de tests → todos pasan.

#### Criterios de terminado

- [ ] Compilación y suite completa en verde (línea base 120 + plan 001 + nuevos).
- [ ] La sección "Atributos Faltantes por Aplicacion" tiene 5 columnas y una prueba lo comprueba abriendo el `.xlsx`.
- [ ] La tabla de `ValidationPanel` muestra "Fila Excel" (comprobado con el programa de GUI sin clics y su control negativo).
- [ ] `grep -rn "generateAndWriteBatch(snapshot, finalOut)" src` → sin resultados (la GUI usa la sobrecarga con mapa).
- [ ] Ningún archivo fuera del alcance modificado (`git status`).
- [ ] Archivos nuevos en CRLF.

#### Condiciones de PARADA

Detente si:

- El plan 001 no está `DONE` o falta alguno de sus símbolos.
- El código de `populateUI`/`buildTable` no coincide con "Estado actual" o
  insertar la columna rompe el ordenamiento/anchos de forma que exija
  reescribir la tabla.
- Para llevar el mapa hasta el export hay que tocar estado compartido de
  `MainWindow` más allá de un campo (p. ej. se necesita `AuditSession`, ver M5-7).
- Un paso falla dos veces tras un arreglo razonable.
- Hace falta modificar un archivo fuera del alcance.
- El hallazgo de que la celda indicada no corresponde con el Excel real
  (p. ej. columna desplazada por encabezados vacíos): handback con un ejemplo.

Al detenerte, escribe un **handback**: estado actual, resultado deseado y dudas.
Descriptivo, no prescriptivo.

#### Notas de mantenimiento

- Quien revise: que `Celda` use el índice de columna del **parseo actual** (si el
  usuario recarga el ACES con otro catálogo, el mapa cambia con él).
- Diferido: columna de fila en `PartNumberGap` / hoja "Celdas a corregir"
  (alternativa de bajo riesgo a la copia resaltada, M1b, ver `mejora.md` §3.3);
  se planifican después de usar la mejora un tiempo.



## Apéndice A. Dónde quedó cada archivo original

| Archivo original (en `plans/`) | Dónde está ahora |
|---|---|
| `aces-hardening/README.md` | Parte 1, índice del bloque |
| `aces-hardening/001-reliable-test-gate.md` | Parte 1, H1-001 |
| `aces-hardening/002-clone-buildable-and-claude-md.md` | Parte 1, H1-002 |
| `aces-hardening/003-parser-correctness.md` | Parte 1, H1-003 |
| `aces-hardening/004-comparator-single-path.md` | Parte 1, H1-004 |
| `aces-hardening/005-safe-report-export.md` | Parte 1, H1-005 |
| `aces-hardening/006-invalidate-stale-results.md` | Parte 1, H1-006 |
| `aces-hardening/007-remove-dead-code.md` | Parte 1, H1-007 |
| `aces-hardening/008-single-config-source.md` | Parte 1, H1-008 |
| `aces-hardening/009-docs-consolidation.md` | Parte 1, H1-009 |
| `aces-hardening-2/README.md` | Parte 2, índice y registro del bloque |
| `aces-hardening-2/001-perfil-datos-reales.md` | Parte 2, H2-001 |
| `aces-hardening-2/002-sesion-una-operacion.md` | Parte 2, H2-002 |
| `aces-hardening-2/003-confirmar-cambio-archivo.md` | Parte 2, H2-003 |
| `aces-hardening-2/004-catalogo-recordado.md` | Parte 2, H2-004 |
| `aces-hardening-2/005-catalogo-tolerante-tipos.md` | Parte 2, H2-005 |
| `aces-hardening-2/006-linea-resuelta-agrupacion.md` | Parte 2, H2-006 |
| `aces-hardening-2/007-metricas-comunes-na.md` | Parte 2, H2-007 |
| `aces-hardening-2/008-valores-sospechosos-motor.md` | Parte 2, H2-008 |
| `aces-hardening-2/009-valores-sospechosos-salidas.md` | Parte 2, H2-009 |
| `aces-hardening-2/010-verificacion-docs-cierre.md` | Parte 2, H2-010 |
| `aces-hardening-2/memo-perfil-datos.md` | Parte 2, anexo: memo del perfil de datos |
| `mejoras-producto/README.md` | Parte 3, índice del bloque |
| `mejoras-producto/001-source-row-model-parser.md` | Parte 3, M1a-001 |
| `mejoras-producto/002-source-row-outputs.md` | Parte 3, M1a-002 |

## Apéndice B. Carpetas originales y cómo recuperarlas

Los 25 archivos originales están versionados en git en el commit `df879be`, y también en `origin/fix/gui-and-parsers`. Tras consolidarlos, las tres carpetas de `plans/` se eliminaron y solo queda este documento.

- Para recuperar todo: `git checkout df879be -- plans/aces-hardening plans/aces-hardening-2 plans/mejoras-producto`.
- La versión de `plans/mejoras-producto/README.md` de `df879be` es la que incluye el registro de 2026-12-01. Ese registro está también en la Parte 3 de este documento.

