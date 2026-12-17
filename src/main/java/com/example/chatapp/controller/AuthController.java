package com.example.chatapp.controller;

import com.example.chatapp.User;
import com.example.chatapp.UserDTO;
import com.example.chatapp.UserRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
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

    @GetMapping("/users")
    public List<UserDTO> getUsers() {
        return userRepository.findAll().stream()
                .map(u -> new UserDTO(u.getUsername(), u.getStatus(), u.getPersonalMessage()))
                .toList();
    }

    @PostMapping("/updateStatus")
    public ResponseEntity<String> updateStatus(@RequestBody UserDTO request) {
        Optional<User> userOpt = request.getUsername() == null ? Optional.empty()
                : userRepository.findByUsername(request.getUsername());
        if (userOpt.isEmpty()) return ResponseEntity.status(404).body("User not found.");
        User user = userOpt.get();
        user.setStatus(request.getStatus() != null ? request.getStatus() : "Online");
        userRepository.save(user);
        return ResponseEntity.ok("Status updated.");
    }

    @PostMapping("/updatePersonalMessage")
    public ResponseEntity<String> updatePersonalMessage(@RequestBody UserDTO request) {
        Optional<User> userOpt = request.getUsername() == null ? Optional.empty()
                : userRepository.findByUsername(request.getUsername());
        if (userOpt.isEmpty()) return ResponseEntity.status(404).body("User not found.");
        User user = userOpt.get();
        user.setPersonalMessage(request.getPersonalMessage() != null ? request.getPersonalMessage() : "");
        userRepository.save(user);
        return ResponseEntity.ok("Personal message updated.");
    }
}
