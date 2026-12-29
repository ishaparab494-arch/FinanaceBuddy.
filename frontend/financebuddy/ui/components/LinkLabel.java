package financebuddy.ui.components;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.net.URI;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

/*
 * ===========================================================
 *  IN SIMPLE WORDS (for viva)
 * ===========================================================
 *  Text that looks and behaves like a link. When clicked it opens the
 *  web address in the user's browser (Desktop.browse).
 * ===========================================================
 */
/**
 * LinkLabel
 * -------------------------------------------------------------
 * A small clickable "hyperlink" label - underlined accent-colored
 * text that opens a URL in the user's default browser when
 * clicked. Used for the YouTube links on Coach's learning topics.
 *
 * NOTE: these point to a YouTube SEARCH results page for each
 * topic (e.g. "budgeting basics for beginners"), not a single
 * hand-picked video. A specific video recommendation would be a
 * guess with no way to verify it still exists or is any good -
 * sending the user to search results for a well-defined query is
 * more honest and still gets them straight to relevant videos.
 * -------------------------------------------------------------
 */
public class LinkLabel extends JLabel {

    /** Default style: small, underlined accent text (e.g. Trending's "→ Read"). */
    public LinkLabel(String text, String url) {
        this(text, url, UITheme.FONT_SMALL, true);
    }

    /**
     * Clean style with no underline - for places where an
     * underline would look too "weblink-y" (e.g. the Recommended
     * Learning topic list, styled with color/spacing instead).
     */
    public LinkLabel(String text, String url, Font font, boolean underline) {
        super(underline ? "<html><u>" + text + "</u></html>" : "<html>" + text + "</html>");
        setFont(font);
        setForeground(UITheme.PRIMARY_ACCENT);
        setCursor(new Cursor(Cursor.HAND_CURSOR));
        setAlignmentX(Component.LEFT_ALIGNMENT);

        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                openUrl(url);
            }

            @Override
            public void mouseEntered(MouseEvent e) {
                setForeground(UITheme.ERROR_RED); // subtle hover feedback
            }

            @Override
            public void mouseExited(MouseEvent e) {
                setForeground(UITheme.PRIMARY_ACCENT);
            }
        });
    }

    private void openUrl(String url) {
        try {
            if (Desktop.isDesktopSupported() && Desktop.getDesktop().isSupported(Desktop.Action.BROWSE)) {
                Desktop.getDesktop().browse(new URI(url));
            }
        } catch (Exception ex) {
            // Browser couldn't be opened (e.g. unsupported
            // environment) - fail quietly rather than crash the app.
            System.out.println("Could not open link: " + ex.getMessage());
        }
    }

    /** Builds a YouTube search-results URL for a plain-text query. */
    public static String youtubeSearchUrl(String query) {
        String encoded = URLEncoder.encode(query, StandardCharsets.UTF_8);
        return "https://www.youtube.com/results?search_query=" + encoded;
    }
}
