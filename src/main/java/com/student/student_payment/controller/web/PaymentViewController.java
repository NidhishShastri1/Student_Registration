package com.student.student_payment.controller.web;

import java.util.Map;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.razorpay.Order;
import com.student.student_payment.model.Course;
import com.student.student_payment.model.Enrollment;
import com.student.student_payment.model.User;
import com.student.student_payment.service.CourseService;
import com.student.student_payment.service.EnrollmentService;
import com.student.student_payment.service.RazorpayService;
import com.student.student_payment.service.UserService;

@Controller
@RequestMapping("/web/payments")
public class PaymentViewController {

    private final RazorpayService razorpayService;
    private final EnrollmentService enrollmentService;
    private final CourseService courseService;
    private final UserService userService;

    public PaymentViewController(RazorpayService razorpayService,
                                 EnrollmentService enrollmentService,
                                 CourseService courseService,
                                 UserService userService) {
        this.razorpayService = razorpayService;
        this.enrollmentService = enrollmentService;
        this.courseService = courseService;
        this.userService = userService;
    }

    // CHECKOUT STEP
    @GetMapping("/checkout")
    public String checkout(@RequestParam Long courseId,
                           @RequestParam String email,
                           @RequestParam(required = false) String name,
                           Model model) {
        try {
            Course course = courseService.get(courseId);
            double amount = course.getPrice();

            // Create Razorpay order
            Order order = razorpayService.createOrder(amount, "INR", "rcpt_" + System.currentTimeMillis());
            String realOrderId = order.get("id");

            // Create or fetch user
            User user = userService.getOrCreateByEmail(email, name);

            // Create enrollment with REAL order ID
            Enrollment enrollment = enrollmentService.createPending(user, course, realOrderId);

            // Debug logs
            System.out.println("------------ CHECKOUT ------------");
            System.out.println("Course ID: " + courseId);
            System.out.println("Order ID (REAL): " + realOrderId);
            System.out.println("User: " + email);
            System.out.println("----------------------------------");

            model.addAttribute("order", order);
            model.addAttribute("course", course);
            model.addAttribute("user", user);
            model.addAttribute("enrollment", enrollment);

            return "payments/checkout";

        } catch (Exception e) {
            model.addAttribute("success", false);
            model.addAttribute("error", e.getMessage());
            return "payments/status";
        }
    }

    // CALLBACK FROM RAZORPAY
    @PostMapping("/callback")
    public String callback(@RequestParam Map<String, String> params, Model model) {

    	  System.out.println("CALLBACK PARAMS: " + params); 
        String paymentId = params.get("razorpay_payment_id");
        String orderId = params.get("razorpay_order_id");

        System.out.println("----- CALLBACK RECEIVED -----");
        System.out.println("Payment ID: " + paymentId);
        System.out.println("Order ID: " + orderId);
        System.out.println("------------------------------");

        if (paymentId == null || orderId == null) {
            model.addAttribute("success", false);
            model.addAttribute("error", "Missing payment/order ID");
            return "payments/status";
        }

        try {
            enrollmentService.markPaid(paymentId, orderId);
            model.addAttribute("success", true);
        } catch (Exception e) {
            model.addAttribute("success", false);
            model.addAttribute("error", e.getMessage());
        }

        return "payments/status";
    }

    @GetMapping("/status")
    public String status(@RequestParam(required = false) Boolean success,
                         @RequestParam(required = false) String error,
                         Model model) {

        model.addAttribute("success", success);
        model.addAttribute("error", error);
        return "payments/status";
    }
}
