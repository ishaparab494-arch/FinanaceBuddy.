package financebuddy.ui.components;

import javax.swing.*;
import java.awt.*;

/*
 * ===========================================================
 *  IN SIMPLE WORDS (for viva)
 * ===========================================================
 *  A normal button, but we draw the background ourselves as a rounded
 *  rectangle so it matches the cards. Behaves like any JButton otherwise.
 * ===========================================================
 */
/**
 * RoundedButton
 * -------------------------------------------------------------
 * A simple rounded, flat-colored button matching the design spec
 * ("simple buttons", blue for primary actions, green for
 * positive/confirm actions). Used instead of the default grey
 * Swing JButton everywhere in the app.
 * -------------------------------------------------------------
 */
public class RoundedButton extends JButton {

    public RoundedButton(String text, Color backgroundColor) {
        super(text);
        setFont(UITheme.FONT_BUTTON);
        setForeground(Color.WHITE);
        setBackground(backgroundColor);
        setFocusPainted(false);
        setBorderPainted(false);
        setContentAreaFilled(false); // we paint our own rounded background
        setOpaque(false);
        setCursor(new Cursor(Cursor.HAND_CURSOR));
        setBorder(BorderFactory.createEmptyBorder(10, 24, 10, 24));
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        Color fill = getModel().isRollover() ? getBackground().darker() : getBackground();
        g2.setColor(fill);
        g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
        g2.dispose();

        super.paintComponent(g);
    }
}
