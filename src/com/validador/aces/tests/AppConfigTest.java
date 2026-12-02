package com.validador.aces.tests;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.util.Properties;

import com.validador.aces.gui.AppConfig;

/**
 * Pruebas de {@link AppConfig}: valores por defecto, que guardar una parte de la
 * configuración no borre la otra (la ruta del catálogo y las opciones del diálogo
 * de Configuración) y que las rutas con acentos y espacios vuelvan igual. Usa un
 * archivo temporal; nunca toca la configuración real del usuario.
 */
public final class AppConfigTest {

    private AppConfigTest() {}

    private static File tempDir() throws Exception {
        return Files.createTempDirectory("aces-config-test").toFile();
    }

    private static void cleanup(File dir) {
        File[] files = dir.listFiles();
        if (files != null) for (File f : files) f.delete();
        dir.delete();
    }

    private static Properties read(File f) throws Exception {
        Properties p = new Properties();
        try (InputStream in = new FileInputStream(f)) {
            p.load(in);
        }
        return p;
    }

    private static void write(File f, String key, String value) throws Exception {
        Properties p = new Properties();
        p.setProperty(key, value);
        try (OutputStream out = new FileOutputStream(f)) {
            p.store(out, null);
        }
    }

    public static void testNoFile_defaults_andNoSavedCatalog() throws Exception {
        File dir = tempDir();
        try {
            AppConfig config = new AppConfig(new File(dir, "config.properties"));
            Assert.assertEquals(AppConfig.DEFAULT_MAX_ROWS, config.getMaxTableRows(), "Máximo de filas por defecto");
            Assert.assertEquals(10_000, config.getMaxTableRows(), "El máximo por defecto es 10 000");
            Assert.assertEquals(System.getProperty("user.home"), config.getDefaultExportDir(),
                "Directorio de exportación por defecto: la carpeta del usuario");
            Assert.assertNull(config.getCatalogFile(), "Sin catálogo guardado");
            Assert.assertNull(config.getCatalogSheet(), "Sin hoja de catálogo guardada");
        } finally {
            cleanup(dir);
        }
    }

    public static void testSaveCatalog_thenGeneral_keepsBoth() throws Exception {
        File dir = tempDir();
        try {
            File file = new File(dir, "config.properties");
            File catalog = new File(dir, "catalogo.xlsx");
            new AppConfig(file).saveCatalog(catalog, "Product Line ACES Attributes");
            new AppConfig(file).saveGeneral(2_000, "D:\\Reportes");

            AppConfig config = new AppConfig(file);
            Assert.assertEquals(catalog.getAbsoluteFile(), config.getCatalogFile(),
                "Guardar la Configuración no borra la ruta del catálogo");
            Assert.assertEquals("Product Line ACES Attributes", config.getCatalogSheet(),
                "Guardar la Configuración no borra la hoja del catálogo");
            Assert.assertEquals(2_000, config.getMaxTableRows(), "Máximo de filas guardado");
            Assert.assertEquals("D:\\Reportes", config.getDefaultExportDir(), "Directorio guardado");
        } finally {
            cleanup(dir);
        }
    }

    public static void testSaveGeneral_thenCatalog_keepsBoth() throws Exception {
        File dir = tempDir();
        try {
            File file = new File(dir, "config.properties");
            File catalog = new File(dir, "catalogo.xlsx");
            new AppConfig(file).saveGeneral(3_000, "D:\\Reportes");
            new AppConfig(file).saveCatalog(catalog, "Hoja 1");

            AppConfig config = new AppConfig(file);
            Assert.assertEquals(3_000, config.getMaxTableRows(), "Guardar el catálogo no borra el máximo de filas");
            Assert.assertEquals("D:\\Reportes", config.getDefaultExportDir(),
                "Guardar el catálogo no borra el directorio de exportación");
            Assert.assertEquals(catalog.getAbsoluteFile(), config.getCatalogFile(), "Ruta del catálogo guardada");
            Assert.assertEquals("Hoja 1", config.getCatalogSheet(), "Hoja del catálogo guardada");
        } finally {
            cleanup(dir);
        }
    }

    public static void testSave_keepsUnknownKeys() throws Exception {
        File dir = tempDir();
        try {
            File file = new File(dir, "config.properties");
            write(file, "otraClave", "valor");
            new AppConfig(file).saveCatalog(new File(dir, "c.xlsx"), "H");
            new AppConfig(file).saveGeneral(4_000, dir.getPath());
            Assert.assertEquals("valor", read(file).getProperty("otraClave"),
                "Guardar no borra claves que no son suyas");
        } finally {
            cleanup(dir);
        }
    }

    public static void testCatalogPath_withAccentsAndSpaces_roundTrip() throws Exception {
        File dir = tempDir();
        try {
            File file = new File(dir, "config.properties");
            File folder = new File(dir, "Catálogo de líneas (copia)");
            File catalog = new File(folder, "Atributos ACES por línea de producto.xlsx");
            new AppConfig(file).saveCatalog(catalog, "Hoja con acentos: línea Ñ");

            AppConfig config = new AppConfig(file);
            Assert.assertEquals(catalog.getAbsolutePath(), config.getCatalogFile().getPath(),
                "La ruta con acentos y espacios vuelve igual");
            Assert.assertEquals("Hoja con acentos: línea Ñ", config.getCatalogSheet(),
                "La hoja con acentos vuelve igual");
        } finally {
            cleanup(dir);
        }
    }

    public static void testMaxTableRows_invalid_fallsBackToDefault() throws Exception {
        File dir = tempDir();
        try {
            File file = new File(dir, "config.properties");
            for (String bad : new String[]{"abc", "", "5", "999999", "-1"}) {
                write(file, "maxTableRows", bad);
                Assert.assertEquals(AppConfig.DEFAULT_MAX_ROWS, new AppConfig(file).getMaxTableRows(),
                    "maxTableRows='" + bad + "' no es válido → 10 000");
            }
            write(file, "maxTableRows", " 1000 ");
            Assert.assertEquals(1_000, new AppConfig(file).getMaxTableRows(), "Un valor válido se respeta");
        } finally {
            cleanup(dir);
        }
    }

    public static void testBlankCatalogPath_meansNoSavedCatalog() throws Exception {
        File dir = tempDir();
        try {
            File file = new File(dir, "config.properties");
            write(file, "catalogPath", "   ");
            Assert.assertNull(new AppConfig(file).getCatalogFile(), "Una ruta en blanco no es un catálogo guardado");
        } finally {
            cleanup(dir);
        }
    }
}
