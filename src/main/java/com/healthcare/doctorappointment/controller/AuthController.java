package com.healthcare.doctorappointment.controller;

import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.logout.SecurityContextLogoutHandler;
import org.springframework.web.bind.annotation.PostMapping;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @GetMapping("/me")
    public ResponseEntity<?> getCurrentUser(
            Authentication authentication) {

        if (authentication == null ||
                !authentication.isAuthenticated()) {

            return ResponseEntity.status(401)
                    .body("User is not logged in.");
        }

        String role = authentication.getAuthorities()
                .stream()
                .findFirst()
                .map(GrantedAuthority::getAuthority)
                .orElse("UNKNOWN");

        return ResponseEntity.ok(
                Map.of(
                        "username", authentication.getName(),
                        "role", role
                )
        );
    }
    // LOGOUT
@PostMapping("/logout")
public ResponseEntity<?> logout(
        Authentication authentication,
        HttpServletRequest request,
        HttpServletResponse response) {

    new SecurityContextLogoutHandler().logout(
            request,
            response,
            authentication
    );

    SecurityContextHolder.clearContext();

    return ResponseEntity.ok(
            Map.of("message", "Logout successful!")
    );
}
}