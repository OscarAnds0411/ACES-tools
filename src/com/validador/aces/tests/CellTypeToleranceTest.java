package com.validador.aces.tests;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.Enumeration;
import java.util.List;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;
import java.util.zip.ZipOutputStream;

import org.dhatim.fastexcel.Workbook;
import org.dhatim.fastexcel.Worksheet;

import com.validador.aces.models.Attribute;
import com.validador.aces.models.AttributeRequirement;
import com.validador.aces.models.Catalog;
import com.validador.aces.models.ProductLine;
import com.validador.aces.parsers.ExcelApplicationParser;
import com.validador.aces.parsers.ExcelCatalogParser;
import com.validador.aces.parsers.ParseException;

/**
 * Lectura tolerante a tipos de celda (hardening 2, plan 005): el catálogo acepta
 * celdas numéricas y con fórmula (antes hacían fallar toda la carga con "Error
 * inesperado") y, si una fila no se puede leer, el mensaje dice dónde.
 * Construye sus propios .xlsx temporales.
 */
public final class CellTypeToleranceTest {

    private static final String[] HEADERS =
        {"Product ID", "Product Line", "Category", "Sub Category", "Attr1", "Attr2", "Attr3"};

    private CellTypeToleranceTest() {}

    // ── Catálogo con celdas numéricas y una fórmula ───────────────────────

    public static void testCatalog_numericAndFormulaCells_loadWithWarning() throws Exception {
        File tmp = File.createTempFile("tol_catalog_", ".xlsx");
        try {
            try (OutputStream os = new FileOutputStream(tmp)) {
                Workbook wb = new Workbook(os, "test", "1.0");
                Worksheet ws = wb.newWorksheet(ExcelCatalogParser.DEFAULT_SHEET_NAME);
                for (int c = 0; c < HEADERS.length; c++) ws.value(0, c, HEADERS[c]);
                // Fila 2: categoría numérica y una fórmula (sin valor calculado) en Attr2
                ws.value(1, 0, "1");
                ws.value(1, 1, "Brake Pad");
                ws.value(1, 2, 100);
                ws.value(1, 3, "Sub");
                ws.value(1, 4, "Required");
                ws.formula(1, 5, "IF(1=1,\"Required\",\"Optional\")");
                ws.value(1, 6, "Optional");
                // Fila 3: nombre de línea y subcategoría numéricos
                ws.value(2, 0, "2");
                ws.value(2, 1, 12345);
                ws.value(2, 2, "Cat");
                ws.value(2, 3, 7);
                ws.value(2, 4, "Optional");
                ws.value(2, 5, "Required");
                ws.value(2, 6, "Not Required");
                wb.finish();
            }

            ExcelCatalogParser parser = new ExcelCatalogParser();
            Catalog catalog = parser.parse(tmp);

            Assert.assertEquals(2, catalog.getProductLineCount(), "Se cargan las dos líneas");
            ProductLine brake = catalog.findProductByName("Brake Pad");
            Assert.assertNotNull(brake, "Existe la línea 'Brake Pad'");
            Assert.assertEquals("100", brake.getCategory(), "La categoría numérica se lee como texto");
            Assert.assertEquals(AttributeRequirement.REQUIRED, attr(brake, "Attr1").getRequirement(), "Attr1");
            Assert.assertEquals(AttributeRequirement.NOT_REQUIRED, attr(brake, "Attr2").getRequirement(),
                "Una fórmula sin valor calculado se trata como Not Required");
            Assert.assertEquals(AttributeRequirement.OPTIONAL, attr(brake, "Attr3").getRequirement(), "Attr3");

            ProductLine numeric = catalog.findProductByName("12345");
            Assert.assertNotNull(numeric, "El nombre de línea numérico se lee como texto");
            Assert.assertEquals("7", numeric.getSubCategory(), "La subcategoría numérica se lee como texto");
            Assert.assertEquals(AttributeRequirement.REQUIRED, attr(numeric, "Attr2").getRequirement(),
                "La línea numérica conserva sus requisitos");

            List<String> warnings = parser.getWarnings();
            Assert.assertEquals(1, warnings.size(), "Un aviso (la fórmula): " + warnings);
            String w = warnings.get(0);
            Assert.assertTrue(w.contains("fórmula") && w.contains("Brake Pad") && w.contains("Attr2"),
                "El aviso dice que es una fórmula, la línea y el atributo: " + w);
        } finally {
            tmp.delete();
        }
    }

    public static void testCatalog_numericHeader_isAttributeName() throws Exception {
        File tmp = File.createTempFile("tol_header_", ".xlsx");
        try {
            try (OutputStream os = new FileOutputStream(tmp)) {
                Workbook wb = new Workbook(os, "test", "1.0");
                Worksheet ws = wb.newWorksheet(ExcelCatalogParser.DEFAULT_SHEET_NAME);
                String[] head = {"Product ID", "Product Line", "Category", "Sub Category", "Attr1"};
                for (int c = 0; c < head.length; c++) ws.value(0, c, head[c]);
                ws.value(0, 5, 2024);
                String[] row = {"1", "Prod", "Cat", "Sub", "Optional", "Required"};
                for (int c = 0; c < row.length; c++) ws.value(1, c, row[c]);
                wb.finish();
            }
            ProductLine pl = new ExcelCatalogParser().parse(tmp).findProductByName("Prod");
            Assert.assertNotNull(pl, "La línea existe");
            Assert.assertEquals(AttributeRequirement.REQUIRED, attr(pl, "2024").getRequirement(),
                "Un encabezado numérico es un atributo con ese nombre");
        } finally {
            tmp.delete();
        }
    }

    // ── Una fila ilegible: el mensaje dice dónde ──────────────────────────

    public static void testCatalog_unreadableRow_messageSaysWhere() throws Exception {
        File tmp = File.createTempFile("tol_bad_catalog_", ".xlsx");
        try {
            try (OutputStream os = new FileOutputStream(tmp)) {
                Workbook wb = new Workbook(os, "test", "1.0");
                Worksheet ws = wb.newWorksheet(ExcelCatalogParser.DEFAULT_SHEET_NAME);
                for (int c = 0; c < HEADERS.length; c++) ws.value(0, c, HEADERS[c]);
                String[] row = {"1", "Prod", "Cat", "Sub", "Required", "Optional", "Optional"};
                for (int c = 0; c < row.length; c++) ws.value(1, c, row[c]);
                ws.value(2, 0, "2");
                ws.value(2, 1, "Otra");
                ws.value(2, 4, 777);
                wb.finish();
            }
            corruptCellType(tmp, "E3");

            ParseException e = expectParseException(() -> new ExcelCatalogParser().parse(tmp));
            Assert.assertTrue(e.getMessage().contains("después de la fila 2"),
                "El mensaje dice dónde se dejó de poder leer: " + e.getMessage());
            Assert.assertTrue(e.getMessage().contains(ExcelCatalogParser.DEFAULT_SHEET_NAME),
                "El mensaje dice la hoja: " + e.getMessage());
        } finally {
            tmp.delete();
        }
    }

    public static void testAces_unreadableRow_messageSaysWhere() throws Exception {
        File tmp = File.createTempFile("tol_bad_aces_", ".xlsx");
        try {
            try (OutputStream os = new FileOutputStream(tmp)) {
                Workbook wb = new Workbook(os, "test", "1.0");
                Worksheet ws = wb.newWorksheet(ExcelApplicationParser.DEFAULT_SHEET_NAME);
                String[] head = {"Make", "Model", "Year", "Product", "Attr1"};
                for (int c = 0; c < head.length; c++) ws.value(0, c, head[c]);
                String[][] rows = {{"Ford", "F-150", "2020", "Prod", "v1"}, {"Ford", "F-150", "2021", "Prod", "v2"}};
                for (int r = 0; r < rows.length; r++) {
                    for (int c = 0; c < rows[r].length; c++) ws.value(r + 1, c, rows[r][c]);
                }
                ws.value(3, 0, "Ford");
                ws.value(3, 1, "F-150");
                ws.value(3, 2, "2022");
                ws.value(3, 3, "Prod");
                ws.value(3, 4, 777);
                wb.finish();
            }
            corruptCellType(tmp, "E4");

            ParseException e = expectParseException(() -> new ExcelApplicationParser().parse(tmp));
            Assert.assertTrue(e.getMessage().contains("después de la fila 3"),
                "El mensaje dice dónde se dejó de poder leer: " + e.getMessage());
            Assert.assertTrue(e.getMessage().contains(ExcelApplicationParser.DEFAULT_SHEET_NAME),
                "El mensaje dice la hoja: " + e.getMessage());
        } finally {
            tmp.delete();
        }
    }

    // ── Utilidades ────────────────────────────────────────────────────────

    private static Attribute attr(ProductLine pl, String name) {
        for (Attribute a : pl.getAttributes()) {
            if (a.getName().equals(name)) return a;
        }
        throw new AssertionError("No existe el atributo '" + name + "' en " + pl.getName());
    }

    private static ParseException expectParseException(Assert.ThrowingRunnable block) throws Exception {
        try {
            block.run();
        } catch (ParseException e) {
            return e;
        }
        throw new AssertionError("Se esperaba ParseException");
    }

    /**
     * Reescribe el .xlsx dándole a la celda {@code ref} de la primera hoja un tipo
     * desconocido ({@code t="x"}): fastexcel-reader no puede leer esa fila.
     */
    private static void corruptCellType(File xlsx, String ref) throws Exception {
        File tmp = new File(xlsx.getPath() + ".tmp");
        boolean found = false;
        try (ZipFile zip = new ZipFile(xlsx);
             ZipOutputStream out = new ZipOutputStream(new FileOutputStream(tmp))) {
            Enumeration<? extends ZipEntry> entries = zip.entries();
            while (entries.hasMoreElements()) {
                ZipEntry entry = entries.nextElement();
                byte[] data;
                try (InputStream in = zip.getInputStream(entry)) {
                    data = in.readAllBytes();
                }
                if (entry.getName().equals("xl/worksheets/sheet1.xml")) {
                    String xml = new String(data, StandardCharsets.UTF_8);
                    // <c r="E3" t="n"> → <c r="E3" t="x"> (fastexcel escribe el tipo explícito)
                    java.util.regex.Matcher m = java.util.regex.Pattern
                        .compile("<c r=\"" + ref + "\"( [^>]*?)? t=\"[^\"]*\"").matcher(xml);
                    found = m.find();
                    if (found) {
                        String cellStart = m.group().replaceFirst(" t=\"[^\"]*\"$", " t=\"x\"");
                        xml = xml.substring(0, m.start()) + cellStart + xml.substring(m.end());
                    }
                    data = xml.getBytes(StandardCharsets.UTF_8);
                }
                out.putNextEntry(new ZipEntry(entry.getName()));
                out.write(data);
                out.closeEntry();
            }
        }
        Files.move(tmp.toPath(), xlsx.toPath(), StandardCopyOption.REPLACE_EXISTING);
        if (!found) throw new AssertionError("No se encontró la celda " + ref + " en la hoja");
    }
}
