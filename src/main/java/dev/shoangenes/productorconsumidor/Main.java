package dev.shoangenes.productorconsumidor;

import dev.shoangenes.productorconsumidor.controller.ProducerConsumerController;
import dev.shoangenes.productorconsumidor.view.ModernProducerConsumerView;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/**
 * Punto de entrada de la aplicación Productor-Consumidor.
 * Implementa el patrón MVC para separación de responsabilidades.
 */
public class Main {
    public static void main(String[] args) {
        // Configurar Look and Feel del sistema para mejor apariencia
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            // Si falla, usar el Look and Feel por defecto
            e.printStackTrace();
        }

        // Iniciar la aplicación en el Event Dispatch Thread de Swing
        SwingUtilities.invokeLater(() -> {
            ModernProducerConsumerView view = new ModernProducerConsumerView();
            ProducerConsumerController controller = new ProducerConsumerController(view);
            view.setController(controller);
            view.setVisible(true);
        });
    }
}
