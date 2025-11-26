package com.student.student_payment.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.student.student_payment.model.Course;
import com.student.student_payment.repository.CourseRepository;

@Service
public class CourseService {
    private final CourseRepository repo;
    public CourseService(CourseRepository repo) { this.repo = repo; }

    public Course create(Course c) { return repo.save(c); }
    public Course update(Long id, Course c) { c.setId(id); return repo.save(c); }
    public void delete(Long id) { repo.deleteById(id); }
    public List<Course> list() { return repo.findAll(); }
    public Course get(Long id) { return repo.findById(id).orElseThrow(() -> new RuntimeException("Not found")); }
  
}
