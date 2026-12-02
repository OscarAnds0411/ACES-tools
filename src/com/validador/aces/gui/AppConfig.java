package com.validador.aces.gui;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Properties;

/**
 * Configuración de la aplicación, guardada en un archivo {@code .properties}
 * (por defecto {@code ~/.validador_aces_config.properties}, uno por usuario).
 *
 * <p>Claves:</p>
 * <ul>
 *   <li>{@code maxTableRows}: máximo de filas de la tabla de resultados
 *       ({@value #MIN_MAX_ROWS}–{@value #MAX_MAX_ROWS}; un valor no numérico o
 *       fuera de ese rango vale {@value #DEFAULT_MAX_ROWS}).</li>
 *   <li>{@code defaultExportDir}: directorio de exportación por defecto (por
 *       defecto, la carpeta del usuario).</li>
 *   <li>{@code catalogPath} y {@code catalogSheet}: el último catálogo cargado
 *       correctamente, que la aplicación vuelve a cargar al abrir.</li>
 * </ul>
 *
 * <p>Cada {@code save*} lee el archivo, cambia solo sus propias claves y lo vuelve
 * a escribir: guardar el diálogo de Configuración no borra la ruta del catálogo
 * y guardar el catálogo no borra las opciones del diálogo (ni claves
 * desconocidas). No usa Swing; el archivo se inyecta para poder probarla.</p>
 */
public final class AppConfig {

    /** Nombre del archivo de configuración dentro de la carpeta del usuario. */
    public static final String FILE_NAME = ".validador_aces_config.properties";

    /** Máximo de filas de la tabla de resultados si no hay un valor válido. */
    public static final int DEFAULT_MAX_ROWS = 10_000;
    /** Límites del máximo de filas (los mismos del diálogo de Configuración). */
    public static final int MIN_MAX_ROWS = 1_000;
    public static final int MAX_MAX_ROWS = 50_000;

    static final String KEY_MAX_ROWS      = "maxTableRows";
    static final String KEY_EXPORT_DIR    = "defaultExportDir";
    static final String KEY_CATALOG_PATH  = "catalogPath";
    static final String KEY_CATALOG_SHEET = "catalogSheet";

    private final File file;

    /** @param file archivo {@code .properties} donde se guarda la configuración */
    public AppConfig(File file) {
        if (file == null) throw new IllegalArgumentException("El archivo de configuración no puede ser null");
        this.file = file;
    }

    /** @return la configuración del usuario actual ({@code user.home} + {@value #FILE_NAME}) */
    public static AppConfig forCurrentUser() {
        return new AppConfig(new File(System.getProperty("user.home"), FILE_NAME));
    }

    /** @return el archivo de configuración */
    public File getFile() {
        return file;
    }

    // ── Lectura ───────────────────────────────────────────────────────────

    /** @return máximo de filas de la tabla de resultados; {@value #DEFAULT_MAX_ROWS} si falta o no es válido */
    public int getMaxTableRows() {
        String value = load().getProperty(KEY_MAX_ROWS);
        if (value == null) return DEFAULT_MAX_ROWS;
        try {
            int rows = Integer.parseInt(value.trim());
            return rows >= MIN_MAX_ROWS && rows <= MAX_MAX_ROWS ? rows : DEFAULT_MAX_ROWS;
        } catch (NumberFormatException e) {
            return DEFAULT_MAX_ROWS;
        }
    }

    /** @return directorio de exportación por defecto (la carpeta del usuario si no se configuró) */
    public String getDefaultExportDir() {
        return load().getProperty(KEY_EXPORT_DIR, System.getProperty("user.home"));
    }

    /** @return el último catálogo cargado correctamente, o {@code null} si no hay ninguno guardado */
    public File getCatalogFile() {
        String path = load().getProperty(KEY_CATALOG_PATH);
        return path == null || path.trim().isEmpty() ? null : new File(path.trim());
    }

    /** @return la hoja del último catálogo cargado, o {@code null} si no hay ninguna guardada */
    public String getCatalogSheet() {
        String sheet = load().getProperty(KEY_CATALOG_SHEET);
        return sheet == null || sheet.isEmpty() ? null : sheet;
    }

    // ── Escritura ─────────────────────────────────────────────────────────

    /**
     * Guarda las opciones del diálogo de Configuración sin tocar las demás claves.
     *
     * @throws IOException si no se puede escribir el archivo
     */
    public void saveGeneral(int maxTableRows, String defaultExportDir) throws IOException {
        Map<String, String> changes = new LinkedHashMap<>();
        changes.put(KEY_MAX_ROWS, String.valueOf(maxTableRows));
        changes.put(KEY_EXPORT_DIR, defaultExportDir == null ? "" : defaultExportDir);
        update(changes);
    }

    /**
     * Guarda la ruta (absoluta) y la hoja del catálogo sin tocar las demás claves.
     *
     * @throws IOException si no se puede escribir el archivo
     */
    public void saveCatalog(File catalogFile, String sheet) throws IOException {
        if (catalogFile == null) throw new IllegalArgumentException("catalogFile no puede ser null");
        Map<String, String> changes = new LinkedHashMap<>();
        changes.put(KEY_CATALOG_PATH, catalogFile.getAbsolutePath());
        changes.put(KEY_CATALOG_SHEET, sheet == null ? "" : sheet);
        update(changes);
    }

    private void update(Map<String, String> changes) throws IOException {
        Properties props = load();
        for (Map.Entry<String, String> e : changes.entrySet()) props.setProperty(e.getKey(), e.getValue());
        File parent = file.getAbsoluteFile().getParentFile();
        if (parent != null && !parent.isDirectory() && !parent.mkdirs()) {
            throw new IOException("No se puede crear la carpeta de la configuración: " + parent);
        }
        try (OutputStream out = new FileOutputStream(file)) {
            props.store(out, "Validador de Atributos ACES — configuracion");
        }
    }

    /** Lee el archivo; si falta o no se puede leer, devuelve una configuración vacía. */
    private Properties load() {
        Properties props = new Properties();
        if (file.isFile()) {
            try (InputStream in = new FileInputStream(file)) {
                props.load(in);
            } catch (IOException | IllegalArgumentException ignored) {
                // Archivo ilegible o mal formado: se usan los valores por defecto
            }
        }
        return props;
    }
}
