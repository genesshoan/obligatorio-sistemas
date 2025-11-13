package dev.shoangenes.productorconsumidor.ui;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

/**
 * Botón moderno con bordes redondeados y efectos hover.
 */
public class ModernButton extends JButton {
    private Color normalColor;
    private Color hoverColor;
    private Color pressedColor;
    private Color currentColor;
    private int cornerRadius = 10;

    /**
     * Crea un botón moderno.
     *
     * @param text texto del botón
     */
    public ModernButton(String text) {
        super(text);
        init();
    }

    /**
     * Crea un botón moderno con colores personalizados.
     *
     * @param text        texto del botón
     * @param normalColor color normal
     * @param hoverColor  color al pasar el ratón
     */
    public ModernButton(String text, Color normalColor, Color hoverColor) {
        super(text);
        this.normalColor = normalColor;
        this.hoverColor = hoverColor;
        this.pressedColor = normalColor.darker();
        this.currentColor = normalColor;
        init();
    }

    private void init() {
        if (normalColor == null) {
            normalColor = new Color(100, 149, 237); // Cornflower blue
            hoverColor = new Color(65, 105, 225);   // Royal blue
            pressedColor = new Color(30, 60, 180);
            currentColor = normalColor;
        }

        setFocusPainted(false);
        setBorderPainted(false);
        setContentAreaFilled(false);
        setForeground(Color.WHITE);
        setFont(new Font("SansSerif", Font.BOLD, 12));
        setCursor(new Cursor(Cursor.HAND_CURSOR));

        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                if (isEnabled()) {
                    currentColor = hoverColor;
                    repaint();
                }
            }

            @Override
            public void mouseExited(MouseEvent e) {
                currentColor = normalColor;
                repaint();
            }

            @Override
            public void mousePressed(MouseEvent e) {
                if (isEnabled()) {
                    currentColor = pressedColor;
                    repaint();
                }
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                if (isEnabled()) {
                    currentColor = contains(e.getPoint()) ? hoverColor : normalColor;
                    repaint();
                }
            }
        });
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // Fondo
        if (isEnabled()) {
            g2.setColor(currentColor);
        } else {
            g2.setColor(new Color(180, 180, 180));
        }
        g2.fillRoundRect(0, 0, getWidth(), getHeight(), cornerRadius, cornerRadius);

        g2.dispose();
        super.paintComponent(g);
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

    /**
     * Establece los colores del botón.
     *
     * @param normal  color normal
     * @param hover   color hover
     * @param pressed color presionado
     */
    public void setButtonColors(Color normal, Color hover, Color pressed) {
        this.normalColor = normal;
        this.hoverColor = hover;
        this.pressedColor = pressed;
        this.currentColor = normal;
        repaint();
    }
}
