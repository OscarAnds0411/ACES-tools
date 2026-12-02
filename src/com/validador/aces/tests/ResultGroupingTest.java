package com.validador.aces.tests;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

import com.validador.aces.comparison.Comparator;
import com.validador.aces.comparison.ResultGrouping;
import com.validador.aces.models.Application;
import com.validador.aces.models.Attribute;
import com.validador.aces.models.AttributeRequirement;
import com.validador.aces.models.Catalog;
import com.validador.aces.models.ComparisonResult;
import com.validador.aces.models.ProductLine;

/**
 * Agrupación de resultados por línea de producto (hardening 2, plan 006): las
 * estadísticas usan la misma línea que encontró el comparador, así que las
 * distintas grafías del mismo producto forman un solo grupo con el nombre del
 * catálogo.
 */
public final class ResultGroupingTest {

    private ResultGroupingTest() {}

    private static Catalog catalog() {
        Catalog c = new Catalog("CAT", "Catálogo");
        ProductLine brake = new ProductLine("1", "Brake Pad", null, null, null);
        brake.addAttribute(new Attribute("A", "A", AttributeRequirement.REQUIRED));
        c.addProductLine(brake);
        ProductLine belt = new ProductLine("2", "Belt", null, null, null);
        belt.addAttribute(new Attribute("A", "A", AttributeRequirement.OPTIONAL));
        c.addProductLine(belt);
        return c;
    }

    private static Application app(String product) {
        Application a = new Application("Make", "Model", "2000", product);
        a.setAttributeValue("A", "x");
        return a;
    }

    private static Map<String, List<ComparisonResult>> group(String... products) {
        List<Application> apps = new ArrayList<>();
        for (String p : products) apps.add(app(p));
        List<ComparisonResult> results = new Comparator("test").compareAll(apps, catalog());
        return ResultGrouping.byProductLine(results);
    }

    public static void testSpellingVariants_oneGroupWithCatalogName() {
        Map<String, List<ComparisonResult>> groups = group("Brake Pad", "brake pad ", " BRAKE PAD");
        Assert.assertEquals(1, groups.size(), "Las tres grafías son la misma línea: " + groups.keySet());
        Assert.assertTrue(groups.containsKey("Brake Pad"), "El grupo lleva el nombre del catálogo: " + groups.keySet());
        Assert.assertEquals(3, groups.get("Brake Pad").size(), "Las tres aplicaciones están en el grupo");
    }

    public static void testUnclassifiedVariants_oneGroupWithFirstSpelling() {
        Map<String, List<ComparisonResult>> groups = group("Unknown Part", "  unknown part", "UNKNOWN PART ");
        Assert.assertEquals(1, groups.size(), "Las variantes sin clasificar forman un grupo: " + groups.keySet());
        Assert.assertTrue(groups.containsKey("Unknown Part"),
            "El grupo lleva la primera grafía vista, sin espacios en los extremos: " + groups.keySet());
        Assert.assertEquals(3, groups.get("Unknown Part").size(), "Las tres aplicaciones están en el grupo");
    }

    public static void testBlankOrNullProduct_groupedAsNoProduct() {
        Map<String, List<ComparisonResult>> groups = group("   ", null, "");
        Assert.assertEquals(1, groups.size(), "Un solo grupo: " + groups.keySet());
        Assert.assertTrue(groups.containsKey(ResultGrouping.NO_PRODUCT), "Grupo '(sin producto)': " + groups.keySet());
        Assert.assertEquals("(sin producto)", ResultGrouping.NO_PRODUCT, "Etiqueta del grupo");
        Assert.assertEquals(3, groups.get(ResultGrouping.NO_PRODUCT).size(), "Las tres aplicaciones");
    }

    public static void testGroups_inOrderOfFirstAppearance_keepResultOrder() {
        Map<String, List<ComparisonResult>> groups =
            group("belt", "Otra Cosa", "Brake Pad", "BELT", "otra cosa", "brake pad");
        Assert.assertEquals(Arrays.asList("Belt", "Otra Cosa", "Brake Pad"), new ArrayList<>(groups.keySet()),
            "Grupos en el orden en que aparece cada línea por primera vez");
        List<ComparisonResult> belt = groups.get("Belt");
        Assert.assertEquals(2, belt.size(), "Belt tiene dos aplicaciones");
        Assert.assertEquals("belt", belt.get(0).getProductName(), "Dentro del grupo se conserva el orden");
        Assert.assertEquals("BELT", belt.get(1).getProductName(), "Dentro del grupo se conserva el orden");
    }

    public static void testEmptyList_noGroups() {
        Assert.assertTrue(ResultGrouping.byProductLine(new ArrayList<>()).isEmpty(), "Sin resultados no hay grupos");
    }

    public static void testNullList_throws() {
        Assert.assertThrows(IllegalArgumentException.class, () -> ResultGrouping.byProductLine(null),
            "Una lista null no se acepta");
    }
}
