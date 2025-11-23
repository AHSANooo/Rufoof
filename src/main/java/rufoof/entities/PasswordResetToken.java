// PATH: src/main/java/entities/PasswordResetToken.java
package rufoof.entities;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

/**
 * Single-use password reset token.
 */
@Entity
@Table(name = "password_reset_tokens")
public class PasswordResetToken {
    @Id private String token = UUID.randomUUID().toString();
    @ManyToOne private User user;
    private Instant expiresAt;
    private boolean used = false;

    public PasswordResetToken(){}
    public PasswordResetToken(User u, Instant exp){ this.user=u; this.expiresAt=exp; }

    public String getToken(){return token;}
    public User getUser(){return user;}
    public Instant getExpiresAt(){return expiresAt;}
    public boolean isUsed(){return used;}
    public void setUsed(boolean used){ this.used = used; }
}
