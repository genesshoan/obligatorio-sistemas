package dev.shoangenes.productorconsumidor.ui;

import java.awt.Color;

/**
 * Paleta de colores moderna para la aplicación.
 * Define colores consistentes para toda la UI.
 */
public class ModernColors {
    // Colores primarios (azul/púrpura)
    public static final Color PRIMARY = new Color(100, 149, 237);        // Cornflower blue
    public static final Color PRIMARY_DARK = new Color(65, 105, 225);    // Royal blue
    public static final Color PRIMARY_LIGHT = new Color(173, 216, 230);  // Light blue

    // Colores secundarios (púrpura)
    public static final Color SECONDARY = new Color(147, 112, 219);      // Medium purple
    public static final Color SECONDARY_DARK = new Color(106, 90, 205);  // Slate blue
    public static final Color SECONDARY_LIGHT = new Color(216, 191, 216); // Thistle

    // Colores de estado
    public static final Color SUCCESS = new Color(76, 175, 80);          // Green
    public static final Color WARNING = new Color(255, 193, 7);          // Amber
    public static final Color ERROR = new Color(244, 67, 54);            // Red
    public static final Color INFO = new Color(33, 150, 243);            // Blue

    // Colores neutros
    public static final Color BACKGROUND = new Color(245, 247, 250);     // Light gray-blue
    public static final Color SURFACE = Color.WHITE;
    public static final Color BORDER = new Color(224, 224, 224);         // Light gray
    
    // Colores de texto
    public static final Color TEXT_PRIMARY = new Color(33, 33, 33);      // Almost black
    public static final Color TEXT_SECONDARY = new Color(117, 117, 117); // Gray
    public static final Color TEXT_DISABLED = new Color(189, 189, 189);  // Light gray

    // Colores específicos para elementos
    public static final Color BUFFER_EMPTY = Color.WHITE;
    public static final Color BUFFER_FILLED = new Color(173, 216, 230);  // Light blue
    public static final Color BUFFER_BORDER = new Color(200, 200, 200);

    // Estados de hilos
    public static final Color THREAD_ACTIVE = new Color(76, 175, 80);    // Verde
    public static final Color THREAD_WAITING = new Color(255, 193, 7);   // Amarillo
    public static final Color THREAD_BLOCKED = new Color(244, 67, 54);   // Rojo
    public static final Color THREAD_INACTIVE = new Color(158, 158, 158); // Gris

    // Semáforos
    public static final Color SEMAPHORE_AVAILABLE = new Color(139, 195, 74);   // Light green
    public static final Color SEMAPHORE_UNAVAILABLE = new Color(244, 67, 54);  // Red
    public static final Color SEMAPHORE_PARTIAL = new Color(255, 193, 7);      // Amber

    // Gráfica
    public static final Color CHART_PRODUCED = new Color(30, 144, 255);   // Dodger blue
    public static final Color CHART_CONSUMED = new Color(34, 139, 34);    // Forest green
    public static final Color CHART_GRID = new Color(230, 230, 230);      // Very light gray
    public static final Color CHART_BACKGROUND = Color.WHITE;

    private ModernColors() {
        // Clase de utilidad, no instanciable
    }
}
