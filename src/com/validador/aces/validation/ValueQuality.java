package com.validador.aces.validation;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

/**
 * Calidad del valor de una celda que <b>tiene</b> contenido: si parece un dato
 * real o un valor sospechoso. Los sospechosos cuentan como presentes para el
 * compliance (no son faltantes), pero se informan aparte.
 *
 * <p>Reglas, en este orden:</p>
 * <ol>
 *   <li><b>Error de Excel</b>: el texto, sin espacios en los extremos (incluidos
 *       los invisibles) y sin distinguir mayúsculas, es uno de los códigos de
 *       error de Excel ({@code #N/A}, {@code #REF!}…). El archivo {@code .xlsx}
 *       guarda estos códigos en inglés aunque Excel en español muestre, por
 *       ejemplo, {@code #N/D}; una celda de error y una fórmula (BUSCARV) que da
 *       error llegan con ese texto.</li>
 *   <li><b>Solo espacios invisibles</b>: no queda nada al quitar los caracteres
 *       en blanco: espacios Unicode (U+00A0, U+2007, U+202F, U+3000…) y de ancho
 *       cero (U+200B, U+200C, U+200D, U+2060, U+FEFF).</li>
 *   <li><b>Solo símbolos</b>: lo que queda no tiene ninguna letra ni ningún
 *       número (en cualquier alfabeto), como {@code -}, {@code *}, {@code .} o
 *       {@code °}.</li>
 *   <li>Si no, el valor es correcto: {@code N/A}, {@code TBD}, {@code -1},
 *       {@code ½} o {@code A-1} no se marcan.</li>
 * </ol>
 *
 * <p>Un valor vacío o con solo espacios ASCII no es sospechoso: es un faltante y
 * así lo trata {@code Attribute.isSatisfiedBy}. Los valores que no son texto
 * (números, por ejemplo) son correctos.</p>
 */
public enum ValueQuality {

    OK("Valor correcto"),
    EXCEL_ERROR("Error de Excel"),
    SYMBOLS_ONLY("Solo símbolos"),
    INVISIBLE_SPACES_ONLY("Solo espacios invisibles");

    /** Códigos de error de Excel, como se guardan en el archivo. */
    public static final List<String> EXCEL_ERROR_CODES = Collections.unmodifiableList(Arrays.asList(
        "#NULL!", "#DIV/0!", "#VALUE!", "#REF!", "#NAME?", "#NUM!", "#N/A", "#GETTING_DATA",
        "#SPILL!", "#CALC!", "#FIELD!", "#BLOCKED!", "#UNKNOWN!", "#CONNECT!", "#BUSY!", "#PYTHON!"));

    /** Máximo de códigos que muestra {@link #display(Object)} para espacios invisibles. */
    private static final int MAX_CODES_SHOWN = 8;

    private final String label;

    ValueQuality(String label) {
        this.label = label;
    }

    /** @return nombre para el usuario (ej. "Error de Excel") */
    public String getLabel() {
        return label;
    }

    /** @return {@code true} salvo para {@link #OK} */
    public boolean isSuspicious() {
        return this != OK;
    }

    /**
     * Clasifica un valor según las reglas de la clase.
     *
     * @param value valor de la celda (normalmente el texto leído del Excel)
     * @return la calidad del valor; {@link #OK} si es null, vacío, de solo espacios
     *         ASCII o no es texto
     */
    public static ValueQuality classify(Object value) {
        if (!(value instanceof String)) return OK;
        String text = (String) value;
        if (text.trim().isEmpty()) return OK;      // faltante, no sospechoso

        String core = stripBlanks(text);
        if (core.isEmpty()) return INVISIBLE_SPACES_ONLY;
        String upper = core.toUpperCase(Locale.ROOT);
        for (String code : EXCEL_ERROR_CODES) {
            if (code.equals(upper)) return EXCEL_ERROR;
        }
        for (int i = 0; i < core.length(); ) {
            int cp = core.codePointAt(i);
            if (isLetterOrNumber(cp)) return OK;
            i += Character.charCount(cp);
        }
        return SYMBOLS_ONLY;
    }

    /**
     * Valor para mostrar en la tabla y el reporte: los errores de Excel y los
     * símbolos sin espacios en los extremos, y los espacios invisibles por su
     * código ({@code U+00A0 U+00A0}), porque no se ven. Un valor correcto se
     * muestra tal cual.
     */
    public static String display(Object value) {
        if (value == null) return "";
        String text = value.toString();
        ValueQuality quality = classify(value);
        if (quality == INVISIBLE_SPACES_ONLY) {
            StringBuilder sb = new StringBuilder();
            int shown = 0;
            String trimmed = text.trim();
            for (int i = 0; i < trimmed.length(); ) {
                int cp = trimmed.codePointAt(i);
                i += Character.charCount(cp);
                if (shown == MAX_CODES_SHOWN) {
                    sb.append(" …");
                    break;
                }
                if (shown > 0) sb.append(' ');
                sb.append(String.format("U+%04X", cp));
                shown++;
            }
            return sb.toString();
        }
        return quality.isSuspicious() ? stripBlanks(text) : text;
    }

    /** Quita los caracteres en blanco (ASCII y Unicode, incluidos los de ancho cero) de los extremos. */
    private static String stripBlanks(String text) {
        int start = 0, end = text.length();
        while (start < end) {
            int cp = text.codePointAt(start);
            if (!isBlank(cp)) break;
            start += Character.charCount(cp);
        }
        while (end > start) {
            int cp = text.codePointBefore(end);
            if (!isBlank(cp)) break;
            end -= Character.charCount(cp);
        }
        return text.substring(start, end);
    }

    private static boolean isBlank(int cp) {
        return Character.isWhitespace(cp) || Character.isSpaceChar(cp)
            || cp == 0x200B || cp == 0x200C || cp == 0x200D || cp == 0x2060 || cp == 0xFEFF;
    }

    private static boolean isLetterOrNumber(int cp) {
        if (Character.isLetter(cp)) return true;
        int type = Character.getType(cp);
        return type == Character.DECIMAL_DIGIT_NUMBER || type == Character.LETTER_NUMBER
            || type == Character.OTHER_NUMBER;
    }
}
