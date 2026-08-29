
package com.employee.controller;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import com.employee.dto.ChangePasswordRequest;
import com.employee.annotation.AuditAction;
import com.employee.dto.ForgotPasswordRequest;
import com.employee.dto.JwtResponse;
import com.employee.dto.LoginRequest;
import com.employee.dto.RegisterRequest;
import com.employee.dto.ResetPasswordRequest;
import com.employee.security.JwtService;
import com.employee.service.PasswordResetService;
import com.employee.service.UserService;

import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.mail.MessagingException;
import jakarta.validation.Valid;


@RestController
@RequestMapping("/api/auth")
@Tag(name = "Employee Controller", description = "Employee Management APIs")
@SecurityRequirement(name = "Bearer Authentication")
public class AuthController {

    private final JwtService jwtService;
    private final UserService userService;
    private final AuthenticationManager authenticationManager;
    private final PasswordResetService passwordResetService;
    

    public AuthController(
            JwtService jwtService,
            UserService userService,
            AuthenticationManager authenticationManager,
            PasswordResetService passwordResetService) {

        this.jwtService = jwtService;
        this.userService = userService;
        this.authenticationManager = authenticationManager;
        this.passwordResetService = passwordResetService;
    }

    // Register API
   
    @PostMapping("/register")
    public ResponseEntity<String> register(@Valid @RequestBody RegisterRequest request) {

        String message = userService.registerUser(request);

        return new ResponseEntity<>(message, HttpStatus.CREATED);
    }

    // Login API
   
    @PostMapping("/login")
    public JwtResponse login(@RequestBody LoginRequest request) {

        Authentication authentication =
                authenticationManager.authenticate(
                        new UsernamePasswordAuthenticationToken(
                                request.getUsername(),
                                request.getPassword()));

        String token = jwtService.generateToken(authentication.getName());

        return new JwtResponse(token);
    }
    
    @PostMapping("/forgot-password")
    public ResponseEntity<String> forgotPassword(
            @Valid @RequestBody ForgotPasswordRequest request)
            throws MessagingException {

        passwordResetService.forgotPassword(request.getEmail());

        return ResponseEntity.ok("Password reset link has been sent.");
    }
    
    @PostMapping("/reset-password")
    public ResponseEntity<String> resetPassword(
            @Valid @RequestBody ResetPasswordRequest request) {

        passwordResetService.resetPassword(
                request.getToken(),
                request.getNewPassword());

        return ResponseEntity.ok(
                "Password reset successfully.");
    }
    
	/* @PostMapping("/change-password")
	public ResponseEntity<String> changePassword(
	        @Valid @RequestBody ChangePasswordRequest request) {
	
	    Authentication authentication =
	            SecurityContextHolder.getContext().getAuthentication();
	
	    String username = authentication.getName();
	
	    userService.changePassword(
	            username,
	            request.getOldPassword(),
	            request.getNewPassword());
	
	    return ResponseEntity.ok("Password changed successfully.");
	}*/
    
    @PostMapping("/change-password")
    public ResponseEntity<String> changePassword(
            @Valid @RequestBody ChangePasswordRequest request) {

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null ||
                !authentication.isAuthenticated() ||
                "anonymousUser".equals(authentication.getName())) {

            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body("User is not authenticated");
        }

        String username = authentication.getName();

        System.out.println("Authenticated user: " + username);

        userService.changePassword(
                username,
                request.getOldPassword(),
                request.getNewPassword());

        return ResponseEntity.ok(
                "Password changed successfully.");
    }
}