package com.student.student_payment.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.student.student_payment.model.Enrollment;

public interface EnrollmentRepository extends JpaRepository<Enrollment, Long> {
    List<Enrollment> findByUserId(Long userId);
}
