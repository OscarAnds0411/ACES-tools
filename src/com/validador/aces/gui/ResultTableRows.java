package com.validador.aces.gui;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import com.validador.aces.comparison.BatchSummary;
import com.validador.aces.models.ComparisonResult;
import com.validador.aces.models.ValidationError;
import com.validador.aces.validation.AttributeValidator;
import com.validador.aces.validation.ValueQuality;

/**
 * Filas de la tabla de resultados: una por atributo requerido faltante, una por
 * valor sospechoso en un requerido y una por aplicación sin clasificar, en el
 * orden de las aplicaciones (dentro de cada una, primero los faltantes). Columnas:
 * Aplicación, Línea de Producto, Atributo, Estado.
 *
 * <p>Respeta el máximo de filas de la Configuración, pero los conteos son del
 * lote completo. No usa Swing, para poder probarse sin interfaz.</p>
 */
public final class ResultTableRows {

    /** Estado de un atributo requerido faltante. */
    public static final String STATUS_MISSING = "Faltante";
    /** Estado de una aplicación cuyo producto no está en el catálogo. */
    public static final String STATUS_UNCLASSIFIED = "Sin clasificar";

    private final List<Object[]> rows;
    private final int missingCount;
    private final int suspiciousCount;
    private final int unclassifiedCount;

    private ResultTableRows(List<Object[]> rows, int missingCount, int suspiciousCount, int unclassifiedCount) {
        this.rows = Collections.unmodifiableList(rows);
        this.missingCount = missingCount;
        this.suspiciousCount = suspiciousCount;
        this.unclassifiedCount = unclassifiedCount;
    }

    /**
     * @param results resultados de la auditoría, en el orden del ACES
     * @param maxRows máximo de filas a devolver
     */
    public static ResultTableRows build(List<ComparisonResult> results, int maxRows) {
        List<Object[]> rows = new ArrayList<>();
        int missing = 0, suspicious = 0, unclassified = 0;
        for (ComparisonResult r : results) {
            if (BatchSummary.isUnclassified(r)) {
                unclassified++;
                add(rows, maxRows, r.getApplicationName(),
                    r.getProductName() != null ? r.getProductName() : "-", "-", STATUS_UNCLASSIFIED);
                continue;
            }
            for (ValidationError err : r.getErrors()) {
                if (!AttributeValidator.MISSING_REQUIRED_ATTRIBUTE.equals(err.getCode())) continue;
                missing++;
                add(rows, maxRows, r.getApplicationName(), orDash(err.getProductLine()),
                    orDash(err.getAttributeName()), STATUS_MISSING);
            }
            for (ValidationError w : r.getWarnings()) {
                ValueQuality quality = AttributeValidator.qualityOf(w.getCode());
                if (quality == null) continue;
                suspicious++;
                add(rows, maxRows, r.getApplicationName(), orDash(w.getProductLine()),
                    orDash(w.getAttributeName()), status(quality, w.getInvalidValue()));
            }
        }
        return new ResultTableRows(rows, missing, suspicious, unclassified);
    }

    /**
     * Estado de un valor sospechoso: "Error de Excel (#N/A)", "Solo símbolos (-)"
     * o "Solo espacios invisibles" (estos no se ven; el reporte trae su código).
     */
    static String status(ValueQuality quality, Object value) {
        if (quality == ValueQuality.INVISIBLE_SPACES_ONLY) return quality.getLabel();
        return quality.getLabel() + " (" + ValueQuality.display(value) + ")";
    }

    /** @return true si el estado es el de un valor sospechoso (para colorearlo aparte) */
    public static boolean isSuspiciousStatus(String status) {
        if (status == null) return false;
        for (ValueQuality q : ValueQuality.values()) {
            if (q.isSuspicious() && status.startsWith(q.getLabel())) return true;
        }
        return false;
    }

    private static void add(List<Object[]> rows, int maxRows, Object... cells) {
        if (rows.size() < maxRows) rows.add(cells);
    }

    private static String orDash(String s) {
        return s != null ? s : "-";
    }

    /** @return filas a mostrar (como mucho {@code maxRows}) */
    public List<Object[]> getRows() { return rows; }

    /** @return atributos requeridos faltantes en todo el lote */
    public int getMissingCount() { return missingCount; }

    /** @return valores sospechosos en requeridos en todo el lote */
    public int getSuspiciousCount() { return suspiciousCount; }

    /** @return aplicaciones sin clasificar en todo el lote */
    public int getUnclassifiedCount() { return unclassifiedCount; }

    /** @return registros del lote (faltantes + sospechosos + sin clasificar) */
    public int getTotalCount() { return missingCount + suspiciousCount + unclassifiedCount; }

    /** @return true si hay más registros que filas mostradas */
    public boolean isTruncated() { return getTotalCount() > rows.size(); }
}
