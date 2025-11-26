package com.student.student_payment.service;

import java.util.Optional;
import java.util.UUID;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import com.student.student_payment.model.User;
import com.student.student_payment.repository.UserRepository;

@Service
public class UserService {

    // Required components
    private final UserRepository userRepository;
    private final JavaMailSender mailSender;

    // Create BCrypt encoder directly
    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    // Constructor injection for dependencies
    public UserService(UserRepository userRepository, JavaMailSender mailSender) {
        this.userRepository = userRepository;
        this.mailSender = mailSender;
    }

    // ----------------------------------------------------
    // REGISTER USER (with email verification)
    // ----------------------------------------------------
    public User register(String name, String email, String password, String baseUrl) {
        // Check if email already exists
        if (userRepository.findByEmail(email).isPresent()) {
            throw new RuntimeException("Email already registered");
        }

        // Generate a verification token
        String token = UUID.randomUUID().toString();

        // Create new user
        User user = new User();
        user.setName(name);
        user.setEmail(email);
        user.setPassword(encoder.encode(password)); // encrypt password
        user.setVerified(false);
        user.setVerificationToken(token);

        // Save user in DB
        userRepository.save(user);

        // Send email
        sendVerificationEmail(email, baseUrl + token);

        return user;
    }

    // ----------------------------------------------------
    // VERIFY USER ACCOUNT
    // ----------------------------------------------------
    public boolean verify(String token) {
        Optional<User> opt = userRepository.findByVerificationToken(token);
        if (opt.isEmpty()) return false;

        User u = opt.get();
        u.setVerified(true);
        u.setVerificationToken(null);
        userRepository.save(u);
        return true;
    }

    // ----------------------------------------------------
    // LOGIN METHOD
    // ----------------------------------------------------
    public Optional<User> login(String email, String password) {
        Optional<User> opt = userRepository.findByEmail(email);
        if (opt.isEmpty()) return Optional.empty();

        User user = opt.get();
        if (!user.isVerified()) return Optional.empty();

        // Compare hashed password
        if (encoder.matches(password, user.getPassword())) {
            return Optional.of(user);
        }
        return Optional.empty();
    }

    // ----------------------------------------------------
    // SEND EMAIL HELPER METHOD
    // ----------------------------------------------------
    private void sendVerificationEmail(String to, String verifyLink) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setTo(to);
            message.setSubject("Verify your email");
            message.setText("Please click the link below to verify your account:\n\n" + verifyLink);
            mailSender.send(message);
            System.out.println("Verification email sent to: " + to);
        } catch (Exception e) {
            System.out.println("Error sending email: " + e.getMessage());
        }
    }
    //Helper methods
    public Optional<User> findByEmail(String email) {
        return userRepository.findByEmail(email);
    }

    public User getOrCreateByEmail(String email, String nameIfMissing) {
        Optional<User> opt = userRepository.findByEmail(email);
        if (opt.isPresent()) return opt.get();

        User u = new User();
        u.setName((nameIfMissing != null && !nameIfMissing.isBlank())
                ? nameIfMissing
                : email.split("@")[0]);

        u.setEmail(email);
        u.setPassword(encoder.encode(UUID.randomUUID().toString()));
        u.setVerified(true);
        u.setVerificationToken(null);

        userRepository.save(u);
        return u;
    }

    
    

}
