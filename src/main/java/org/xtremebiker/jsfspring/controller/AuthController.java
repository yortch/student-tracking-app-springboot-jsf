package org.xtremebiker.jsfspring.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;
import org.xtremebiker.jsfspring.Repository.UserRepository;
import org.xtremebiker.jsfspring.controller.dto.AuthResponse;
import org.xtremebiker.jsfspring.controller.dto.LoginRequest;
import org.xtremebiker.jsfspring.controller.dto.UserDTO;
import org.xtremebiker.jsfspring.view.User;

import javax.validation.Valid;
import java.security.Principal;
import java.util.HashMap;
import java.util.Map;

/**
 * REST API Controller for Authentication operations.
 * Handles login, logout, and current user information.
 * 
 * Note: This is a basic implementation using session-based auth.
 * For production Angular apps, implement JWT token-based authentication.
 */
@RestController
@RequestMapping("/api/v1/auth")
@CrossOrigin(origins = "*", maxAge = 3600)
public class AuthController {

    @Autowired
    private UserRepository userRepository;

    @Autowired(required = false)
    private AuthenticationManager authenticationManager;

    /**
     * Authenticate user and return session/token
     * @param loginRequest Login credentials
     * @return Authentication response with user info
     */
    @PostMapping("/login")
    public ResponseEntity<?> login(@Valid @RequestBody LoginRequest loginRequest) {
        try {
            // If AuthenticationManager is configured
            if (authenticationManager != null) {
                Authentication authentication = authenticationManager.authenticate(
                        new UsernamePasswordAuthenticationToken(
                                loginRequest.getUsername(),
                                loginRequest.getPassword()
                        )
                );
                SecurityContextHolder.getContext().setAuthentication(authentication);
            }

            // Get user details
            User user = userRepository.findByUsername(loginRequest.getUsername());
            if (user == null) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
            }
            
            AuthResponse response = new AuthResponse();
            response.setUsername(user.getUsername());
            response.setRole(user.getRole() != null ? user.getRole().getRoleName() : null);
            // In production, generate JWT token here
            response.setToken("session-based-auth");
            return ResponseEntity.ok(response);
        } catch (AuthenticationException e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", "Invalid username or password");
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(error);
        }
    }

    /**
     * Logout current user
     * @return Success message
     */
    @PostMapping("/logout")
    public ResponseEntity<Map<String, String>> logout() {
        SecurityContextHolder.clearContext();
        Map<String, String> response = new HashMap<>();
        response.put("message", "Logged out successfully");
        return ResponseEntity.ok(response);
    }

    /**
     * Get current authenticated user information
     * @param principal Current authenticated user
     * @return Current user details
     */
    @GetMapping("/me")
    public ResponseEntity<UserDTO> getCurrentUser(Principal principal) {
        if (principal == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        User user = userRepository.findByUsername(principal.getName());
        if (user == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        
        UserDTO dto = new UserDTO();
        dto.setId(user.getId());
        dto.setUsername(user.getUsername());
        if (user.getRole() != null) {
            dto.setRoleName(user.getRole().getRoleName());
            dto.setRoleId(user.getRole().getId());
        }
        return ResponseEntity.ok(dto);
    }

    /**
     * Check if user is authenticated
     * @param principal Current authenticated user
     * @return Authentication status
     */
    @GetMapping("/check")
    public ResponseEntity<Map<String, Object>> checkAuth(Principal principal) {
        Map<String, Object> response = new HashMap<>();
        response.put("authenticated", principal != null);
        if (principal != null) {
            response.put("username", principal.getName());
        }
        return ResponseEntity.ok(response);
    }
}
