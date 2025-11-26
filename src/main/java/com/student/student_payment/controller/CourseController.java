package com.student.student_payment.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.student.student_payment.model.Course;
import com.student.student_payment.service.CourseService;

@RestController
@RequestMapping("/api/courses")
public class CourseController {

    private final CourseService courseService;
    public CourseController(CourseService courseService) { this.courseService = courseService; }

    @GetMapping
    public List<Course> list() { return courseService.list(); }

    @GetMapping("/{id}")
    public Course get(@PathVariable Long id) { return courseService.get(id); }

    @PostMapping
    public Course create(@RequestBody Course c) { return courseService.create(c); }

    @PutMapping("/{id}")
    public Course update(@PathVariable Long id, @RequestBody Course c) { return courseService.update(id, c); }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> delete(@PathVariable Long id) {
        courseService.delete(id);
        return ResponseEntity.ok("Deleted successfully");
    }
}
