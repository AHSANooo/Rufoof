// NEW FILE: src/main/java/rufoof/ui/swing/model/UserInfo.java
package rufoof.ui.swing.model;

/**
 * NEW: Simple data class to represent user information in the UI layer.
 * This replaces the JPA User entity for UI purposes.
 */
public class UserInfo {
    private final Long id;
    private final String name;
    private final String email;
    private final String role;

    public UserInfo(Long id, String name, String email, String role) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.role = role;
    }

    public Long getId() { return id; }
    public String getName() { return name; }
    public String getEmail() { return email; }
    public String getRole() { return role; }
}