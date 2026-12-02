package com.validador.aces.comparison;

import java.util.List;
import java.util.Map;

import com.validador.aces.models.ComparisonResult;
import com.validador.aces.models.ValidationError;
import com.validador.aces.validation.AttributeValidator;

/**
 * Métricas de un lote de resultados, las mismas para la pantalla y para el
 * reporte. Cada aplicación cae en exactamente una de cuatro categorías, así que
 * suman el total:
 * <ul>
 *   <li><b>Sin clasificar</b>: su producto no está en el catálogo (advertencia
 *       {@link AttributeValidator#PRODUCT_LINE_NOT_FOUND}).</li>
 *   <li><b>Sin requeridos (N/A)</b>: clasificada, pero su línea no tiene
 *       atributos requeridos.</li>
 *   <li><b>Con faltantes</b>: clasificada, con requeridos y al menos uno faltante.</li>
 *   <li><b>100 %</b>: clasificada, con requeridos y sin faltantes.</li>
 * </ul>
 * El compliance promedio solo cuenta las clasificadas con requeridos; sin
 * ninguna, es "N/A". Los valores sospechosos en requeridos (errores de Excel,
 * solo símbolos, solo espacios invisibles) se cuentan aparte: esas celdas valen
 * como presentes.
 */
public final class BatchSummary {

    private final int total;
    private final int fullCompliance;
    private final int withMissing;
    private final int unclassified;
    private final int notApplicable;
    private final int productLines;
    private final int complianceCounted;
    private final double complianceSum;
    private final int suspiciousApplications;
    private final int suspiciousCells;

    private BatchSummary(int total, int fullCompliance, int withMissing, int unclassified,
                         int notApplicable, int productLines, int complianceCounted, double complianceSum,
                         int suspiciousApplications, int suspiciousCells) {
        this.total = total;
        this.fullCompliance = fullCompliance;
        this.withMissing = withMissing;
        this.unclassified = unclassified;
        this.notApplicable = notApplicable;
        this.productLines = productLines;
        this.complianceCounted = complianceCounted;
        this.complianceSum = complianceSum;
        this.suspiciousApplications = suspiciousApplications;
        this.suspiciousCells = suspiciousCells;
    }

    /**
     * @param resultsByProductLine resultados agrupados por línea (ver {@link ResultGrouping})
     * @return las métricas del lote
     * @throws IllegalArgumentException si el mapa es null
     */
    public static BatchSummary of(Map<String, List<ComparisonResult>> resultsByProductLine) {
        if (resultsByProductLine == null) {
            throw new IllegalArgumentException("resultsByProductLine no puede ser null");
        }
        int total = 0, full = 0, missing = 0, unclassified = 0, notApplicable = 0, counted = 0;
        int suspiciousApps = 0, suspiciousCells = 0;
        double sum = 0.0;
        for (List<ComparisonResult> group : resultsByProductLine.values()) {
            for (ComparisonResult r : group) {
                total++;
                int suspicious = countSuspiciousValues(r);
                if (suspicious > 0) {
                    suspiciousApps++;
                    suspiciousCells += suspicious;
                }
                if (isUnclassified(r)) {
                    unclassified++;
                } else if (!r.isApplicable()) {
                    notApplicable++;
                } else {
                    sum += r.getCompliancePercentage();
                    counted++;
                    if (r.getInvalidAttributes() > 0) missing++;
                    else full++;
                }
            }
        }
        return new BatchSummary(total, full, missing, unclassified, notApplicable,
            resultsByProductLine.size(), counted, sum, suspiciousApps, suspiciousCells);
    }

    /** @return cuántas advertencias de valor sospechoso (en atributos requeridos) tiene el resultado */
    public static int countSuspiciousValues(ComparisonResult result) {
        int count = 0;
        for (ValidationError warning : result.getWarnings()) {
            if (AttributeValidator.qualityOf(warning.getCode()) != null) count++;
        }
        return count;
    }

    /** @return true si el producto de la aplicación no se encontró en el catálogo */
    public static boolean isUnclassified(ComparisonResult result) {
        for (ValidationError warning : result.getWarnings()) {
            if (AttributeValidator.PRODUCT_LINE_NOT_FOUND.equals(warning.getCode())) return true;
        }
        return false;
    }

    /** @return aplicaciones auditadas */
    public int getTotal() { return total; }

    /** @return clasificadas, con requeridos y sin faltantes */
    public int getFullCompliance() { return fullCompliance; }

    /** @return clasificadas, con requeridos y al menos uno faltante */
    public int getWithMissing() { return withMissing; }

    /** @return aplicaciones cuyo producto no está en el catálogo */
    public int getUnclassified() { return unclassified; }

    /** @return clasificadas cuya línea no tiene atributos requeridos (N/A) */
    public int getNotApplicable() { return notApplicable; }

    /** @return líneas de producto (grupos) del lote */
    public int getProductLines() { return productLines; }

    /** @return true si hay al menos una aplicación clasificada con requeridos */
    public boolean hasAverageCompliance() { return complianceCounted > 0; }

    /** @return compliance promedio de las clasificadas con requeridos (0 si no hay ninguna) */
    public double getAverageCompliance() {
        return complianceCounted == 0 ? 0.0 : complianceSum / complianceCounted;
    }

    /** @return el promedio con un decimal (ej. "87.5%"), o "N/A" si no hay ninguna clasificada con requeridos */
    public String getAverageComplianceLabel() {
        return hasAverageCompliance() ? String.format("%.1f%%", getAverageCompliance()) : "N/A";
    }

    /**
     * @return aplicaciones con al menos un valor sospechoso en un atributo requerido
     *         (cuentan como presentes: no cambian las categorías ni el compliance)
     */
    public int getSuspiciousApplications() { return suspiciousApplications; }

    /** @return celdas de atributos requeridos con un valor sospechoso, en todo el lote */
    public int getSuspiciousCells() { return suspiciousCells; }
}
