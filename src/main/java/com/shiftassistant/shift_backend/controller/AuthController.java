package com.shiftassistant.shift_backend.controller;

import com.shiftassistant.shift_backend.model.User;
import com.shiftassistant.shift_backend.repository.UserRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public AuthController(UserRepository userRepository,
                          PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    // =============================
    // NURSE SIGNUP
    // =============================
    @PostMapping("/signup/nurse")
    public ResponseEntity<?> nurseSignup(@RequestBody User user) {

        if (userRepository.findByUsername(user.getUsername()).isPresent()) {
            return ResponseEntity.badRequest().body("Username already exists");
        }

        user.setRole("NURSE");
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        userRepository.save(user);

        return ResponseEntity.ok("Nurse registered successfully");
    }

    // =============================
    // DOCTOR SIGNUP
    // =============================
    @PostMapping("/signup/doctor")
    public ResponseEntity<?> doctorSignup(@RequestBody User user) {

        if (userRepository.findByUsername(user.getUsername()).isPresent()) {
            return ResponseEntity.badRequest().body("Username already exists");
        }

        user.setRole("DOCTOR");
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        userRepository.save(user);

        return ResponseEntity.ok("Doctor registered successfully");
    }

    // =============================
    // NURSE LOGIN
    // =============================
    @PostMapping("/login/nurse")
    public ResponseEntity<?> nurseLogin(@RequestBody User loginUser) {

        User user = userRepository.findByUsername(loginUser.getUsername())
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (!user.getRole().equals("NURSE")) {
            return ResponseEntity.badRequest().body("Access denied: Not a nurse");
        }

        if (!passwordEncoder.matches(loginUser.getPassword(), user.getPassword())) {
            return ResponseEntity.badRequest().body("Invalid password");
        }

        return ResponseEntity.ok("Nurse login successful");
    }

    // =============================
    // DOCTOR LOGIN
    // =============================
    @PostMapping("/login/doctor")
    public ResponseEntity<?> doctorLogin(@RequestBody User loginUser) {

        User user = userRepository.findByUsername(loginUser.getUsername())
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (!user.getRole().equals("DOCTOR")) {
            return ResponseEntity.badRequest().body("Access denied: Not a doctor");
        }

        if (!passwordEncoder.matches(loginUser.getPassword(), user.getPassword())) {
            return ResponseEntity.badRequest().body("Invalid password");
        }

        return ResponseEntity.ok("Doctor login successful");
    }
}