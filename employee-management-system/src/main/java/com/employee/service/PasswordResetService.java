package com.employee.service;

import java.time.LocalDateTime;
import java.util.UUID;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.employee.annotation.AuditAction;
import com.employee.entity.PasswordResetToken;
import com.employee.entity.User;
import com.employee.repository.PasswordResetTokenRepository;
import com.employee.repository.UserRepository;

import jakarta.mail.MessagingException;

@Service
public class PasswordResetService {

    private final PasswordResetTokenRepository tokenRepository;
    private final UserRepository userRepository;
    private final EmailService emailService;
    private final PasswordEncoder passwordEncoder;

    public PasswordResetService(
            PasswordResetTokenRepository tokenRepository,
            UserRepository userRepository,
            EmailService emailService,
            PasswordEncoder passwordEncoder) {

        this.tokenRepository = tokenRepository;
        this.userRepository = userRepository;
        this.emailService = emailService;
        this.passwordEncoder = passwordEncoder;
    }
    
    public String generateResetToken(String email) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new RuntimeException("User not found with email: " + email));

        // Delete old token if it exists
        tokenRepository.findByUser(user)
                .ifPresent(tokenRepository::delete);

        String token = UUID.randomUUID().toString();

        PasswordResetToken resetToken = new PasswordResetToken();

        resetToken.setToken(token);
        resetToken.setUser(user);
        resetToken.setExpiryDate(
                LocalDateTime.now().plusMinutes(15));

        tokenRepository.save(resetToken);

        return token;
    }
    
    @AuditAction(
            action = "FORGOT_PASSWORD",
            module = "Authentication")
    public void forgotPassword(String email)
            throws MessagingException {

        String token = generateResetToken(email);

        String resetLink = 
                "http://localhost:5173/reset-password?token=" + token;
//                "http://localhost:8080/api/auth/reset-password?token=" + token;

        emailService.sendPasswordResetEmail(email, resetLink);
    }
    
    @AuditAction(
            action = "RESET_PASSWORD",
            module = "Authentication")
    public void resetPassword(String token, String newPassword) {

        PasswordResetToken resetToken = tokenRepository.findByToken(token)
                .orElseThrow(() ->
                        new RuntimeException("Invalid reset token."));

        if (resetToken.getExpiryDate().isBefore(LocalDateTime.now())) {

            tokenRepository.delete(resetToken);

            throw new RuntimeException("Reset token has expired.");
        }

        User user = resetToken.getUser();

        user.setPassword(passwordEncoder.encode(newPassword));

        userRepository.save(user);

        tokenRepository.delete(resetToken);
    }
    
	/*@AuditAction(
	        action = "CHANGE_PASSWORD",
	        module = "Authentication")
	public void changePassword(...) {
	
	    ...
	}*/
}