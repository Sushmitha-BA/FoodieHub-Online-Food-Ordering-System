
package com.foodorder.service;

import com.foodorder.model.User;
import com.foodorder.repository.UserRepository;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class UserService {

    private final UserRepository userRepository;

    private final BCryptPasswordEncoder passwordEncoder =
            new BCryptPasswordEncoder();

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    // Register a new customer
    public User registerUser(User user) {

        // Check whether email is already registered
        if (userRepository.existsByEmail(user.getEmail())) {
            throw new IllegalArgumentException(
                    "Email is already registered"
            );
        }

        // Encrypt the password using BCrypt
        user.setPassword(
                passwordEncoder.encode(user.getPassword())
        );

        // Always assign CUSTOMER role during registration
        user.setRole("ROLE_CUSTOMER");

        // Save customer details in the database
        return userRepository.save(user);
    }

    // Validate an existing user's credentials
    public boolean loginUser(String email, String password) {

        Optional<User> user =
                userRepository.findByEmail(email);

        return user.isPresent()
                && passwordEncoder.matches(
                        password,
                        user.get().getPassword()
                );
    }
}
