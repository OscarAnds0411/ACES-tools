package com.validador.aces.gui;

import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import com.validador.aces.models.Application;
import com.validador.aces.models.Catalog;
import com.validador.aces.models.ComparisonResult;

/**
 * Estado de la sesión de auditoría: el catálogo cargado (que se usa para todos
 * los ACES que se auditen), el ACES en curso, los resultados de su última
 * auditoría y la operación larga en curso, si hay una.
 *
 * <h2>Reglas</h2>
 * <ul>
 *   <li>El ACES se lee solo con las columnas que conoce el catálogo cargado. Por
 *       eso cambiar de catálogo (incluido quedarse sin catálogo porque una carga
 *       falló) <b>descarta el ACES y los resultados</b>, y no se acepta un ACES
 *       sin catálogo.</li>
 *   <li>Cambiar de ACES invalida los resultados; el catálogo se conserva.</li>
 *   <li>Reasignar la misma instancia (catálogo o lista de aplicaciones) no
 *       descarta nada.</li>
 *   <li>Solo puede correr una operación larga a la vez (carga del catálogo,
 *       carga del ACES, auditoría, exportación): {@link #tryBeginOperation()}
 *       devuelve {@code false} si ya hay una.</li>
 * </ul>
 *
 * <p>No usa Swing ni AWT, para poder probarse sin interfaz, pero está pensada
 * para usarse <b>solo desde el hilo de Swing (EDT)</b>: no es segura entre
 * hilos. Los oyentes se llaman de forma síncrona, en el mismo hilo y antes de
 * que vuelva el método que hizo el cambio; así, por ejemplo, un botón queda
 * desactivado antes de que se procese un segundo clic. Cada cambio avisa a cada
 * oyente como mucho una vez.</p>
 */
public final class AuditSession {

    private Catalog catalog;
    private File catalogFile;
    private String catalogSheet;

    private List<Application> applications;
    private File acesFile;

    private Map<String, List<ComparisonResult>> results;

    private boolean operationInProgress;

    private final List<Runnable> stateListeners = new ArrayList<>();
    private final List<Runnable> resultsInvalidatedListeners = new ArrayList<>();
    private final List<Runnable> acesDiscardedListeners = new ArrayList<>();

    // ── Oyentes ───────────────────────────────────────────────────────────

    /** Se llama tras cualquier cambio de estado (archivos cargados, resultados u operación en curso). */
    public void addStateListener(Runnable listener) {
        stateListeners.add(listener);
    }

    /**
     * Se llama cuando los resultados dejan de corresponder a los archivos
     * cargados: cambió el catálogo o el ACES, o se invalidaron a propósito.
     */
    public void addResultsInvalidatedListener(Runnable listener) {
        resultsInvalidatedListeners.add(listener);
    }

    /**
     * Se llama cuando se descarta un ACES que estaba cargado, porque cambió el
     * catálogo o porque se llamó a {@link #discardAces()}. Reemplazar un ACES por
     * otro no avisa aquí (sí invalida los resultados).
     */
    public void addAcesDiscardedListener(Runnable listener) {
        acesDiscardedListeners.add(listener);
    }

    // ── Operación larga en curso ──────────────────────────────────────────

    /**
     * Marca el inicio de una operación larga.
     *
     * @return {@code true} si empezó; {@code false} si ya había otra en curso
     *         (en ese caso el llamador no debe hacer nada)
     */
    public boolean tryBeginOperation() {
        if (operationInProgress) return false;
        operationInProgress = true;
        fire(stateListeners);
        return true;
    }

    /** Marca el fin de la operación en curso; no hace nada si no había ninguna. */
    public void endOperation() {
        if (!operationInProgress) return;
        operationInProgress = false;
        fire(stateListeners);
    }

    /** @return {@code true} mientras corre una operación larga */
    public boolean isOperationInProgress() {
        return operationInProgress;
    }

    // ── Catálogo ──────────────────────────────────────────────────────────

    /**
     * Registra el catálogo cargado. Si es otra instancia (o {@code null}, porque
     * la carga falló), descarta el ACES y los resultados.
     *
     * @param newCatalog catálogo leído, o {@code null} para quedarse sin catálogo
     * @param file       archivo del que se leyó (se ignora si {@code newCatalog} es null)
     * @param sheet      hoja de la que se leyó (se ignora si {@code newCatalog} es null)
     */
    public void setCatalog(Catalog newCatalog, File file, String sheet) {
        boolean changed = newCatalog != catalog;
        boolean hadAces = applications != null;
        if (changed) {
            applications = null;
            acesFile = null;
            results = null;
        }
        catalog = newCatalog;
        catalogFile = newCatalog != null ? file : null;
        catalogSheet = newCatalog != null ? sheet : null;
        if (changed) {
            if (hadAces) fire(acesDiscardedListeners);
            fire(resultsInvalidatedListeners);
        }
        fire(stateListeners);
    }

    public Catalog getCatalog() { return catalog; }

    public File getCatalogFile() { return catalogFile; }

    public String getCatalogSheet() { return catalogSheet; }

    public boolean hasCatalog() { return catalog != null; }

    // ── ACES ──────────────────────────────────────────────────────────────

    /**
     * Registra el ACES cargado. Si es otra lista (o {@code null}, porque la carga
     * falló), invalida los resultados.
     *
     * @param apps aplicaciones leídas con las columnas del catálogo actual, o {@code null}
     * @param file archivo ACES del que se leyeron (se ignora si {@code apps} es null)
     * @throws IllegalStateException si {@code apps} no es null y no hay catálogo cargado
     */
    public void setAces(List<Application> apps, File file) {
        if (apps != null && catalog == null) {
            throw new IllegalStateException("No se puede registrar un ACES sin catálogo cargado");
        }
        boolean changed = apps != applications;
        applications = apps;
        acesFile = apps != null ? file : null;
        if (changed) {
            results = null;
            fire(resultsInvalidatedListeners);
        }
        fire(stateListeners);
    }

    /**
     * Descarta el ACES cargado y sus resultados, conservando el catálogo. Sirve
     * para cambiar de ACES sin que quede nada del anterior. No hace nada si no
     * hay un ACES cargado.
     */
    public void discardAces() {
        if (applications == null) return;
        applications = null;
        acesFile = null;
        results = null;
        fire(acesDiscardedListeners);
        fire(resultsInvalidatedListeners);
        fire(stateListeners);
    }

    public List<Application> getApplications() { return applications; }

    public File getAcesFile() { return acesFile; }

    public boolean hasAces() { return applications != null; }

    // ── Resultados ────────────────────────────────────────────────────────

    /** Registra los resultados de la última auditoría, agrupados por línea de producto. */
    public void setResults(Map<String, List<ComparisonResult>> newResults) {
        results = newResults;
        fire(stateListeners);
    }

    /** @return resultados de la última auditoría del ACES cargado, o {@code null} */
    public Map<String, List<ComparisonResult>> getResults() { return results; }

    /** Descarta los resultados y avisa a los oyentes, sin tocar los archivos cargados. */
    public void invalidateResults() {
        results = null;
        fire(resultsInvalidatedListeners);
        fire(stateListeners);
    }

    // ── Permisos ──────────────────────────────────────────────────────────

    /** @return {@code true} si se puede empezar a cargar un ACES: hay catálogo y ninguna operación en curso */
    public boolean canLoadAces() {
        return !operationInProgress && catalog != null;
    }

    /** @return {@code true} si se puede auditar: hay catálogo y ACES, y ninguna operación en curso */
    public boolean canRun() {
        return !operationInProgress && catalog != null && applications != null;
    }

    // ── Utilidades ────────────────────────────────────────────────────────

    private static void fire(List<Runnable> listeners) {
        // Copia: un oyente podría registrar otro mientras se avisa
        for (Runnable listener : new ArrayList<>(listeners)) {
            listener.run();
        }
    }
}
