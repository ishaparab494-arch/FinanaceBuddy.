package financebuddy.ui.components;

import javax.swing.*;
import java.awt.*;

/*
 * ===========================================================
 *  IN SIMPLE WORDS (for viva)
 * ===========================================================
 *  A thin rounded progress bar (value 0-100). We draw a light track,
 *  then a colored rectangle on top whose WIDTH = value% of the total width.
 * ===========================================================
 */
/**
 * RoundedProgressBar
 * -------------------------------------------------------------
 * Replaces the stock Swing JProgressBar, which paints as a flat,
 * slightly ugly rectangle with square corners and no real styling
 * control - this was almost certainly the "big empty grey line"
 * that didn't look good. This custom version is a thin, fully
 * rounded track + fill, matching the rest of the app's rounded-
 * card aesthetic.
 * -------------------------------------------------------------
 */
public class RoundedProgressBar extends JComponent {

    private int value;    // 0-100
    private Color fillColor;
    private int barHeight = 7;

    public RoundedProgressBar(Color fillColor) {
        this.fillColor = fillColor;
        setOpaque(false);
        setMaximumSize(new Dimension(Integer.MAX_VALUE, barHeight));
        setPreferredSize(new Dimension(200, barHeight));
        setAlignmentX(Component.LEFT_ALIGNMENT);
    }

    public void setValue(int value) {
        this.value = Math.max(0, Math.min(100, value));
        repaint();
    }

    public void setFillColor(Color color) {
        this.fillColor = color;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int h = barHeight;
        int y = (getHeight() - h) / 2;

        // Track (the "background" of the bar) - a light, subtle
        // rounded strip rather than a flat grey rectangle.
        g2.setColor(UITheme.BORDER);
        g2.fillRoundRect(0, y, getWidth(), h, h, h);

        // Fill - only drawn if there's actual progress, so a 0%
        // goal doesn't look like a broken/empty grey bar with
        // nothing happening on it.
        if (value > 0) {
            // Colored part's width = value% of the full width (e.g. 40 -> 40% of the bar)
            int fillWidth = Math.max(h, (int) (getWidth() * (value / 100.0)));
            g2.setColor(fillColor);
            g2.fillRoundRect(0, y, fillWidth, h, h, h);
        }

        g2.dispose();
    }
}
