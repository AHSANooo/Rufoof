// PATH: src/main/java/ui/UiAdapter.java
package rufoof.ui;

/**
 * UI Adapter interface: pluggable UI surface.
 * Implementations must be Spring components or registered as beans in UiConfig.
 */
public interface UiAdapter {
    /**
     * Start the UI. This should block until the UI is closed.
     */
    void start();
}
