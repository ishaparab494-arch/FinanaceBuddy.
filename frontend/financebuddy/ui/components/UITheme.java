package financebuddy.ui.components;

import javax.swing.*;
import java.awt.*;

/*
 * ===========================================================
 *  IN SIMPLE WORDS (for viva)
 * ===========================================================
 *  All colors and fonts in ONE place. If we want a different red, we
 *  change it here once and the whole app updates. Also has emojiTitle(),
 *  a small helper that shows [emoji][text] in a row.
 * ===========================================================
 */
/**
 * UITheme
 * -------------------------------------------------------------
 * Every color and font used in the UI comes from this one class.
 * A color/font change only ever needs to happen in ONE place.
 *
 * Palette: clean black/white/red, similar to ChatGPT's minimal
 * look - PRIMARY_ACCENT (red) carries all branding and primary
 * buttons, SUCCESS_GREEN is kept for savings/positive progress,
 * and there is no separate "washed out" grey text color anymore -
 * TEXT_SECONDARY is a dark near-black instead, so hierarchy comes
 * from font size/weight rather than a faded grey.
 * -------------------------------------------------------------
 */
public class UITheme {

    // --- Colors ---
    public static final Color BACKGROUND = Color.decode("#FFFFFF");
    public static final Color CARD = Color.decode("#FFFFFF");
    public static final Color PRIMARY_ACCENT = Color.decode("#DC2626");  // red - logo, buttons, highlights
    public static final Color SUCCESS_GREEN = Color.decode("#15803D");
    public static final Color ERROR_RED = Color.decode("#991B1B");       // slightly darker red, distinct from PRIMARY_ACCENT
    public static final Color TEXT_DARK = Color.decode("#111111");       // near-black
    public static final Color TEXT_SECONDARY = Color.decode("#333333"); // dark, NOT a washed-out grey
    public static final Color BORDER = Color.decode("#E5E5E5");          // thin card outlines / progress-bar tracks only
    public static final Color INSIGHT_BACKGROUND = Color.decode("#FEF2F2"); // soft tint for the Financial Insight card

    // --- Fonts ---
    // Arial instead of the logical "SansSerif" font - matches the
    // Smart Canteen reference project and renders more consistently.
    private static final String FONT_FAMILY = "Arial";
    public static final Font FONT_HEADING = new Font(FONT_FAMILY, Font.BOLD, 22);
    public static final Font FONT_SUBHEADING = new Font(FONT_FAMILY, Font.BOLD, 16);
    public static final Font FONT_BODY = new Font(FONT_FAMILY, Font.PLAIN, 14);
    public static final Font FONT_SMALL = new Font(FONT_FAMILY, Font.PLAIN, 12);
    public static final Font FONT_BUTTON = new Font(FONT_FAMILY, Font.BOLD, 14);

    // Emoji need a font that actually has color-emoji glyphs - the
    // default Arial/SansSerif fonts don't, which is why emoji were
    // showing up as empty boxes. "Segoe UI Emoji" ships with Windows
    // and covers this; emoji-bearing labels MUST use this font
    // instead of the ones above, never mixed into the same JLabel
    // as regular text (Swing can't render two fonts in one label
    // reliably), which is why emojiTitle() below builds them as
    // two separate labels side by side.
    public static final Font FONT_EMOJI = new Font("Segoe UI Emoji", Font.PLAIN, 18);

    // --- Spacing ---
    public static final int PADDING = 16;
    public static final int CARD_RADIUS = 14;

    /**
     * Builds a small row: [emoji icon] [bold title text], used for
     * every card header that needs an icon (Coach banner,
     * Recommended Learning, Quiz, Learning Path, Trending). Keeping
     * this in one place means every emoji+title row is built the
     * same safe way.
     */
    public static JPanel emojiTitle(String emoji, String text, Font textFont, Color textColor) {
        JPanel row = new JPanel();
        row.setLayout(new BoxLayout(row, BoxLayout.X_AXIS));
        row.setOpaque(false);
        row.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel emojiLabel = new JLabel(emoji);
        emojiLabel.setFont(FONT_EMOJI);

        JLabel textLabel = new JLabel(text);
        textLabel.setFont(textFont);
        textLabel.setForeground(textColor);

        row.add(emojiLabel);
        row.add(Box.createHorizontalStrut(8));
        row.add(textLabel);
        return row;
    }
}
