package com.student.student_payment.controller;

import java.util.HashMap;
import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.student.student_payment.model.Course;
import com.student.student_payment.model.Enrollment;
import com.student.student_payment.model.User;
import com.student.student_payment.repository.CourseRepository;
import com.student.student_payment.repository.UserRepository;
import com.student.student_payment.service.EnrollmentService;
import com.student.student_payment.service.RazorpayService;

@RestController
@RequestMapping("/api/enroll")
public class EnrollmentController {

    private final UserRepository userRepo;
    private final CourseRepository courseRepo;
    private final RazorpayService razorpayService;
    private final EnrollmentService enrollmentService;

    public EnrollmentController(UserRepository userRepo, CourseRepository courseRepo,
                                RazorpayService razorpayService, EnrollmentService enrollmentService) {
        this.userRepo = userRepo;
        this.courseRepo = courseRepo;
        this.razorpayService = razorpayService;
        this.enrollmentService = enrollmentService;
    }

    @PostMapping("/{courseId}")
    public ResponseEntity<?> enroll(@PathVariable Long courseId, @RequestParam Long userId) {
        User user = userRepo.findById(userId).orElse(null);
        if (user == null) return ResponseEntity.badRequest().body("User not found");
        if (!user.isVerified()) return ResponseEntity.status(403).body("Email not verified");

        Course course = courseRepo.findById(courseId).orElseThrow(() -> new RuntimeException("Course not found"));

        try {
            var order = razorpayService.createOrder(course.getPrice(), "INR", "receipt_" + System.currentTimeMillis());
            String orderId = order.get("id").toString();

            Enrollment enrollment = enrollmentService.createPending(user, course, orderId);
            Map<String, Object> response = new HashMap<>();
            response.put("orderId", orderId);
            response.put("razorpayOrder", order.toJson().toString()); 
            response.put("enrollmentId", enrollment.getId());
             

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.status(500).body("Error: " + e.getMessage());
        }
    }
}
