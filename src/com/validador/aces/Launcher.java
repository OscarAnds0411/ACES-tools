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
     * Inicializa el look and feel de Nimbus (si está disponible) y, en el EDT, arma y
     * muestra la ventana principal con sus paneles ({@link MainWindow#createAndShow()}),
     * que además vuelve a cargar el catálogo guardado, si lo hay.
     *
     * @param args argumentos de línea de comandos (no utilizados en la versión actual)
     */
    public static void main(String[] args) {
        // Nimbus con los colores base ajustados a la paleta de la aplicación
        Ui.installLookAndFeel();

        // Ejecutar la GUI en el EDT (thread-safe para Swing)
        SwingUtilities.invokeLater(MainWindow::createAndShow);
    }

}
