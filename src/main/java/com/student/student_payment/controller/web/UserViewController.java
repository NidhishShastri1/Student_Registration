package com.student.student_payment.controller.web;

import java.util.Optional;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.student.student_payment.model.User;
import com.student.student_payment.service.UserService;

@Controller
@RequestMapping("/web/users")
public class UserViewController {

    private final UserService userService;

    public UserViewController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/register")
    public String registerForm(Model model) {
        return "users/register";
    }

    @PostMapping("/register")
    public String register(@RequestParam String name,
                           @RequestParam String email,
                           @RequestParam String password,
                           Model model) {

        String verifyBaseUrl = "http://localhost:8080/web/users/verify?token=";

        try {
            userService.register(name, email, password, verifyBaseUrl);
            model.addAttribute("msg", "Verification email sent!");
            return "users/login";
        } catch (Exception e) {
            model.addAttribute("error", e.getMessage());
            return "users/register";
        }
    }

    @GetMapping("/verify")
    public String verify(@RequestParam String token, Model model) {
        boolean ok = userService.verify(token);
        model.addAttribute("verified", ok);
        return "users/verified";
    }

    @GetMapping("/login")
    public String loginForm() {
        return "users/login";
    }

    @PostMapping("/login")
    public String login(@RequestParam String email,
                        @RequestParam String password,
                        Model model) {

        Optional<User> user = userService.login(email, password);

        if (user.isPresent()) {
            model.addAttribute("user", user.get());
            return "users/profile";
        }

        model.addAttribute("error", "Invalid login or email not verified.");
        return "users/login";
    }
}
