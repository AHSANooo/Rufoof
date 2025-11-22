import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import ui.auth.LoginScreen;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception e) {
                e.printStackTrace();
            }
            // We will start with the Login Screen
            new LoginScreen().setVisible(true);
        });
    }
}
