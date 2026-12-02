package com.validador.aces.tests;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

import com.validador.aces.comparison.BatchSummary;
import com.validador.aces.comparison.Comparator;
import com.validador.aces.comparison.ResultGrouping;
import com.validador.aces.models.Application;
import com.validador.aces.models.Attribute;
import com.validador.aces.models.AttributeRequirement;
import com.validador.aces.models.Catalog;
import com.validador.aces.models.ComparisonResult;
import com.validador.aces.models.ProductLine;
import com.validador.aces.reporting.ExcelReportGenerator;
import com.validador.aces.reporting.Report;
import com.validador.aces.reporting.ReportSection;

/**
 * Métricas del lote (hardening 2, plan 007): la pantalla y el reporte usan
 * {@link BatchSummary}, y sus cuatro categorías (100 %, con faltantes, sin
 * clasificar, sin requeridos) suman el total.
 */
public final class BatchSummaryTest {

    private BatchSummaryTest() {}

    /** Lote con 2 al 100 %, 1 con faltante, 1 sin requeridos (N/A) y 1 sin clasificar. */
    private static Map<String, List<ComparisonResult>> mixedBatch() {
        Catalog cat = new Catalog("CAT", "Catálogo");
        ProductLine req = new ProductLine("1", "Con requeridos", null, null, null);
        req.addAttribute(new Attribute("A", "A", AttributeRequirement.REQUIRED));
        req.addAttribute(new Attribute("B", "B", AttributeRequirement.REQUIRED));
        cat.addProductLine(req);
        ProductLine noReq = new ProductLine("2", "Sin requeridos", null, null, null);
        noReq.addAttribute(new Attribute("A", "A", AttributeRequirement.OPTIONAL));
        cat.addProductLine(noReq);

        List<Application> apps = new ArrayList<>();
        apps.add(app("Con requeridos", "A", "1", "B", "2"));
        apps.add(app("con requeridos ", "A", "1", "B", "2"));
        apps.add(app("Con requeridos", "A", "1"));            // B faltante → 50 %
        apps.add(app("Sin requeridos", "A", "1"));            // N/A
        apps.add(app("Producto desconocido", "A", "1"));      // sin clasificar
        return ResultGrouping.byProductLine(new Comparator("test").compareAll(apps, cat));
    }

    private static Application app(String product, String... keyValues) {
        Application a = new Application("Make", "Model", "2000", product);
        for (int i = 0; i + 1 < keyValues.length; i += 2) a.setAttributeValue(keyValues[i], keyValues[i + 1]);
        return a;
    }

    public static void testMixedBatch_countsAddUpToTotal() {
        BatchSummary s = BatchSummary.of(mixedBatch());
        Assert.assertEquals(5, s.getTotal(), "Total de aplicaciones");
        Assert.assertEquals(2, s.getFullCompliance(), "Al 100 %");
        Assert.assertEquals(1, s.getWithMissing(), "Con faltantes");
        Assert.assertEquals(1, s.getUnclassified(), "Sin clasificar");
        Assert.assertEquals(1, s.getNotApplicable(), "Sin requeridos (N/A)");
        Assert.assertEquals(s.getTotal(),
            s.getFullCompliance() + s.getWithMissing() + s.getUnclassified() + s.getNotApplicable(),
            "Las cuatro categorías suman el total");
        Assert.assertEquals(3, s.getProductLines(), "Líneas auditadas (grupos)");
    }

    public static void testMixedBatch_averageOnlyClassifiedWithRequired() {
        BatchSummary s = BatchSummary.of(mixedBatch());
        Assert.assertTrue(s.hasAverageCompliance(), "Hay promedio");
        // (100 + 100 + 50) / 3: ni la N/A ni la sin clasificar cuentan
        Assert.assertEquals(250.0 / 3, s.getAverageCompliance(), 1e-9, "Promedio");
        Assert.assertEquals(String.format("%.1f%%", 250.0 / 3), s.getAverageComplianceLabel(), "Etiqueta");
    }

    public static void testEmptyBatch_zerosAndNoAverage() {
        BatchSummary s = BatchSummary.of(Collections.emptyMap());
        Assert.assertEquals(0, s.getTotal(), "Total");
        Assert.assertEquals(0, s.getFullCompliance() + s.getWithMissing() + s.getUnclassified()
            + s.getNotApplicable(), "Sin categorías");
        Assert.assertTrue(!s.hasAverageCompliance(), "Sin promedio");
        Assert.assertEquals("N/A", s.getAverageComplianceLabel(), "Promedio N/A");
        Assert.assertEquals(0, s.getProductLines(), "Sin líneas");
    }

    /** Valores sospechosos (plan 008): se cuentan aparte y no cambian las categorías. */
    public static void testSuspiciousValues_countedSeparately() {
        Map<String, List<ComparisonResult>> batch = mixedBatchWithSuspicious();
        BatchSummary s = BatchSummary.of(batch);
        Assert.assertEquals(2, s.getSuspiciousApplications(), "Dos aplicaciones con valores sospechosos");
        Assert.assertEquals(3, s.getSuspiciousCells(), "Tres celdas sospechosas en total");
        Assert.assertEquals(4, s.getFullCompliance(), "Las sospechosas cuentan como al 100 %");
        Assert.assertEquals(s.getTotal(),
            s.getFullCompliance() + s.getWithMissing() + s.getUnclassified() + s.getNotApplicable(),
            "Las cuatro categorías siguen sumando el total");
        Assert.assertEquals(0, BatchSummary.of(mixedBatch()).getSuspiciousCells(), "Sin sospechosos → 0");
    }

    /** {@link #mixedBatch()} más una aplicación con "#N/A" y otra con "-" y un espacio de no separación. */
    private static Map<String, List<ComparisonResult>> mixedBatchWithSuspicious() {
        Catalog cat = new Catalog("CAT", "Catálogo");
        ProductLine req = new ProductLine("1", "Con requeridos", null, null, null);
        req.addAttribute(new Attribute("A", "A", AttributeRequirement.REQUIRED));
        req.addAttribute(new Attribute("B", "B", AttributeRequirement.REQUIRED));
        cat.addProductLine(req);
        ProductLine noReq = new ProductLine("2", "Sin requeridos", null, null, null);
        noReq.addAttribute(new Attribute("A", "A", AttributeRequirement.OPTIONAL));
        cat.addProductLine(noReq);

        List<Application> apps = new ArrayList<>();
        apps.add(app("Con requeridos", "A", "1", "B", "2"));
        apps.add(app("con requeridos ", "A", "1", "B", "2"));
        apps.add(app("Con requeridos", "A", "1"));
        apps.add(app("Sin requeridos", "A", "-"));            // N/A: un opcional no se revisa
        apps.add(app("Producto desconocido", "A", "1"));
        apps.add(app("Con requeridos", "A", "#N/A", "B", "2"));
        apps.add(app("Con requeridos", "A", "-", "B", "\u00A0"));
        return ResultGrouping.byProductLine(new Comparator("test").compareAll(apps, cat));
    }

    public static void testNullBatch_throws() {
        Assert.assertThrows(IllegalArgumentException.class, () -> BatchSummary.of(null), "null no se acepta");
    }

    public static void testReportSummary_matchesBatchSummary() {
        Map<String, List<ComparisonResult>> batch = mixedBatch();
        BatchSummary s = BatchSummary.of(batch);
        Report report = new ExcelReportGenerator().generateBatchReport(batch);
        ReportSection summary = report.findSectionByTitle("Resumen Ejecutivo");
        Assert.assertNotNull(summary, "El reporte tiene resumen");
        Assert.assertEquals(String.valueOf(s.getTotal()), value(summary, "Total de aplicaciones auditadas"), "Total");
        Assert.assertEquals(String.valueOf(s.getFullCompliance()), value(summary, "Aplicaciones con 100% compliance"),
            "100 %");
        Assert.assertEquals(String.valueOf(s.getWithMissing()), value(summary, "Aplicaciones con atributos faltantes"),
            "Con faltantes");
        Assert.assertEquals(String.valueOf(s.getUnclassified()),
            value(summary, "Aplicaciones sin clasificar (producto no hallado)"), "Sin clasificar");
        Assert.assertEquals(String.valueOf(s.getNotApplicable()),
            value(summary, "Aplicaciones sin atributos requeridos (N/A)"), "N/A");
        Assert.assertEquals(String.valueOf(s.getProductLines()), value(summary, "Lineas de producto auditadas"),
            "Líneas");
        Assert.assertEquals(s.getAverageComplianceLabel(),
            value(summary, "Compliance promedio (clasificadas, con requisitos)"), "Promedio");
    }

    public static void testReportSummary_showsSuspiciousCounts() {
        Map<String, List<ComparisonResult>> batch = mixedBatchWithSuspicious();
        BatchSummary s = BatchSummary.of(batch);
        ReportSection summary = new ExcelReportGenerator().generateBatchReport(batch)
            .findSectionByTitle("Resumen Ejecutivo");
        Assert.assertEquals(String.valueOf(s.getSuspiciousApplications()),
            value(summary, "Aplicaciones con valores sospechosos en requeridos (no afectan el compliance)"),
            "Aplicaciones con valores sospechosos");
        Assert.assertEquals(String.valueOf(s.getSuspiciousCells()),
            value(summary, "Celdas con valores sospechosos en requeridos"), "Celdas sospechosas");
    }

    private static String value(ReportSection section, String metric) {
        for (List<String> row : section.getRows()) {
            if (metric.equals(row.get(0))) return row.get(1);
        }
        throw new AssertionError("El resumen no tiene la fila '" + metric + "'");
    }
}
