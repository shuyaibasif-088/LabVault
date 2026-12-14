//Student ID: 252-35-088

package main;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import ui.AssetManagerGUI;

public class Main {
    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
        } catch (Exception ignored) {
        }
        SwingUtilities.invokeLater(AssetManagerGUI::new);
    }
}
