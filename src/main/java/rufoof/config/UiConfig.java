// PATH: src/main/java/config/UiConfig.java
package rufoof.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Bean;
import rufoof.ui.UiAdapter;
import rufoof.ui.ConsoleUiAdapter;

/**
 * UI configuration: change only this bean to switch to a GUI adapter later.
 * For demo/testing we return ConsoleUiAdapter.
 */
@Configuration
public class UiConfig {
    @Bean
    public UiAdapter uiAdapter() {
        // To switch to GUI later, replace with new GuiUiAdapter() (single-file change).
        return new ConsoleUiAdapter();
    }
}
