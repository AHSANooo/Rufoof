// PATH: src/main/java/rufoof/app/RufoofApplication.java
package rufoof.app;

import org.springframework.boot.SpringApplication;
import org.springframework.context.ConfigurableApplicationContext;
import rufoof.ServerApplication;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/**
 * Main application launcher that starts both Spring Boot backend and Swing UI
 */
public class RufoofApplication {

    public static void main(String[] args) {
        // Start Spring Boot in a separate thread
        Thread backendThread = new Thread(() -> {
            ConfigurableApplicationContext context = SpringApplication.run(ServerApplication.class, args);
            System.out.println("✓ Spring Boot backend started on http://localhost:8080");
        });
        backendThread.setDaemon(false);
        backendThread.start();

        // Wait for Spring Boot to start (give it a few seconds)
        try {
            Thread.sleep(5000);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }

        // Start Swing UI on EDT
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception e) {
                e.printStackTrace();
            }

            // Import your existing LoginScreen
            new rufoof.ui.swing.auth.LoginScreen().setVisible(true);
            System.out.println("✓ Swing UI started");
        });
    }
}