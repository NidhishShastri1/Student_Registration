package com.student.student_payment.dto;

public class EnrollmentRequest {
    private Long courseId;
    private String userEmail;

    public Long getCourseId() { return courseId; }
    public void setCourseId(Long courseId) { this.courseId = courseId; }
    public String getUserEmail() { return userEmail; }
    public void setUserEmail(String userEmail) { this.userEmail = userEmail; }
}
