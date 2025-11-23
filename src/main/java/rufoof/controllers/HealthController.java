// PATH: src/main/java/controllers/HealthController.java
package rufoof.controllers;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import java.util.Map;

/** Simple health endpoint */
@RestController
public class HealthController {
    @GetMapping("/api/health")
    public Map<String,String> health(){ return Map.of("status","ok"); }
}
