import export.JsonExporter;
import ui.LoginFrame;
import ui.UiTheme;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;

public class Main {

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            UIManager.put("OptionPane.messageFont", UiTheme.FONT_BODY);
            UIManager.put("OptionPane.buttonFont", UiTheme.FONT_BTN);
        } catch (Exception ignored) {
        }

        try {
            JsonExporter exporter = new JsonExporter();
            exporter.exportProductsToJson();
            System.out.println("Products exported to JSON successfully");
        } catch (Exception e) {
            System.err.println("Failed to export products to JSON on startup: " + e.getMessage());
        }

        SwingUtilities.invokeLater(() -> new LoginFrame().setVisible(true));
    }
}
