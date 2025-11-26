package com.student.student_payment.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.student.student_payment.model.Course;
import com.student.student_payment.model.Enrollment;
import com.student.student_payment.model.User;
import com.student.student_payment.repository.EnrollmentRepository;

@Service
public class EnrollmentService {
    private final EnrollmentRepository repo;
    public EnrollmentService(EnrollmentRepository repo) { this.repo = repo; }

    public Enrollment createPending(User user, Course course, String orderId) {
        Enrollment e = new Enrollment();
        e.setUser(user);
        e.setCourse(course);
        e.setPaymentStatus("PENDING");
        e.setRazorpayOrderId(orderId);
        return repo.save(e);
    }

    public void markPaid(String paymentId, String orderId) {
        List<Enrollment> list = repo.findAll();
        for (Enrollment e : list) {
            if (orderId.equals(e.getRazorpayOrderId())) {
                e.setPaymentStatus("PAID");
                e.setRazorpayPaymentId(paymentId);
                repo.save(e);
                return;
            }
        }
        throw new RuntimeException("Order ID not found for payment");
    }

    public List<Enrollment> listAll() { return repo.findAll(); }
}
