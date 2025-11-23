// PATH: src/main/java/entities/User.java
package rufoof.entities;

import jakarta.persistence.*;
import java.time.Instant;

/**
 * User entity with BCrypt passwordHash (salt embedded).
 */
@Entity
@Table(name = "users")
public class User {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable=false) private String name;
    @Column(nullable=false, unique=true) private String email;
    @Column(nullable=false) private String passwordHash;
    @Enumerated(EnumType.STRING) private Role role = Role.USER;
    private boolean restricted = false;
    private double rating = 0.0;
    private int ratingCount = 0;
    private Instant createdAt = Instant.now();

    public enum Role { USER, ADMIN }

    public User() {}
    public User(String name, String email, String passwordHash) { this.name=name; this.email=email; this.passwordHash=passwordHash; }

    // getters/setters
    public Long getId(){return id;}
    public String getName(){return name;}
    public void setName(String n){this.name=n;}
    public String getEmail(){return email;}
    public void setEmail(String e){this.email=e;}
    public String getPasswordHash(){return passwordHash;}
    public void setPasswordHash(String h){this.passwordHash=h;}
    public Role getRole(){return role;}
    public void setRole(Role r){this.role=r;}
    public boolean isRestricted(){return restricted;}
    public void setRestricted(boolean r){this.restricted=r;}
    public double getRating(){return rating;}
    public int getRatingCount(){return ratingCount;}
    public void addRating(int r){
        double total = this.rating * this.ratingCount;
        total += r;
        this.ratingCount++;
        this.rating = total / this.ratingCount;
    }


}
