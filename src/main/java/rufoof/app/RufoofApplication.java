package rufoof.app;

import org.springframework.boot.SpringApplication;
import org.springframework.context.ConfigurableApplicationContext;
import rufoof.ServerApplication;

import javax.swing.*;

import java.awt.*;

public class RufoofApplication {

    public static void main(String[] args) {

        // Start Spring Boot (this blocks until startup is finished)
        ConfigurableApplicationContext ctx =
                SpringApplication.run(ServerApplication.class, args);

        System.out.println("✓ Spring Boot backend started");

        // Then launch Swing safely
        if (!GraphicsEnvironment.isHeadless()) {
            SwingUtilities.invokeLater(() -> {
                try {
                    UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
                } catch (Exception e) {}

                new rufoof.ui.swing.auth.LoginScreen().setVisible(true);
                System.out.println("✓ Swing UI started");
            });
        }
    }
}
