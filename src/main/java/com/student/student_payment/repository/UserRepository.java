package com.student.student_payment.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.student.student_payment.model.User;

public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByEmail(String email);
    Optional<User> findByVerificationToken(String token);
}
