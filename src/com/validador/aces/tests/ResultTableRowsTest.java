package com.validador.aces.tests;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import com.validador.aces.comparison.Comparator;
import com.validador.aces.gui.ResultTableRows;
import com.validador.aces.models.Application;
import com.validador.aces.models.Attribute;
import com.validador.aces.models.AttributeRequirement;
import com.validador.aces.models.Catalog;
import com.validador.aces.models.ComparisonResult;
import com.validador.aces.models.ProductLine;

/**
 * Filas de la tabla de resultados (hardening 2, plan 009): faltantes, valores
 * sospechosos y sin clasificar, en el orden de las aplicaciones y con el tope de
 * filas de la Configuración. La clase no usa Swing.
 */
public final class ResultTableRowsTest {

    private ResultTableRowsTest() {}

    private static List<ComparisonResult> results() {
        Catalog cat = new Catalog("CAT", "Catálogo");
        ProductLine line = new ProductLine("1", "Linea", null, null, null);
        line.addAttribute(new Attribute("A", "A", AttributeRequirement.REQUIRED));
        line.addAttribute(new Attribute("B", "B", AttributeRequirement.REQUIRED));
        line.addAttribute(new Attribute("C", "C", AttributeRequirement.OPTIONAL));
        cat.addProductLine(line);
        List<Application> apps = new ArrayList<>();
        apps.add(app("2001", "linea", "A", "#N/A", "B", "b"));      // error de Excel en A
        apps.add(app("2002", "Linea", "B", "-"));                  // A faltante, "-" en B
        apps.add(app("2003", "Otra cosa", "A", "a"));              // sin clasificar
        apps.add(app("2004", "Linea", "A", "a", "B", "\u00A0", "C", "-"));   // espacio invisible en B
        apps.add(app("2005", "Linea", "A", "a", "B", "b"));        // sin hallazgos
        return new Comparator("test").compareAll(apps, cat);
    }

    private static Application app(String year, String product, String... keyValues) {
        Application a = new Application("Ford", "F-150", year, product);
        for (int i = 0; i + 1 < keyValues.length; i += 2) a.setAttributeValue(keyValues[i], keyValues[i + 1]);
        return a;
    }

    private static List<String> row(Object[] cells) {
        List<String> out = new ArrayList<>();
        for (Object c : cells) out.add(String.valueOf(c));
        return out;
    }

    public static void testRows_contentAndOrder() {
        ResultTableRows t = ResultTableRows.build(results(), 1_000);
        List<Object[]> rows = t.getRows();
        Assert.assertEquals(5, rows.size(), "Cinco filas: 3 sospechosas, 1 faltante y 1 sin clasificar");
        Assert.assertEquals(Arrays.asList("Ford F-150 2001", "Linea", "A", "Error de Excel (#N/A)"), row(rows.get(0)),
            "Error de Excel: línea del catálogo y el código en el estado");
        Assert.assertEquals(Arrays.asList("Ford F-150 2002", "Linea", "A", "Faltante"), row(rows.get(1)),
            "Faltante antes que los sospechosos de la misma aplicación");
        Assert.assertEquals(Arrays.asList("Ford F-150 2002", "Linea", "B", "Solo símbolos (-)"), row(rows.get(2)),
            "Solo símbolos");
        Assert.assertEquals(Arrays.asList("Ford F-150 2003", "Otra cosa", "-", "Sin clasificar"), row(rows.get(3)),
            "Sin clasificar: el Product del ACES");
        Assert.assertEquals(Arrays.asList("Ford F-150 2004", "Linea", "B", "Solo espacios invisibles"), row(rows.get(4)),
            "Solo espacios invisibles (el opcional C no se revisa)");
    }

    public static void testCounts_byKind() {
        ResultTableRows t = ResultTableRows.build(results(), 1_000);
        Assert.assertEquals(1, t.getMissingCount(), "Faltantes");
        Assert.assertEquals(3, t.getSuspiciousCount(), "Valores sospechosos");
        Assert.assertEquals(1, t.getUnclassifiedCount(), "Sin clasificar");
        Assert.assertEquals(5, t.getTotalCount(), "Total de registros");
        Assert.assertTrue(!t.isTruncated(), "Sin recorte");
    }

    public static void testMaxRows_capsRowsButNotCounts() {
        ResultTableRows t = ResultTableRows.build(results(), 2);
        Assert.assertEquals(2, t.getRows().size(), "Solo el máximo de filas");
        Assert.assertEquals("Error de Excel (#N/A)", t.getRows().get(0)[3], "Las primeras, en orden");
        Assert.assertEquals(5, t.getTotalCount(), "Los conteos no se recortan");
        Assert.assertTrue(t.isTruncated(), "Indica que hay más de las mostradas");
    }

    public static void testStatusKinds() {
        Assert.assertTrue(ResultTableRows.isSuspiciousStatus("Error de Excel (#N/A)"), "Error de Excel");
        Assert.assertTrue(ResultTableRows.isSuspiciousStatus("Solo símbolos (-)"), "Solo símbolos");
        Assert.assertTrue(ResultTableRows.isSuspiciousStatus("Solo espacios invisibles"), "Espacios invisibles");
        Assert.assertTrue(!ResultTableRows.isSuspiciousStatus(ResultTableRows.STATUS_MISSING), "Faltante");
        Assert.assertTrue(!ResultTableRows.isSuspiciousStatus(ResultTableRows.STATUS_UNCLASSIFIED), "Sin clasificar");
        Assert.assertTrue(!ResultTableRows.isSuspiciousStatus(null), "null");
    }

    public static void testEmpty_noRows() {
        ResultTableRows t = ResultTableRows.build(new ArrayList<>(), 10);
        Assert.assertEquals(0, t.getRows().size(), "Sin filas");
        Assert.assertEquals(0, t.getTotalCount(), "Sin registros");
    }
}
