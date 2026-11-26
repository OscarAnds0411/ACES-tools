package com.validador.aces;

import com.validador.aces.gui.*;
import javax.swing.*;

/**
 * Punto de entrada principal de la aplicación Validador de Atributos ACES.
 *
 * Esta clase inicia la interfaz gráfica de usuario (GUI) en el EDT (Event Dispatch Thread).
 * Todas las operaciones de Swing se ejecutan de forma thread-safe dentro del EDT.
 *
 * @author Validador ACES Team
 * @version 1.0.0
 */
public class Launcher {

    /**
     * Punto de entrada de la aplicación.
     *
     * Inicializa el look and feel de Nimbus (si está disponible) y crea la ventana
     * principal de la aplicación en el EDT.
     *
     * @param args argumentos de línea de comandos (no utilizados en la versión actual)
     */
    public static void main(String[] args) {
        // Nimbus con los colores base ajustados a la paleta de la aplicación
        Ui.installLookAndFeel();

        // Ejecutar la GUI en el EDT (thread-safe para Swing)
        SwingUtilities.invokeLater(() -> {
            // Crear ventana principal
            MainWindow mainWindow = new MainWindow();

            // Registrar paneles de interfaz
            new CatalogLoadPanel(mainWindow);
            new ApplicationLoadPanel(mainWindow);
            new ValidationPanel(mainWindow);
            new StatisticsPanel(mainWindow);

            // Registrar panel de historial de auditorías
            AuditPanel auditPanel = new AuditPanel(mainWindow);
            mainWindow.setAuditPanel(auditPanel);

            // Mostrar ventana
            mainWindow.setVisible(true);
        });
    }

}
