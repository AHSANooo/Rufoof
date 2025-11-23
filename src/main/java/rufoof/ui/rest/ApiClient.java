// PATH: src/main/java/rufoof/ui/rest/ApiClient.java
package rufoof.ui.rest;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.core.type.TypeReference;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.List;
import java.util.Map;

/**
 * REST API client for Swing UI to communicate with Spring Boot backend
 */
public class ApiClient {
    private static final String BASE_URL = "http://localhost:8080/api";
    private final HttpClient httpClient;
    private final ObjectMapper objectMapper;

    public ApiClient() {
        this.httpClient = HttpClient.newHttpClient();
        this.objectMapper = new ObjectMapper();
    }

    // Auth endpoints
    public Map<String, Object> register(String name, String email, String password) throws Exception {
        Map<String, String> payload = Map.of(
                "name", name,
                "email", email,
                "password", password
        );
        return post("/auth/register", payload);
    }

    public Map<String, Object> login(String email, String password) throws Exception {
        Map<String, String> payload = Map.of(
                "email", email,
                "password", password
        );
        return post("/auth/login", payload);
    }

    // Book endpoints
    public List<Map<String, Object>> searchBooks(String query) throws Exception {
        String url = BASE_URL + "/books/search?query=" + (query != null ? query : "");
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .GET()
                .build();

        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
        return objectMapper.readValue(response.body(), new TypeReference<>() {});
    }

    public List<Map<String, Object>> getOwnedBooks(Long ownerId) throws Exception {
        return get("/books/owned/" + ownerId);
    }

    public Map<String, Object> createBook(String title, String author, Long ownerId) throws Exception {
        Map<String, Object> payload = Map.of(
                "title", title,
                "author", author,
                "ownerId", ownerId
        );
        return post("/books", payload);
    }

    // Loan endpoints
    public Map<String, Object> requestLoan(Long borrowerId, Long bookId) throws Exception {
        Map<String, Object> payload = Map.of(
                "borrowerId", borrowerId,
                "bookId", bookId
        );
        return post("/loans/request", payload);
    }

    public List<Map<String, Object>> getBorrowerLoans(Long borrowerId) throws Exception {
        return get("/loans/borrower/" + borrowerId);
    }

    public List<Map<String, Object>> getLenderLoans(Long ownerId) throws Exception {
        return get("/loans/lender/" + ownerId);
    }

    public Map<String, Object> returnLoan(String loanId, Long actorUserId) throws Exception {
        String url = BASE_URL + "/loans/" + loanId + "/return?actorUserId=" + actorUserId;
        return post(url, null);
    }

    public Map<String, Object> payFine(String loanId, Long payerId) throws Exception {
        String url = BASE_URL + "/loans/" + loanId + "/pay-fine?payerId=" + payerId;
        return post(url, null);
    }

    public Map<String, Object> renewLoan(String loanId, Long borrowerId) throws Exception {
        String url = BASE_URL + "/loans/" + loanId + "/renew?borrowerId=" + borrowerId;
        return post(url, null);
    }

    // Generic HTTP methods
    private Map<String, Object> post(String endpoint, Object payload) throws Exception {
        String url = endpoint.startsWith("http") ? endpoint : BASE_URL + endpoint;
        String jsonPayload = payload != null ? objectMapper.writeValueAsString(payload) : "{}";

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(jsonPayload))
                .build();

        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
        return objectMapper.readValue(response.body(), new TypeReference<>() {});
    }

    private <T> T get(String endpoint) throws Exception {
        String url = BASE_URL + endpoint;
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .GET()
                .build();

        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
        return objectMapper.readValue(response.body(), new TypeReference<>() {});
    }
}