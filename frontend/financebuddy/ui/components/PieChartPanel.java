package financebuddy.ui.components;

import javax.swing.*;
import java.awt.*;
import java.util.List;

/*
 * ===========================================================
 *  IN SIMPLE WORDS (for viva)
 * ===========================================================
 *  A pie/donut chart drawn by hand with Graphics2D. For each slice:
 *  angle = (slice value / total of all slices) * 360 degrees, drawn with
 *  fillArc(). A circle in the middle makes it a donut.
 * ===========================================================
 */
/**
 * PieChartPanel
 * -------------------------------------------------------------
 * A multi-slice donut chart for Money Summary: one slice for
 * Savings, plus one slice per expense CATEGORY (not just a flat
 * "Expenses vs Savings" split, which only ever has two values and
 * looks the same for every user). This way the chart actually
 * reflects real, varied data - more categories logged means a
 * richer, more distinct-looking chart.
 * -------------------------------------------------------------
 */
public class PieChartPanel extends JPanel {

    public static class Slice {
        public final String label;
        public final double value;
        public final Color color;

        public Slice(String label, double value, Color color) {
            this.label = label;
            this.value = value;
            this.color = color;
        }
    }

    private final List<Slice> slices;
    private final Color holeColor;

    public PieChartPanel(List<Slice> slices) {
        this(slices, UITheme.CARD);
    }

    /** holeColor should match whatever the chart sits on (white card, or the dark chart panel). */
    public PieChartPanel(List<Slice> slices, Color holeColor) {
        this.slices = slices;
        this.holeColor = holeColor;
        setOpaque(false);
        setPreferredSize(new Dimension(150, 150));
        setMaximumSize(new Dimension(150, 150));
        setMinimumSize(new Dimension(150, 150));
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        double total = 0;
        for (Slice slice : slices) total += Math.max(0, slice.value);

        int size = Math.min(getWidth(), getHeight());
        int x = (getWidth() - size) / 2;
        int y = (getHeight() - size) / 2;

        if (total <= 0) {
            g2.setColor(UITheme.BORDER);
            g2.fillOval(x, y, size, size);
        } else {
            double startAngle = 90;
            // Thin white gap between slices so each one reads as
            // visually distinct instead of blurring together.
            for (Slice slice : slices) {
                double sliceValue = Math.max(0, slice.value);
                if (sliceValue == 0) continue;
                // This slice's share of the circle: e.g. 25% of the total -> 90 degrees
                double arcAngle = (sliceValue / total) * 360.0;
                g2.setColor(slice.color);
                g2.fillArc(x, y, size, size, (int) Math.round(startAngle), -(int) Math.round(arcAngle) - 1);
                startAngle -= arcAngle;
            }
        }

        // Donut hole
        int holeSize = (int) (size * 0.55);
        int holeX = x + (size - holeSize) / 2;
        int holeY = y + (size - holeSize) / 2;
        g2.setColor(holeColor);
        g2.fillOval(holeX, holeY, holeSize, holeSize);

        g2.dispose();
    }

    /** Small legend row (colored dot + label) to place under/beside the chart. */
    public static JPanel legendRow(String label, Color color) {
        return legendRow(label, color, UITheme.TEXT_SECONDARY);
    }

    /** Same legend row, with an explicit text color (light text for the dark chart panel). */
    public static JPanel legendRow(String label, Color color, Color textColor) {
        JPanel row = new JPanel();
        row.setLayout(new BoxLayout(row, BoxLayout.X_AXIS));
        row.setOpaque(false);
        row.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel dot = new JPanel();
        dot.setPreferredSize(new Dimension(9, 9));
        dot.setMaximumSize(new Dimension(9, 9));
        dot.setBackground(color);

        JLabel text = new JLabel(label);
        text.setFont(UITheme.FONT_SMALL);
        text.setForeground(textColor);

        row.add(dot);
        row.add(Box.createHorizontalStrut(6));
        row.add(text);
        return row;
    }
}
