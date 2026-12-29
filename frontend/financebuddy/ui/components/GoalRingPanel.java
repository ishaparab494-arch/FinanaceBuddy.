package financebuddy.ui.components;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.Arc2D;

/*
 * ===========================================================
 *  IN SIMPLE WORDS (for viva)
 * ===========================================================
 *  The big circular progress ring on the Goal Detail screen.
 *  Draws a grey full circle, then a colored arc on top covering
 *  percent% of 360 degrees, with the percentage written in the middle.
 * ===========================================================
 */
/**
 * GoalRingPanel
 * -------------------------------------------------------------
 * The big circular progress ring on the Goal Detail screen:
 * percent complete in the middle, with "saved / target" under it.
 * -------------------------------------------------------------
 */
public class GoalRingPanel extends JComponent {

    private final double percent;
    private final String amountText;
    private final Color color;

    public GoalRingPanel(double percent, String amountText, Color color) {
        this.percent = Math.max(0, Math.min(100, percent));
        this.amountText = amountText;
        this.color = color;
        setOpaque(false);
        setPreferredSize(new Dimension(220, 220));
        setMaximumSize(new Dimension(220, 220));
        setMinimumSize(new Dimension(220, 220));
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int stroke = 14;
        int size = Math.min(getWidth(), getHeight()) - stroke;
        int x = (getWidth() - size) / 2;
        int y = (getHeight() - size) / 2;

        g2.setStroke(new BasicStroke(stroke, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.setColor(UITheme.BORDER);
        g2.draw(new Arc2D.Double(x, y, size, size, 0, 360, Arc2D.OPEN));

        if (percent > 0) {
            g2.setColor(color);
            g2.draw(new Arc2D.Double(x, y, size, size, 90, -(percent / 100.0) * 360.0, Arc2D.OPEN));
        }

        String pctText = Math.round(percent) + " %";
        g2.setFont(new Font("Arial", Font.BOLD, 40));
        FontMetrics fm = g2.getFontMetrics();
        g2.setColor(color);
        g2.drawString(pctText, (getWidth() - fm.stringWidth(pctText)) / 2, getHeight() / 2 + 6);

        g2.setFont(UITheme.FONT_BODY);
        FontMetrics fm2 = g2.getFontMetrics();
        g2.setColor(UITheme.TEXT_DARK);
        g2.drawString(amountText, (getWidth() - fm2.stringWidth(amountText)) / 2, getHeight() / 2 + 36);

        g2.dispose();
    }
}
