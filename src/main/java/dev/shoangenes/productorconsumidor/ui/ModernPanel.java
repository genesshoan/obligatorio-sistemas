package dev.shoangenes.productorconsumidor.ui;

import javax.swing.*;
import java.awt.*;

/**
 * Panel moderno con bordes redondeados y soporte para degradados.
 */
public class ModernPanel extends JPanel {
    private Color backgroundColor;
    private Color gradientColor = null;
    private int cornerRadius = 15;
    private boolean useGradient = false;

    /**
     * Crea un panel moderno con el color especificado.
     *
     * @param bgColor color de fondo
     */
    public ModernPanel(Color bgColor) {
        this.backgroundColor = bgColor;
        setOpaque(false);
    }

    /**
     * Crea un panel moderno con degradado.
     *
     * @param color1 color inicial del degradado
     * @param color2 color final del degradado
     */
    public ModernPanel(Color color1, Color color2) {
        this.backgroundColor = color1;
        this.gradientColor = color2;
        this.useGradient = true;
        setOpaque(false);
    }

    /**
     * Crea un panel moderno con color por defecto.
     */
    public ModernPanel() {
        this(Color.WHITE);
    }

    /**
     * Establece el radio de las esquinas.
     *
     * @param radius radio en píxeles
     */
    public void setCornerRadius(int radius) {
        this.cornerRadius = radius;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        if (useGradient && gradientColor != null) {
            GradientPaint gradient = new GradientPaint(
                0, 0, backgroundColor,
                0, getHeight(), gradientColor
            );
            g2.setPaint(gradient);
        } else {
            g2.setColor(backgroundColor);
        }

        g2.fillRoundRect(0, 0, getWidth(), getHeight(), cornerRadius, cornerRadius);
        g2.dispose();
        super.paintComponent(g);
    }

    /**
     * Establece el color de fondo.
     *
     * @param color nuevo color de fondo
     */
    public void setBackgroundColor(Color color) {
        this.backgroundColor = color;
        repaint();
    }
}
