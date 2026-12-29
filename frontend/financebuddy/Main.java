package financebuddy;

import financebuddy.ui.MainFrame;

import javax.swing.*;

/*
 * ===========================================================
 *  IN SIMPLE WORDS (for viva)
 * ===========================================================
 *  The starting point. When you run the program, Java runs main(),
 *  which just creates the window (MainFrame) and shows it.
 *  SwingUtilities.invokeLater is the standard safe way to start a Swing
 *  program (it runs the screen code on Swing's own "UI thread").
 * ===========================================================
 */
/**
 * Main
 * -------------------------------------------------------------
 * Application entry point. Its only job is to create the
 * MainFrame and show it - all real logic lives in the UI,
 * Service, and DAO layers.
 *
 * SwingUtilities.invokeLater() is used because Swing components
 * should always be created and updated on the "Event Dispatch
 * Thread" (EDT), not directly inside main(). This is standard
 * practice for any Swing application.
 * -------------------------------------------------------------
 */
public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            MainFrame frame = new MainFrame();
            frame.setVisible(true);
        });
    }
}
