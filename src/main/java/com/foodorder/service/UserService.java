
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

    // Register a new user
    public User registerUser(User user) {

        if (userRepository.existsByEmail(user.getEmail())) {
            throw new IllegalArgumentException(
                    "Email is already registered"
            );
        }

        user.setPassword(
                passwordEncoder.encode(user.getPassword())
        );

        return userRepository.save(user);
    }

    // Login an existing user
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
