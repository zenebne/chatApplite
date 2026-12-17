package com.example.chatapp.controller;

import com.example.chatapp.User;
import com.example.chatapp.UserRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

@RestController
public class AuthController {

    private final UserRepository userRepository;

    public AuthController(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @PostMapping("/register")
    public ResponseEntity<String> register(@RequestBody User user) {
        String username = user.getUsername() == null ? "" : user.getUsername().trim();
        String password = user.getPassword() == null ? "" : user.getPassword().trim();
        if (username.isEmpty() || password.isEmpty())
            return ResponseEntity.badRequest().body("Username and password cannot be empty.");
        if (userRepository.existsByUsername(username))
            return ResponseEntity.badRequest().body("Username is already taken.");
        userRepository.save(new User(username, password));
        return ResponseEntity.ok("User registered successfully.");
    }

    @PostMapping("/login")
    public ResponseEntity<String> login(@RequestBody User loginRequest) {
        String username = loginRequest.getUsername() == null ? "" : loginRequest.getUsername().trim();
        String password = loginRequest.getPassword() == null ? "" : loginRequest.getPassword().trim();
        Optional<User> userOpt = userRepository.findByUsername(username);
        if (userOpt.isPresent() && userOpt.get().getPassword().equals(password))
            return ResponseEntity.ok(username);
        return ResponseEntity.status(401).body("Invalid username or password.");
    }
}
