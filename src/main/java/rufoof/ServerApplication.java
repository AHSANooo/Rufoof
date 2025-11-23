// PATH: src/main/java/app/ServerApplication.java
package rufoof;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.SpringApplication;

/**
 * Spring Boot application starter for the Rufoof backend.
 */
@SpringBootApplication(scanBasePackages = "rufoof")  // Just scan "rufoof"
public class ServerApplication {
    public static void main(String[] args) {
        SpringApplication.run(ServerApplication.class, args);
    }
}
