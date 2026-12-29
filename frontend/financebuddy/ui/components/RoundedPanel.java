package financebuddy.ui.components;

import javax.swing.*;
import java.awt.*;

/*
 * ===========================================================
 *  IN SIMPLE WORDS (for viva)
 * ===========================================================
 *  Swing panels are square by default. This panel draws its own rounded
 *  rectangle (and thin border) in paintComponent(), which Swing calls
 *  whenever the panel needs to be drawn. Every "card" in the app is one
 *  of these.
 * ===========================================================
 */
/**
 * RoundedPanel
 * -------------------------------------------------------------
 * A JPanel with rounded corners, used everywhere the design spec
 * calls for a "white card" - the Expenses card, Savings card,
 * Goals card, Money Summary card, the highlighted Coach banner,
 * etc.
 *
 * Swing doesn't support rounded corners out of the box, so this
 * class overrides paintComponent() to draw a rounded rectangle
 * background before anything else is drawn on top of it. Every
 * other UI class just creates a RoundedPanel instead of a plain
 * JPanel - they don't need to know HOW the rounding works.
 * -------------------------------------------------------------
 */
public class RoundedPanel extends JPanel {

    private Color backgroundColor;
    private int radius;
    private boolean drawBorder;

    public RoundedPanel(Color backgroundColor) {
        this(backgroundColor, UITheme.CARD_RADIUS, true);
    }

    public RoundedPanel(Color backgroundColor, int radius) {
        this(backgroundColor, radius, true);
    }

    /**
     * drawBorder: since CARD and BACKGROUND are now both white
     * (a ChatGPT-style flat look), cards need a thin outline to
     * stay visually separated from the page - this draws a 1px
     * border in UITheme.BORDER unless explicitly turned off (e.g.
     * for the red Coach banner, which doesn't need one).
     */
    public RoundedPanel(Color backgroundColor, int radius, boolean drawBorder) {
        this.backgroundColor = backgroundColor;
        this.radius = radius;
        this.drawBorder = drawBorder;
        setOpaque(false); // we paint our own background, so the
                           // default square background must be off
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(backgroundColor);
        g2.fillRoundRect(0, 0, getWidth(), getHeight(), radius, radius);

        if (drawBorder) {
            g2.setColor(UITheme.BORDER);
            g2.setStroke(new BasicStroke(1.2f));
            g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, radius, radius);
        }

        g2.dispose();
        super.paintComponent(g);
    }
}
