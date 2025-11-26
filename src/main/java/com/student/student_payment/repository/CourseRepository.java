package com.student.student_payment.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.student.student_payment.model.Course;

public interface CourseRepository extends JpaRepository<Course, Long> {

	Object getCourseById(Long id);
	
}
