package com.student.student_payment.controller.web;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import com.student.student_payment.model.Course;
import com.student.student_payment.service.CourseService;

@Controller
@RequestMapping("/web/courses")
public class CourseViewController {

    private final CourseService courseService;

    public CourseViewController(CourseService courseService) {
        this.courseService = courseService;
    }

    // LIST ALL COURSES
    @GetMapping
    public String list(Model model) {
        model.addAttribute("courses", courseService.list());
        return "courses/list";
    }

    // VIEW COURSE DETAILS
    @GetMapping("/{id}")
    public String detail(@PathVariable Long id, Model model) {
        model.addAttribute("course", courseService.get(id));
        return "courses/detail";
    }

    // CREATE FORM
    @GetMapping("/new")
    public String createForm(Model model) {
        model.addAttribute("course", new Course());
        return "courses/form";
    }

    // SAVE CREATED COURSE
    @PostMapping("/save")
    public String save(@ModelAttribute Course course) {
        courseService.create(course);
        return "redirect:/web/courses";
    }

    // EDIT FORM
    @GetMapping("/edit/{id}")
    public String edit(@PathVariable Long id, Model model) {
        model.addAttribute("course", courseService.get(id));
        return "courses/form";
    }

    // UPDATE COURSE
    @PostMapping("/update/{id}")
    public String update(@PathVariable Long id, @ModelAttribute Course course) {
        courseService.update(id, course);
        return "redirect:/web/courses";
    }

    // DELETE COURSE
    @GetMapping("/delete/{id}")
    public String delete(@PathVariable Long id) {
        courseService.delete(id);
        return "redirect:/web/courses";
    }
}
