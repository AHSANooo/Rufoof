// PATH: src/main/java/services/UserService.java
package rufoof.services;

import rufoof.entities.User;
import rufoof.entities.PasswordResetToken;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import rufoof.repositories.UserRepository;
import rufoof.repositories.PasswordResetTokenRepository;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.security.crypto.bcrypt.BCrypt;
import jakarta.transaction.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Optional;

/**
 * UserService: registration, authentication, password reset, restrict/unrestrict
 */
@Service
@Transactional
public class UserService {
    @Autowired private UserRepository userRepo;
    @Autowired private PasswordResetTokenRepository tokenRepo;
    @Autowired(required=false) private JavaMailSender mailSender;

    // Register new user with BCrypt hashed password (salt included in hash)
    public User register(String name, String email, String plainPassword) {
        String hash = BCrypt.hashpw(plainPassword, BCrypt.gensalt(12));
        User u = new User(name, email, hash);
        return userRepo.save(u);
    }

    // Authenticate user by comparing BCrypt hash
    public Optional<User> authenticate(String email, String plainPassword) {
        return userRepo.findByEmail(email).filter(u -> BCrypt.checkpw(plainPassword, u.getPasswordHash()));
    }

    // Create password reset token and send email or print URL to console
    public void requestPasswordReset(String email) {
        Optional<User> ou = userRepo.findByEmail(email);
        if (ou.isEmpty()) return;
        User u = ou.get();
        PasswordResetToken token = new PasswordResetToken(u, Instant.now().plus(1, ChronoUnit.HOURS));
        tokenRepo.save(token);
        String resetUrl = "http://localhost:8080/ui/reset?token=" + token.getToken();
        if (mailSender != null) {
            SimpleMailMessage m = new SimpleMailMessage();
            m.setTo(u.getEmail());
            m.setSubject("Rufoof password reset");
            m.setText("Reset link: " + resetUrl);
            mailSender.send(m);
        } else {
            System.out.println("[RESET-URL] " + resetUrl);
        }
    }

    // Reset password using token
    public boolean resetPassword(String tokenStr, String newPassword) {
        Optional<PasswordResetToken> ot = tokenRepo.findById(tokenStr);
        if (ot.isEmpty()) return false;
        PasswordResetToken t = ot.get();
        if (t.isUsed() || t.getExpiresAt().isBefore(Instant.now())) return false;
        User u = t.getUser();
        u.setPasswordHash(BCrypt.hashpw(newPassword, BCrypt.gensalt(12)));
        userRepo.save(u);
        t.setUsed(true);
        tokenRepo.save(t);
        return true;
    }

    public Optional<User> findById(Long id){ return userRepo.findById(id); }

    public void restrictUser(Long userId) {
        userRepo.findById(userId).ifPresent(u -> { u.setRestricted(true); userRepo.save(u); });
    }
    public void unrestrictUser(Long userId) {
        userRepo.findById(userId).ifPresent(u -> { u.setRestricted(false); userRepo.save(u); });
    }

    // Seed helper used by DataSeeder
    public User createIfNotExists(String name, String email, String plainPassword) {
        Optional<User> ou = userRepo.findByEmail(email);
        return ou.orElseGet(() -> register(name, email, plainPassword));
    }
    // java
    public boolean isAdmin(User user) {
        if (user == null) return false;
        User.Role role = user.getRole();
        if (role != null) {
            return role == User.Role.ADMIN;
        }
        if (user.getId() != null) {
            return isAdmin(user.getId());
        }
        return false;
    }

    public boolean isAdmin(Long userId) {
        if (userId == null) return false;
        return userRepo.findById(userId)
                .map(u -> u.getRole() == User.Role.ADMIN)
                .orElse(false);
    }


}
