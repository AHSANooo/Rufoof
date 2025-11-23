// PATH: src/main/java/app/ServerApplication.java
package rufoof;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.SpringApplication;

/**
 * Spring Boot application starter for the Rufoof backend.
 */
@SpringBootApplication(scanBasePackages = {
        "app", "config", "ui", "entities", "repositories", "services", "controllers", "util"
})
public class ServerApplication {
    public static void main(String[] args) {
        SpringApplication.run(ServerApplication.class, args);
    }
}
