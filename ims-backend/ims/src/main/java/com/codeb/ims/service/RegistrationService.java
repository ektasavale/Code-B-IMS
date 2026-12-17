package com.codeb.ims.service;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;


import com.codeb.ims.entity.User;
import com.codeb.ims.repository.UserRepository;


import com.codeb.ims.dto.LoginRequest;
import com.codeb.ims.dto.LoginResponse;


@Service
public class RegistrationService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public RegistrationService(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder) {

        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }


public User registerUser(User user) {

    // Check whether email already exists
    if (userRepository.existsByEmail(user.getEmail())) {
        throw new RuntimeException("Email is already registered!");
    }

    // Always assign SALES_PERSON for public registration
    user.setRole("SALES_PERSON");

    // Hash the password
    user.setPasswordHash(
        passwordEncoder.encode(user.getPasswordHash())
    );

    // Set default status
    user.setStatus("active");

    // Save user in database
    return userRepository.save(user);
}


public User createUserByAdmin(User user) {

    // Check duplicate email
    if (userRepository.existsByEmail(user.getEmail())) {
        throw new RuntimeException("Email is already registered!");
    }

    // Allow only valid roles
    if (!"ADMIN".equalsIgnoreCase(user.getRole())
            && !"SALES_PERSON".equalsIgnoreCase(user.getRole())) {
        throw new RuntimeException("Invalid user role!");
    }

    // Normalize role
    user.setRole(user.getRole().toUpperCase());

    // Encrypt password
    user.setPasswordHash(
        passwordEncoder.encode(user.getPasswordHash())
    );

    // Set default account status
    user.setStatus("active");

    // Save user
    return userRepository.save(user);
}



    public LoginResponse loginUser(LoginRequest request) {

    // Find user by email
    User user = userRepository.findByEmail(request.getEmail())
            .orElseThrow(() ->
                new RuntimeException("Invalid email or password!"));

    // Check account status
    if (!"active".equalsIgnoreCase(user.getStatus())) {
        throw new RuntimeException("Your account is inactive!");
    }

    // Verify password
    if (!passwordEncoder.matches(
            request.getPassword(), user.getPasswordHash())) {

        throw new RuntimeException("Invalid email or password!");
    }

    // Return safe user information
    return new LoginResponse(
            "Login successful!",
            user.getUserId(),
            user.getFullName(),
            user.getEmail(),
            user.getRole()
    );
    }

}
