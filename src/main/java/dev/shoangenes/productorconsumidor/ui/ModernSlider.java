package dev.shoangenes.productorconsumidor.ui;

import javax.swing.*;
import javax.swing.plaf.basic.BasicSliderUI;
import java.awt.*;

/**
 * Slider moderno con estilo personalizado.
 */
public class ModernSlider extends JSlider {
    private Color trackColor = new Color(220, 220, 220);
    private Color fillColor = new Color(100, 149, 237);
    private Color thumbColor = new Color(65, 105, 225);

    /**
     * Crea un slider moderno.
     *
     * @param min   valor mínimo
     * @param max   valor máximo
     * @param value valor inicial
     */
    public ModernSlider(int min, int max, int value) {
        super(min, max, value);
        customizeUI();
    }

    private void customizeUI() {
        setUI(new ModernSliderUI(this));
        setOpaque(false);
    }

    /**
     * Establece los colores del slider.
     *
     * @param track color del track
     * @param fill  color del fill
     * @param thumb color del thumb
     */
    public void setSliderColors(Color track, Color fill, Color thumb) {
        this.trackColor = track;
        this.fillColor = fill;
        this.thumbColor = thumb;
        repaint();
    }

    /**
     * UI personalizada para el slider.
     */
    private class ModernSliderUI extends BasicSliderUI {
        private static final int TRACK_HEIGHT = 6;
        private static final int THUMB_SIZE = 18;

        public ModernSliderUI(JSlider slider) {
            super(slider);
        }

        @Override
        public void paintTrack(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            Rectangle trackBounds = trackRect;
            int cy = (trackBounds.height / 2) - (TRACK_HEIGHT / 2);
            int cw = trackBounds.width;

            // Track background
            g2.setColor(trackColor);
            g2.fillRoundRect(trackBounds.x, trackBounds.y + cy, cw, TRACK_HEIGHT, TRACK_HEIGHT, TRACK_HEIGHT);

            // Track fill (valor actual)
            int cw2 = (int) (cw * ((double) (slider.getValue() - slider.getMinimum()) / 
                                   (slider.getMaximum() - slider.getMinimum())));
            g2.setColor(fillColor);
            g2.fillRoundRect(trackBounds.x, trackBounds.y + cy, cw2, TRACK_HEIGHT, TRACK_HEIGHT, TRACK_HEIGHT);

            g2.dispose();
        }

        @Override
        public void paintThumb(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            Rectangle t = thumbRect;
            g2.setColor(thumbColor);
            
            // Sombra
            g2.setColor(new Color(0, 0, 0, 30));
            g2.fillOval(t.x + 2, t.y + 2, THUMB_SIZE, THUMB_SIZE);
            
            // Thumb
            g2.setColor(thumbColor);
            g2.fillOval(t.x, t.y, THUMB_SIZE, THUMB_SIZE);
            
            // Borde
            g2.setColor(Color.WHITE);
            g2.setStroke(new BasicStroke(2));
            g2.drawOval(t.x + 1, t.y + 1, THUMB_SIZE - 2, THUMB_SIZE - 2);

            g2.dispose();
        }

        @Override
        protected Dimension getThumbSize() {
            return new Dimension(THUMB_SIZE, THUMB_SIZE);
        }
    }
}
