package com.student.student_payment.controller;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.student.student_payment.dto.AuthRequest;
import com.student.student_payment.dto.RegisterRequest;
import com.student.student_payment.service.UserService;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final UserService userService;

    @Value("${app.frontend.verify-url}")
    private String verifyBaseUrl;

    public AuthController(UserService userService) {
        this.userService = userService;
    }

    // ---------------------------
    // 1️⃣ Register User
    // ---------------------------
    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody RegisterRequest req) {
        try {
            userService.register(req.getName(), req.getEmail(), req.getPassword(), verifyBaseUrl);
            return ResponseEntity.ok("Registration successful. Check your email for verification link.");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    // ---------------------------
    // 2️⃣ Verify Email
    // ---------------------------
    @GetMapping("/verify")
    public ResponseEntity<?> verify(@RequestParam("token") String token) {
        boolean verified = userService.verify(token);
        if (verified) {
            return ResponseEntity.ok("Email verified successfully. You can now login.");
        } else {
            return ResponseEntity.badRequest().body("Invalid or expired verification token.");
        }
    }

    // ---------------------------
    // 3️⃣ Login
    // ---------------------------
    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody AuthRequest req) {
        var userOpt = userService.login(req.getEmail(), req.getPassword());
        if (userOpt.isPresent()) {
            return ResponseEntity.ok(userOpt.get());
        }
        return ResponseEntity.status(401).body("Invalid credentials or email not verified.");
    }
}
