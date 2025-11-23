// PATH: src/main/java/app/Main.java
package rufoof.app;

import org.springframework.boot.SpringApplication;
import org.springframework.context.ConfigurableApplicationContext;
import rufoof.ui.UiAdapter;
import rufoof.ServerApplication;

/**
 * Alternatively you can run the console UI from here; for full Spring lifecycle run ServerApplication.
 * This Main class starts Spring and then obtains the UiAdapter bean and runs it (console or GUI).
 */
public class Main {
    public static void main(String[] args) {
        ConfigurableApplicationContext ctx = SpringApplication.run(ServerApplication.class, args);
        // Get UI adapter bean and run it; Console blocks until exit
        UiAdapter ui = ctx.getBean(UiAdapter.class);
        ui.start(); // blocks until UI ends
        ctx.close();
    }
}
