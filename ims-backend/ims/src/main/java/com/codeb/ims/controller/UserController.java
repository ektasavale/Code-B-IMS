package com.codeb.ims.controller;
import jakarta.servlet.http.HttpServletRequest;


import jakarta.servlet.http.HttpSession;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import com.codeb.ims.dto.LoginResponse;
import com.codeb.ims.entity.User;
import com.codeb.ims.security.CustomUserDetails;
import com.codeb.ims.service.RegistrationService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import com.codeb.ims.dto.LoginRequest;
@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "http://localhost:5173")
public class UserController {
	private final AuthenticationManager authenticationManager;
    private final RegistrationService registrationService;
    
    public UserController(
            RegistrationService registrationService,
            AuthenticationManager authenticationManager) {

        this.registrationService = registrationService;
        this.authenticationManager = authenticationManager;
    }
    

@PostMapping("/logout")
public ResponseEntity<?> logoutUser(HttpServletRequest request) {

    HttpSession session = request.getSession(false);

    if (session != null) {
        session.invalidate();
    }

    SecurityContextHolder.clearContext();

    return ResponseEntity.ok(
        Map.of("message", "Logout successful!")
    );
}


    @PostMapping("/register")
    public ResponseEntity<?> registerUser(@RequestBody User user) {

        try {
            User savedUser = registrationService.registerUser(user);

            return ResponseEntity.status(HttpStatus.CREATED).body(
                Map.of(
                    "message", "User registered successfully!",
                    "userId", savedUser.getUserId(),
                    "fullName", savedUser.getFullName(),
                    "email", savedUser.getEmail(),
                    "role", savedUser.getRole(),
                    "status", savedUser.getStatus()
                )
            );

        } catch (RuntimeException e) {

            return ResponseEntity.badRequest().body(
                Map.of("message", e.getMessage())
            );
        }
    }


@PostMapping("/admin/create-user")
@org.springframework.security.access.prepost.PreAuthorize("hasRole('ADMIN')")
public ResponseEntity<?> createUserByAdmin(@RequestBody User user) {

    try {
        User savedUser = registrationService.createUserByAdmin(user);

        return ResponseEntity.status(HttpStatus.CREATED).body(
            Map.of(
                "message", "User created successfully by Admin!",
                "userId", savedUser.getUserId(),
                "fullName", savedUser.getFullName(),
                "email", savedUser.getEmail(),
                "role", savedUser.getRole(),
                "status", savedUser.getStatus()
            )
        );

    } catch (RuntimeException e) {
        return ResponseEntity.badRequest().body(
            Map.of("message", e.getMessage())
        );
    }
}

@PostMapping("/login")
public ResponseEntity<?> loginUser(
        @RequestBody LoginRequest request,
        HttpServletRequest httpRequest) {

    try {
        Authentication authentication =
                authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                        request.getEmail(),
                        request.getPassword()
                    )
                );

        SecurityContext securityContext =
                SecurityContextHolder.createEmptyContext();

        securityContext.setAuthentication(authentication);
        SecurityContextHolder.setContext(securityContext);

        HttpSession session = httpRequest.getSession(true);

        session.setAttribute(
            HttpSessionSecurityContextRepository
                .SPRING_SECURITY_CONTEXT_KEY,
            securityContext
        );

        CustomUserDetails userDetails =
                (CustomUserDetails) authentication.getPrincipal();

        LoginResponse response = new LoginResponse(
            "Login successful!",
            userDetails.getUserId(),
            userDetails.getFullName(),
            userDetails.getUsername(),
            userDetails.getAuthorities().iterator().next().getAuthority()
        );

        return ResponseEntity.ok(response);

    } catch (Exception e) {
        SecurityContextHolder.clearContext();

        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(Map.of("message", "Invalid email or password!"));
    }
}

}
