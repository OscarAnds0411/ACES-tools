package com.validador.aces.tests;

import java.math.BigDecimal;

import com.validador.aces.validation.ValueQuality;

/**
 * Clasificación de valores sospechosos (hardening 2, plan 008): errores de
 * Excel, celdas con solo símbolos y celdas con solo espacios invisibles. Un
 * valor con al menos una letra o un número es correcto.
 */
public final class ValueQualityTest {

    private ValueQualityTest() {}

    private static void expect(ValueQuality expected, Object value) {
        Assert.assertEquals(expected, ValueQuality.classify(value), "classify(" + visible(value) + ")");
    }

    private static String visible(Object value) {
        if (!(value instanceof String)) return String.valueOf(value);
        StringBuilder sb = new StringBuilder("\"");
        ((String) value).codePoints().forEach(cp -> {
            if (cp < 0x20 || cp > 0x7E) sb.append(String.format("\\u%04X", cp));
            else sb.appendCodePoint(cp);
        });
        return sb.append('"').toString();
    }

    public static void testExcelErrors_withSpacesAndAnyCase() {
        String[] errors = {"#NULL!", "#DIV/0!", "#VALUE!", "#REF!", "#NAME?", "#NUM!", "#N/A",
            "#GETTING_DATA", "#SPILL!", "#CALC!", "#FIELD!", "#BLOCKED!", "#UNKNOWN!", "#CONNECT!",
            "#BUSY!", "#PYTHON!"};
        for (String e : errors) {
            expect(ValueQuality.EXCEL_ERROR, e);
            expect(ValueQuality.EXCEL_ERROR, "  " + e + " ");
            expect(ValueQuality.EXCEL_ERROR, e.toLowerCase());
        }
        expect(ValueQuality.EXCEL_ERROR, "\u00A0#N/A\u00A0");
    }

    public static void testSymbolsOnly() {
        for (String s : new String[]{"-", "--", " . ", "*", "\u00B0", "+", "!", "?", "/", "- -", "#"}) {
            expect(ValueQuality.SYMBOLS_ONLY, s);
        }
    }

    public static void testInvisibleSpacesOnly() {
        for (String s : new String[]{"\u00A0", "\u00A0\u00A0", "\u200B", "\uFEFF", "\u3000", " \u00A0 ",
                "\u2007", "\u202F", "\u2060"}) {
            expect(ValueQuality.INVISIBLE_SPACES_ONLY, s);
        }
    }

    public static void testValuesWithLettersOrDigits_areOk() {
        for (String s : new String[]{"\u00BD", "-1", "A-1", "N/A", "TBD", "0", "2.5", "SUV", "#1", "\u00A0x",
                "5.3L", "Ñ"}) {
            expect(ValueQuality.OK, s);
        }
    }

    public static void testBlankOrNonText_isNotSuspicious() {
        // Vacío o solo espacios ASCII no es un valor sospechoso: es un faltante
        expect(ValueQuality.OK, null);
        expect(ValueQuality.OK, "");
        expect(ValueQuality.OK, "   ");
        expect(ValueQuality.OK, "\t");
        expect(ValueQuality.OK, 5);
        expect(ValueQuality.OK, new BigDecimal("-1"));
    }

    public static void testIsSuspicious_andLabels() {
        Assert.assertTrue(!ValueQuality.OK.isSuspicious(), "OK no es sospechoso");
        Assert.assertTrue(ValueQuality.EXCEL_ERROR.isSuspicious(), "Error de Excel es sospechoso");
        Assert.assertTrue(ValueQuality.SYMBOLS_ONLY.isSuspicious(), "Solo símbolos es sospechoso");
        Assert.assertTrue(ValueQuality.INVISIBLE_SPACES_ONLY.isSuspicious(), "Solo espacios invisibles es sospechoso");
        Assert.assertEquals("Error de Excel", ValueQuality.EXCEL_ERROR.getLabel(), "Etiqueta");
        Assert.assertEquals("Solo símbolos", ValueQuality.SYMBOLS_ONLY.getLabel(), "Etiqueta");
        Assert.assertEquals("Solo espacios invisibles", ValueQuality.INVISIBLE_SPACES_ONLY.getLabel(), "Etiqueta");
    }

    public static void testDisplay_showsCodeOrSymbolsOrCodePoints() {
        Assert.assertEquals("#N/A", ValueQuality.display(" #N/A "), "Error de Excel sin espacios en los extremos");
        Assert.assertEquals("-", ValueQuality.display("  -  "), "Símbolos sin espacios en los extremos");
        Assert.assertEquals("U+00A0", ValueQuality.display(" \u00A0 "), "Espacio invisible por su código");
        Assert.assertEquals("U+00A0 U+00A0", ValueQuality.display("\u00A0\u00A0"), "Varios espacios invisibles");
        Assert.assertEquals("SUV", ValueQuality.display("SUV"), "Un valor correcto se muestra tal cual");
        String many = new String(new char[50]).replace('\0', '\u00A0');
        Assert.assertTrue(ValueQuality.display(many).endsWith("…") && ValueQuality.display(many).length() < 100,
            "Muchos espacios invisibles se recortan: " + ValueQuality.display(many));
    }
}
