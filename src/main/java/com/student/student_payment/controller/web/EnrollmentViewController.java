package com.student.student_payment.controller.web;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.student.student_payment.model.Course;
import com.student.student_payment.model.Enrollment;
import com.student.student_payment.model.User;
import com.student.student_payment.service.CourseService;
import com.student.student_payment.service.EnrollmentService;
import com.student.student_payment.service.UserService;

@Controller
@RequestMapping("/web/enrollments")
public class EnrollmentViewController {

    private final EnrollmentService enrollmentService;
    private final CourseService courseService;
    private final UserService userService;

    public EnrollmentViewController(EnrollmentService enrollmentService,
                                    CourseService courseService,
                                    UserService userService) {
        this.enrollmentService = enrollmentService;
        this.courseService = courseService;
        this.userService = userService;
    }

    // LIST ALL ENROLLMENTS
    @GetMapping
    public String listAll(Model model) {
        model.addAttribute("enrollments", enrollmentService.listAll());
        return "enrollments/list";
    }

    // FORM TO CHOOSE COURSE + ENTER EMAIL
    @GetMapping("/new")
    public String newForm(@RequestParam(required = false) Long courseId, Model model) {
        model.addAttribute("courses", courseService.list());
        model.addAttribute("email", ""); // user enters email manually

        if (courseId != null) {
            model.addAttribute("selectedCourse", courseService.get(courseId));
        }

        return "enrollments/form";
    }

    // CREATE PENDING ENROLLMENT (BEFORE PAYMENT)
    @PostMapping("/create")
    public String createPending(
            @RequestParam Long courseId,
            @RequestParam String email,
            @RequestParam(required = false) String name,
            Model model) {

        Course course = courseService.get(courseId);
        User user = userService.getOrCreateByEmail(email, name);
 // your real method (will confirm later)

        // temporary orderId (actual value created in Razorpay step)
        String orderId = "TEMP-ORDER-" + System.currentTimeMillis();

        Enrollment enrollment = enrollmentService.createPending(user, course, orderId);

        model.addAttribute("enrollment", enrollment);
        return "redirect:/web/payments/checkout"
        + "?courseId=" + courseId
        + "&email=" + email
        + "&name=" + (name == null ? "" : name)
        + "&orderId=" + orderId;
    }
}
