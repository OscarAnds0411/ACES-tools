package com.validador.aces.tests;

import java.io.File;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import com.validador.aces.gui.AuditSession;
import com.validador.aces.models.Application;
import com.validador.aces.models.Attribute;
import com.validador.aces.models.AttributeRequirement;
import com.validador.aces.models.Catalog;
import com.validador.aces.models.ComparisonResult;
import com.validador.aces.models.ProductLine;

/**
 * Pruebas de {@link AuditSession}: qué se descarta al cambiar de catálogo o de
 * ACES, cuándo se puede cargar el ACES o auditar, y que solo corra una operación
 * larga a la vez. La clase no usa Swing, así que se prueba sin interfaz.
 */
public final class AuditSessionTest {

    private static final File CATALOG_FILE = new File("catalogo.xlsx");
    private static final File ACES_FILE = new File("aces.xlsx");

    private AuditSessionTest() {}

    // ── Datos ─────────────────────────────────────────────────────────────

    private static Catalog catalog(String name) {
        Catalog c = new Catalog(name, name);
        ProductLine pl = new ProductLine("1", "Prod", null, null, null);
        pl.addAttribute(new Attribute("A", "A", AttributeRequirement.REQUIRED));
        c.addProductLine(pl);
        return c;
    }

    private static List<Application> apps() {
        List<Application> list = new ArrayList<>();
        list.add(new Application("Make", "Model", "2000", "Prod"));
        return list;
    }

    private static Map<String, List<ComparisonResult>> results() {
        Map<String, List<ComparisonResult>> map = new LinkedHashMap<>();
        map.put("Prod", Collections.singletonList(new ComparisonResult("Make Model 2000", "cat")));
        return map;
    }

    /** Sesión con catálogo, ACES y resultados cargados. */
    private static AuditSession loaded(Catalog catalog) {
        AuditSession s = new AuditSession();
        s.setCatalog(catalog, CATALOG_FILE, "Hoja");
        s.setAces(apps(), ACES_FILE);
        s.setResults(results());
        return s;
    }

    /** Cuenta cuántas veces se llamó a un oyente. */
    private static final class Counter implements Runnable {
        int calls;

        @Override public void run() { calls++; }
    }

    // ── Estado inicial y permisos ─────────────────────────────────────────

    public static void testInitialState_nothingLoaded_cannotLoadAcesNorRun() {
        AuditSession s = new AuditSession();
        Assert.assertTrue(!s.hasCatalog(), "Sin catálogo al empezar");
        Assert.assertTrue(!s.hasAces(), "Sin ACES al empezar");
        Assert.assertTrue(!s.canLoadAces(), "Sin catálogo no se puede cargar el ACES");
        Assert.assertTrue(!s.canRun(), "Sin archivos no se puede auditar");
        Assert.assertTrue(!s.isOperationInProgress(), "Sin operación en curso al empezar");
        Assert.assertNull(s.getResults(), "Sin resultados al empezar");
    }

    public static void testWithCatalog_canLoadAcesButNotRun() {
        AuditSession s = new AuditSession();
        Catalog c = catalog("A");
        s.setCatalog(c, CATALOG_FILE, "Hoja");
        Assert.assertTrue(s.hasCatalog(), "Con catálogo");
        Assert.assertTrue(s.getCatalog() == c, "Guarda la misma instancia del catálogo");
        Assert.assertEquals(CATALOG_FILE, s.getCatalogFile(), "Guarda el archivo del catálogo");
        Assert.assertEquals("Hoja", s.getCatalogSheet(), "Guarda la hoja del catálogo");
        Assert.assertTrue(s.canLoadAces(), "Con catálogo se puede cargar el ACES");
        Assert.assertTrue(!s.canRun(), "Sin ACES no se puede auditar");
    }

    public static void testWithCatalogAndAces_canRun() {
        AuditSession s = new AuditSession();
        s.setCatalog(catalog("A"), CATALOG_FILE, "Hoja");
        List<Application> a = apps();
        s.setAces(a, ACES_FILE);
        Assert.assertTrue(s.hasAces(), "Con ACES");
        Assert.assertTrue(s.getApplications() == a, "Guarda la misma lista de aplicaciones");
        Assert.assertEquals(ACES_FILE, s.getAcesFile(), "Guarda el archivo ACES");
        Assert.assertTrue(s.canRun(), "Con catálogo y ACES se puede auditar");
    }

    public static void testAcesWithoutCatalog_isRejected() {
        AuditSession s = new AuditSession();
        Assert.assertThrows(IllegalStateException.class, () -> s.setAces(apps(), ACES_FILE),
            "El ACES se lee con las columnas del catálogo: sin catálogo no se acepta");
        Assert.assertTrue(!s.hasAces(), "Tras el rechazo sigue sin ACES");
    }

    // ── Cambio de catálogo ────────────────────────────────────────────────

    public static void testOtherCatalog_discardsAcesAndResults_notifiesEachListenerOnce() {
        AuditSession s = loaded(catalog("A"));
        Counter discarded = new Counter(), invalidated = new Counter(), state = new Counter();
        s.addAcesDiscardedListener(discarded);
        s.addResultsInvalidatedListener(invalidated);
        s.addStateListener(state);

        Catalog b = catalog("B");
        s.setCatalog(b, new File("otro.xlsx"), "Otra");

        Assert.assertTrue(s.getCatalog() == b, "El catálogo nuevo queda cargado");
        Assert.assertTrue(!s.hasAces(), "Otro catálogo descarta el ACES (se leyó con otras columnas)");
        Assert.assertNull(s.getAcesFile(), "Otro catálogo descarta también el archivo ACES");
        Assert.assertNull(s.getResults(), "Otro catálogo descarta los resultados");
        Assert.assertTrue(!s.canRun(), "Sin ACES no se puede auditar");
        Assert.assertTrue(s.canLoadAces(), "Se puede cargar un ACES con el catálogo nuevo");
        Assert.assertEquals(1, discarded.calls, "Aviso de ACES descartado: una vez");
        Assert.assertEquals(1, invalidated.calls, "Aviso de resultados invalidados: una vez");
        Assert.assertEquals(1, state.calls, "Aviso de cambio de estado: una vez");
    }

    public static void testNullCatalog_discardsAcesAndResults() {
        AuditSession s = loaded(catalog("A"));
        Counter discarded = new Counter(), invalidated = new Counter();
        s.addAcesDiscardedListener(discarded);
        s.addResultsInvalidatedListener(invalidated);

        // Una carga de catálogo fallida deja la sesión sin catálogo
        s.setCatalog(null, CATALOG_FILE, "Hoja");

        Assert.assertTrue(!s.hasCatalog(), "Sin catálogo");
        Assert.assertNull(s.getCatalogFile(), "Sin catálogo no queda archivo de catálogo");
        Assert.assertNull(s.getCatalogSheet(), "Sin catálogo no queda hoja de catálogo");
        Assert.assertTrue(!s.hasAces(), "Sin catálogo se descarta el ACES");
        Assert.assertNull(s.getResults(), "Sin catálogo se descartan los resultados");
        Assert.assertTrue(!s.canLoadAces(), "Sin catálogo no se puede cargar el ACES");
        Assert.assertEquals(1, discarded.calls, "Aviso de ACES descartado: una vez");
        Assert.assertEquals(1, invalidated.calls, "Aviso de resultados invalidados: una vez");
    }

    public static void testSameCatalogInstance_keepsAcesAndResults_noDiscardNotification() {
        Catalog a = catalog("A");
        AuditSession s = loaded(a);
        Counter discarded = new Counter(), invalidated = new Counter();
        s.addAcesDiscardedListener(discarded);
        s.addResultsInvalidatedListener(invalidated);

        s.setCatalog(a, CATALOG_FILE, "Hoja");

        Assert.assertTrue(s.hasAces(), "Reasignar el mismo catálogo conserva el ACES");
        Assert.assertNotNull(s.getResults(), "Reasignar el mismo catálogo conserva los resultados");
        Assert.assertEquals(0, discarded.calls, "Sin aviso de ACES descartado");
        Assert.assertEquals(0, invalidated.calls, "Sin aviso de resultados invalidados");
    }

    public static void testOtherCatalog_withoutAces_noDiscardNotification() {
        AuditSession s = new AuditSession();
        s.setCatalog(catalog("A"), CATALOG_FILE, "Hoja");
        Counter discarded = new Counter();
        s.addAcesDiscardedListener(discarded);

        s.setCatalog(catalog("B"), CATALOG_FILE, "Hoja");

        Assert.assertEquals(0, discarded.calls, "Sin ACES cargado no hay nada que descartar");
    }

    // ── Cambio de ACES ────────────────────────────────────────────────────

    public static void testOtherAces_invalidatesResults_keepsCatalog() {
        Catalog a = catalog("A");
        AuditSession s = loaded(a);
        Counter discarded = new Counter(), invalidated = new Counter();
        s.addAcesDiscardedListener(discarded);
        s.addResultsInvalidatedListener(invalidated);

        List<Application> other = apps();
        s.setAces(other, new File("otro-aces.xlsx"));

        Assert.assertTrue(s.getCatalog() == a, "Otro ACES conserva el catálogo");
        Assert.assertTrue(s.getApplications() == other, "Queda el ACES nuevo");
        Assert.assertEquals(new File("otro-aces.xlsx"), s.getAcesFile(), "Queda el archivo nuevo");
        Assert.assertNull(s.getResults(), "Otro ACES invalida los resultados");
        Assert.assertEquals(1, invalidated.calls, "Aviso de resultados invalidados: una vez");
        Assert.assertEquals(0, discarded.calls, "Reemplazar el ACES no es descartarlo");
    }

    public static void testSameAcesInstance_keepsResults() {
        AuditSession s = new AuditSession();
        s.setCatalog(catalog("A"), CATALOG_FILE, "Hoja");
        List<Application> a = apps();
        s.setAces(a, ACES_FILE);
        s.setResults(results());
        Counter invalidated = new Counter();
        s.addResultsInvalidatedListener(invalidated);

        s.setAces(a, ACES_FILE);

        Assert.assertNotNull(s.getResults(), "Reasignar la misma lista conserva los resultados");
        Assert.assertEquals(0, invalidated.calls, "Sin aviso de resultados invalidados");
    }

    public static void testNullAces_clearsFileAndResults() {
        AuditSession s = loaded(catalog("A"));
        Counter invalidated = new Counter();
        s.addResultsInvalidatedListener(invalidated);

        // Una carga de ACES fallida deja la sesión sin ACES
        s.setAces(null, ACES_FILE);

        Assert.assertTrue(!s.hasAces(), "Sin ACES");
        Assert.assertNull(s.getAcesFile(), "Sin ACES no queda el archivo anterior (nombre del reporte)");
        Assert.assertNull(s.getResults(), "Sin ACES no quedan resultados");
        Assert.assertTrue(s.hasCatalog(), "El catálogo se conserva");
        Assert.assertEquals(1, invalidated.calls, "Aviso de resultados invalidados: una vez");
    }

    public static void testInvalidateResults_clearsResultsAndNotifies() {
        AuditSession s = loaded(catalog("A"));
        Counter invalidated = new Counter();
        s.addResultsInvalidatedListener(invalidated);

        s.invalidateResults();

        Assert.assertNull(s.getResults(), "Resultados descartados");
        Assert.assertTrue(s.hasAces(), "Invalidar resultados no descarta el ACES");
        Assert.assertEquals(1, invalidated.calls, "Aviso de resultados invalidados: una vez");
    }

    // ── Descartar el ACES para cambiar de archivo (Task 3) ────────────────

    public static void testDiscardAces_keepsCatalog_clearsAcesAndResults_notifiesOnce() {
        Catalog a = catalog("A");
        AuditSession s = loaded(a);
        Counter discarded = new Counter(), invalidated = new Counter(), state = new Counter();
        s.addAcesDiscardedListener(discarded);
        s.addResultsInvalidatedListener(invalidated);
        s.addStateListener(state);

        s.discardAces();

        Assert.assertTrue(s.getCatalog() == a, "Descartar el ACES conserva el catálogo");
        Assert.assertEquals(CATALOG_FILE, s.getCatalogFile(), "Conserva el archivo del catálogo");
        Assert.assertTrue(!s.hasAces(), "Sin ACES tras descartarlo");
        Assert.assertNull(s.getApplications(), "Sin aplicaciones");
        Assert.assertNull(s.getAcesFile(), "Sin archivo ACES");
        Assert.assertNull(s.getResults(), "Sin resultados del ACES descartado");
        Assert.assertTrue(!s.canRun(), "Sin ACES no se puede auditar");
        Assert.assertTrue(s.canLoadAces(), "Se puede cargar el siguiente ACES");
        Assert.assertEquals(1, discarded.calls, "Aviso de ACES descartado: una vez");
        Assert.assertEquals(1, invalidated.calls, "Aviso de resultados invalidados: una vez");
        Assert.assertEquals(1, state.calls, "Aviso de cambio de estado: una vez");
    }

    public static void testDiscardAces_withoutAces_isNoOp() {
        AuditSession s = new AuditSession();
        s.setCatalog(catalog("A"), CATALOG_FILE, "Hoja");
        Counter discarded = new Counter(), invalidated = new Counter(), state = new Counter();
        s.addAcesDiscardedListener(discarded);
        s.addResultsInvalidatedListener(invalidated);
        s.addStateListener(state);

        s.discardAces();

        Assert.assertTrue(s.hasCatalog(), "El catálogo sigue cargado");
        Assert.assertEquals(0, discarded.calls + invalidated.calls + state.calls,
            "Sin ACES cargado, descartar no avisa a nadie");
    }

    // ── Una operación larga a la vez ──────────────────────────────────────

    public static void testSecondBeginOperation_returnsFalse() {
        AuditSession s = new AuditSession();
        Assert.assertTrue(s.tryBeginOperation(), "La primera operación empieza");
        Assert.assertTrue(!s.tryBeginOperation(), "Una segunda operación no empieza mientras la primera sigue");
        Assert.assertTrue(s.isOperationInProgress(), "Sigue la primera operación");
    }

    public static void testDuringOperation_cannotLoadAcesNorRun() {
        AuditSession s = loaded(catalog("A"));
        Assert.assertTrue(s.canRun(), "Antes de la operación se puede auditar");

        s.tryBeginOperation();

        Assert.assertTrue(!s.canRun(), "Durante una operación no se puede auditar");
        Assert.assertTrue(!s.canLoadAces(), "Durante una operación no se puede cargar el ACES");
    }

    public static void testEndOperation_restoresPermissions() {
        AuditSession s = loaded(catalog("A"));
        s.tryBeginOperation();

        s.endOperation();

        Assert.assertTrue(!s.isOperationInProgress(), "Sin operación en curso");
        Assert.assertTrue(s.canRun(), "Se puede auditar otra vez");
        Assert.assertTrue(s.canLoadAces(), "Se puede cargar el ACES otra vez");
        Assert.assertTrue(s.tryBeginOperation(), "Puede empezar otra operación");
    }

    public static void testStateListener_notifiedWhenOperationStartsAndEnds() {
        AuditSession s = new AuditSession();
        Counter state = new Counter();
        s.addStateListener(state);

        s.tryBeginOperation();
        Assert.assertEquals(1, state.calls, "Aviso al empezar la operación");
        s.tryBeginOperation();
        Assert.assertEquals(1, state.calls, "Un intento rechazado no cambia el estado");
        s.endOperation();
        Assert.assertEquals(2, state.calls, "Aviso al terminar la operación");
        s.endOperation();
        Assert.assertEquals(2, state.calls, "Terminar sin operación en curso no avisa");
    }
}
