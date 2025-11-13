package dev.shoangenes.productorconsumidor.ui;

import javax.swing.border.AbstractBorder;
import java.awt.*;

/**
 * Borde redondeado personalizado para dar un aspecto moderno a los componentes.
 */
public class RoundedBorder extends AbstractBorder {
    private final Color color;
    private final int radius;
    private final int thickness;

    /**
     * Crea un borde redondeado.
     *
     * @param color     color del borde
     * @param radius    radio de las esquinas
     * @param thickness grosor del borde
     */
    public RoundedBorder(Color color, int radius, int thickness) {
        this.color = color;
        this.radius = radius;
        this.thickness = thickness;
    }

    /**
     * Crea un borde redondeado con valores por defecto.
     *
     * @param color color del borde
     */
    public RoundedBorder(Color color) {
        this(color, 10, 1);
    }

    @Override
    public void paintBorder(Component c, Graphics g, int x, int y, int width, int height) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(color);
        g2.setStroke(new BasicStroke(thickness));
        g2.drawRoundRect(x + thickness / 2, y + thickness / 2, 
                        width - thickness, height - thickness, radius, radius);
        g2.dispose();
    }

    @Override
    public Insets getBorderInsets(Component c) {
        return new Insets(radius / 2 + thickness, radius / 2 + thickness, 
                         radius / 2 + thickness, radius / 2 + thickness);
    }

    @Override
    public Insets getBorderInsets(Component c, Insets insets) {
        insets.left = insets.right = insets.top = insets.bottom = radius / 2 + thickness;
        return insets;
    }
}
