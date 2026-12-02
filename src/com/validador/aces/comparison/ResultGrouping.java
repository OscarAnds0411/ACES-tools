package com.validador.aces.comparison;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import com.validador.aces.models.ComparisonResult;

/**
 * Agrupa los resultados de una auditoría por línea de producto, con la misma
 * línea que encontró el {@link Comparator}. Es la agrupación que usan las
 * estadísticas, las métricas y el reporte.
 *
 * <ul>
 *   <li>Clasificadas: por el nombre de la línea en el catálogo
 *       ({@link ComparisonResult#getProductLineName()}), así que "Brake Pad",
 *       "brake pad " y " BRAKE PAD" forman un solo grupo, "Brake Pad".</li>
 *   <li>Sin clasificar: por el {@code Product} del ACES sin distinguir mayúsculas
 *       ni espacios en los extremos; el grupo lleva la primera grafía vista (sin
 *       espacios en los extremos).</li>
 *   <li>Sin {@code Product}: grupo {@value #NO_PRODUCT}.</li>
 * </ul>
 *
 * <p>Los grupos quedan en el orden en que aparece cada uno por primera vez y,
 * dentro de cada grupo, los resultados conservan su orden. No depende de la lista
 * de aplicaciones: cada resultado lleva su línea y su {@code Product}.</p>
 */
public final class ResultGrouping {

    /** Grupo de las aplicaciones sin {@code Product}. */
    public static final String NO_PRODUCT = "(sin producto)";

    private ResultGrouping() {}

    /**
     * @param results resultados de {@link Comparator#compare} o {@link Comparator#compareAll}
     * @return grupos por línea de producto (mapa nuevo y modificable)
     * @throws IllegalArgumentException si {@code results} es null
     */
    public static Map<String, List<ComparisonResult>> byProductLine(List<ComparisonResult> results) {
        if (results == null) {
            throw new IllegalArgumentException("La lista de resultados no puede ser null");
        }
        Map<String, List<ComparisonResult>> groups = new LinkedHashMap<>();
        // Sin clasificar: clave normalizada → primera grafía vista
        Map<String, String> unclassifiedNames = new HashMap<>();
        for (ComparisonResult r : results) {
            groups.computeIfAbsent(groupName(r, unclassifiedNames), k -> new ArrayList<>()).add(r);
        }
        return groups;
    }

    private static String groupName(ComparisonResult r, Map<String, String> unclassifiedNames) {
        if (r.getProductLineName() != null) {
            return r.getProductLineName();
        }
        String key = Comparator.normalizeKey(r.getProductName());
        if (key == null) {
            return NO_PRODUCT;
        }
        return unclassifiedNames.computeIfAbsent(key, k -> r.getProductName().trim());
    }
}
