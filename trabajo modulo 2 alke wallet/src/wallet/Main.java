package wallet;

import wallet.ui.MainFrame;

import javax.swing.*;

public class Main {
    public static void main(String[] args) {
        // Intentar look & feel del sistema; si falla, usar el default
        try {
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
        } catch (Exception ignored) {}

        SwingUtilities.invokeLater(MainFrame::new);
    }
}
