package com.employee.service;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.employee.annotation.AuditAction;
import com.employee.dto.RegisterRequest;
import com.employee.entity.User;
import com.employee.repository.UserRepository;

import jakarta.mail.MessagingException;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final EmailService emailService;

    public UserService(UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            EmailService emailService) {

this.userRepository = userRepository;
this.passwordEncoder = passwordEncoder;
this.emailService = emailService;
}
    
    @AuditAction(
            action = "REGISTER",
            module = "Authentication")
    public String registerUser(RegisterRequest request) {

        if (userRepository.existsByUsername(request.getUsername())) {
            throw new RuntimeException("Username already exists");
        }

        if (userRepository.existsByEmail(request.getEmail())) {
            throw new RuntimeException("Email already exists");
        }

        User user = new User();

        user.setUsername(request.getUsername());
        user.setEmail(request.getEmail());

        // Encrypt Password
        user.setPassword(passwordEncoder.encode(request.getPassword()));

        user.setRole(request.getRole());

        user.setEnabled(true);

        userRepository.save(user);

        try {
            emailService.sendRegistrationEmail(
                    user.getEmail(),
                    user.getUsername(),
                    user.getRole());
        } catch (MessagingException e) {
            throw new RuntimeException(
                    "User registered, but registration email could not be sent.",
                    e);
        }

        return "User Registered Successfully";
    }
    
    @AuditAction(
            action = "CHANGE_PASSWORD",
            module = "Authentication")
    public void changePassword(
            String loginName,
            String oldPassword,
            String newPassword) {

        User user = userRepository.findByUsername(loginName)
                .or(() -> userRepository.findByEmail(loginName))
                .orElseThrow(() ->
                        new RuntimeException(
                                "User not found: " + loginName));

        if (!passwordEncoder.matches(
                oldPassword,
                user.getPassword())) {

            throw new RuntimeException(
                    "Old password is incorrect");
        }

        user.setPassword(
                passwordEncoder.encode(newPassword));

        userRepository.save(user);
    }

//	@AuditAction(
//	        action = "CHANGE_PASSWORD",
//	        module = "Authentication")
//	public void changePassword(String username,
//	                           String oldPassword,
//	                           String newPassword) {
//	
//	    User user = userRepository.findByUsername(username)
//	            .orElseThrow(() ->
//	                    new RuntimeException("User not found"));
//	
//	    if (!passwordEncoder.matches(oldPassword, user.getPassword())) {
//	        throw new RuntimeException("Old password is incorrect");
//	    }
//	
//	    user.setPassword(passwordEncoder.encode(newPassword));
//	
//	    userRepository.save(user);
	
    
	/*@AuditAction(
	        action = "CHANGE_PASSWORD",
	        module = "Authentication")
	public void changePassword(String username,
	                           String oldPassword,
	                           String newPassword) {
	
	    System.out.println("========== CHANGE PASSWORD ==========");
	    System.out.println("Username received: [" + username + "]");
	
	    User user = userRepository.findByUsername(username)
	            .orElseThrow(() -> {
	                System.out.println(
	                        "USER NOT FOUND IN DATABASE: [" + username + "]"
	                );
	
	                return new RuntimeException(
	                        "User not found with username: " + username
	                );
	            });
	
	    System.out.println(
	            "User found: [" + user.getUsername() + "]"
	    );
	
	    if (!passwordEncoder.matches(
	            oldPassword,
	            user.getPassword())) {
	
	        throw new RuntimeException(
	                "Old password is incorrect"
	        );
	    }
	
	    user.setPassword(
	            passwordEncoder.encode(newPassword)
	    );
	
	    userRepository.save(user);
	
	    System.out.println("Password changed successfully");
	}*/
}