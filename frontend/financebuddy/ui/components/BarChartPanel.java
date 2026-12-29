package financebuddy.ui.components;

import javax.swing.*;
import java.awt.*;
import java.util.List;

/*
 * ===========================================================
 *  IN SIMPLE WORDS (for viva)
 * ===========================================================
 *  A simple horizontal bar chart. Each bar's width =
 *  (its value / biggest value) * available width.
 * ===========================================================
 */
/**
 * BarChartPanel
 * -------------------------------------------------------------
 * A simple horizontal bar chart - used for "Spending by Category"
 * in Money Summary. Each bar's length is proportional to its
 * share of the largest value, drawn directly with Graphics2D (no
 * external charting library needed, consistent with PieChartPanel).
 * -------------------------------------------------------------
 */
public class BarChartPanel extends JPanel {

    public static class Bar {
        public final String label;
        public final double value;

        public Bar(String label, double value) {
            this.label = label;
            this.value = value;
        }
    }

    private final List<Bar> bars;
    private static final Color[] PALETTE = {
            Color.decode("#DC2626"), Color.decode("#F59E0B"), Color.decode("#15803D"),
            Color.decode("#2563EB"), Color.decode("#7C3AED"), Color.decode("#DB2777")
    };

    public BarChartPanel(List<Bar> bars) {
        this.bars = bars;
        setOpaque(false);
        int height = Math.max(1, bars.size()) * 28 + 4;
        setPreferredSize(new Dimension(300, height));
        setMaximumSize(new Dimension(Integer.MAX_VALUE, height));
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (bars.isEmpty()) return;

        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setFont(UITheme.FONT_SMALL);

        double maxValue = 0;
        for (Bar bar : bars) maxValue = Math.max(maxValue, bar.value);
        if (maxValue <= 0) maxValue = 1;

        FontMetrics fm = g2.getFontMetrics();
        int labelWidth = 90; // fixed column for category names
        int valueWidth = 70; // fixed column for the ₹ amount
        int barAreaWidth = Math.max(40, getWidth() - labelWidth - valueWidth - 10);

        int y = 4;
        for (int i = 0; i < bars.size(); i++) {
            Bar bar = bars.get(i);
            int barHeight = 14;
            int barWidth = (int) ((bar.value / maxValue) * barAreaWidth);

            g2.setColor(UITheme.TEXT_DARK);
            String label = bar.label.length() > 12 ? bar.label.substring(0, 11) + "…" : bar.label;
            g2.drawString(label, 0, y + barHeight - 3);

            Color barColor = PALETTE[i % PALETTE.length];
            g2.setColor(barColor);
            g2.fillRoundRect(labelWidth, y, Math.max(2, barWidth), barHeight, 6, 6);

            g2.setColor(UITheme.TEXT_SECONDARY);
            String valueText = "\u20B9" + String.format("%,.0f", bar.value);
            g2.drawString(valueText, labelWidth + barAreaWidth + 10, y + barHeight - 3);

            y += 28;
        }

        g2.dispose();
    }
}
