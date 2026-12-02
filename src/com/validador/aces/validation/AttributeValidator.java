package com.validador.aces.validation;

import java.util.ArrayList;
import java.util.List;

import com.validador.aces.models.Application;
import com.validador.aces.models.Attribute;
import com.validador.aces.models.Catalog;
import com.validador.aces.models.ErrorSeverity;
import com.validador.aces.models.ProductLine;
import com.validador.aces.models.ValidationError;

/**
 * Validador principal del sistema: utiliza {@link ValidationSchema} para
 * detectar, a partir del catálogo real, los atributos requeridos ausentes
 * en una {@link Application}.
 *
 * <p>Si la línea de producto de la aplicación no existe en el catálogo, se
 * reporta una {@link ErrorSeverity#WARNING} indicando que la aplicación no
 * pudo clasificarse (en lugar de un {@code ERROR}, ya que no hay esquema
 * contra el cual validar). Si la línea de producto existe, se delega en
 * {@link ValidationSchema#findMissingRequiredAttributes(Application)} y se
 * genera un {@link ErrorSeverity#ERROR} por cada atributo requerido
 * faltante.</p>
 *
 * <p>Además, cada atributo requerido presente cuyo valor es sospechoso según
 * {@link ValueQuality} (error de Excel, solo símbolos o solo espacios
 * invisibles) genera una {@link ErrorSeverity#WARNING} con
 * {@link #EXCEL_ERROR_VALUE}, {@link #SYMBOLS_ONLY_VALUE} o
 * {@link #INVISIBLE_SPACES_VALUE} y el valor en {@code invalidValue}. Esos
 * valores cuentan como presentes: el compliance no cambia. Los atributos
 * opcionales y no requeridos no se revisan.</p>
 */
public class AttributeValidator extends Validator {

    /** Código de error cuando el producto de la aplicación no existe en el catálogo. */
    public static final String PRODUCT_LINE_NOT_FOUND = "PRODUCT_LINE_NOT_FOUND";

    /** Código de error cuando un atributo requerido no está presente en la aplicación. */
    public static final String MISSING_REQUIRED_ATTRIBUTE = "MISSING_REQUIRED_ATTRIBUTE";

    /** Advertencia: un atributo requerido contiene un error de Excel (ej. {@code #N/A}). */
    public static final String EXCEL_ERROR_VALUE = "EXCEL_ERROR_VALUE";

    /** Advertencia: un atributo requerido contiene solo símbolos (ej. {@code -}). */
    public static final String SYMBOLS_ONLY_VALUE = "SYMBOLS_ONLY_VALUE";

    /** Advertencia: un atributo requerido contiene solo espacios invisibles (ej. U+00A0). */
    public static final String INVISIBLE_SPACES_VALUE = "INVISIBLE_SPACES_VALUE";

    /**
     * Tipo de valor sospechoso de un código de advertencia.
     *
     * @return el tipo, o {@code null} si el código no es de valor sospechoso
     */
    public static ValueQuality qualityOf(String code) {
        if (EXCEL_ERROR_VALUE.equals(code)) return ValueQuality.EXCEL_ERROR;
        if (SYMBOLS_ONLY_VALUE.equals(code)) return ValueQuality.SYMBOLS_ONLY;
        if (INVISIBLE_SPACES_VALUE.equals(code)) return ValueQuality.INVISIBLE_SPACES_ONLY;
        return null;
    }

    /** @return el código de advertencia de un tipo de valor sospechoso, o {@code null} para {@link ValueQuality#OK} */
    public static String warningCodeFor(ValueQuality quality) {
        switch (quality) {
            case EXCEL_ERROR:           return EXCEL_ERROR_VALUE;
            case SYMBOLS_ONLY:          return SYMBOLS_ONLY_VALUE;
            case INVISIBLE_SPACES_ONLY: return INVISIBLE_SPACES_VALUE;
            default:                    return null;
        }
    }

    @Override
    public List<ValidationError> validate(Application application, Catalog catalog) {
        if (application == null) {
            throw new IllegalArgumentException("Application no puede ser null");
        }
        if (catalog == null) {
            throw new IllegalArgumentException("Catalog no puede ser null");
        }

        ProductLine line = catalog.findProductByName(application.getProductName());
        ValidationSchema schema = line != null ? new ValidationSchema(line) : null;
        return validateResolved(application, line, schema);
    }

    /**
     * Igual que {@link #validate(Application, Catalog)} pero con la línea de
     * producto y su esquema ya resueltos por el llamador. Sirve para validar
     * lotes grandes sin volver a buscar la línea en el catálogo (búsqueda lineal)
     * ni reconstruir el {@link ValidationSchema} por cada aplicación, y garantiza
     * que los errores y los totales del llamador salgan de la misma línea.
     *
     * @param application aplicación a validar
     * @param line        línea de producto de la aplicación, o null si no se encontró
     * @param schema      esquema de {@code line}; debe ser null si y solo si {@code line} es null
     * @return errores/advertencias de la aplicación (mismo contenido que {@code validate})
     * @throws IllegalArgumentException si {@code application} es null, o si solo uno de
     *                                  {@code line}/{@code schema} es null
     */
    public List<ValidationError> validateResolved(Application application, ProductLine line,
                                                  ValidationSchema schema) {
        if (application == null) {
            throw new IllegalArgumentException("Application no puede ser null");
        }
        if ((line == null) != (schema == null)) {
            throw new IllegalArgumentException("line y schema deben ser ambos null o ambos no null");
        }

        List<ValidationError> errors = new ArrayList<>();

        if (line == null) {
            errors.add(new ValidationError(
                ErrorSeverity.WARNING,
                PRODUCT_LINE_NOT_FOUND,
                "El producto '" + application.getProductName() + "' no se encontró en el catálogo " +
                    "(aplicación sin clasificar)",
                null,
                application.getProductName()
            ));
            return errors;
        }

        List<String> missing = schema.findMissingRequiredAttributes(application);

        for (String attributeName : missing) {
            errors.add(new ValidationError(
                ErrorSeverity.ERROR,
                MISSING_REQUIRED_ATTRIBUTE,
                "El atributo requerido '" + attributeName + "' no está presente en la aplicación",
                attributeName,
                line.getName()
            ));
        }

        // Valores sospechosos en requeridos presentes: advertencia aparte, el compliance no cambia
        for (Attribute attribute : schema.getRequiredAttributes()) {
            Object value = application.getAttributeValue(attribute.getName());
            if (!attribute.isSatisfiedBy(value)) continue;   // ya es un faltante
            ValueQuality quality = ValueQuality.classify(value);
            if (!quality.isSuspicious()) continue;
            errors.add(new ValidationError(
                ErrorSeverity.WARNING,
                warningCodeFor(quality),
                "El atributo requerido '" + attribute.getName() + "' contiene "
                    + describe(quality, value) + "; se cuenta como presente",
                attribute.getName(),
                line.getName(),
                value
            ));
        }

        return errors;
    }

    private static String describe(ValueQuality quality, Object value) {
        String shown = ValueQuality.display(value);
        switch (quality) {
            case EXCEL_ERROR:  return "un error de Excel (" + shown + ")";
            case SYMBOLS_ONLY: return "solo símbolos ('" + shown + "')";
            default:           return "solo espacios invisibles (" + shown + ")";
        }
    }
}
