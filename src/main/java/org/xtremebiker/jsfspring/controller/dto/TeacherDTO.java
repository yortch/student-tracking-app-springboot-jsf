package org.xtremebiker.jsfspring.controller.dto;

import javax.validation.constraints.Email;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;
import java.util.List;

/**
 * Data Transfer Object for Teacher entity.
 * Maps to Teacher entity with fields: teacherId (Long), teacherName, email, phoneNumber, courses
 */
public class TeacherDTO {

    private Long teacherId;

    @NotBlank(message = "Teacher name is required")
    @Size(max = 50, message = "Teacher name must not exceed 50 characters")
    private String teacherName;

    @NotBlank(message = "Email is required")
    @Email(message = "Email must be valid")
    @Size(max = 100, message = "Email must not exceed 100 characters")
    private String email;

    @Size(max = 15, message = "Phone number must not exceed 15 characters")
    private String phoneNumber;

    private List<CourseDTO> courses;

    // Constructors
    public TeacherDTO() {
    }

    public TeacherDTO(Long teacherId, String teacherName, String email, String phoneNumber) {
        this.teacherId = teacherId;
        this.teacherName = teacherName;
        this.email = email;
        this.phoneNumber = phoneNumber;
    }

    // Getters and Setters
    public Long getTeacherId() {
        return teacherId;
    }

    public void setTeacherId(Long teacherId) {
        this.teacherId = teacherId;
    }

    public String getTeacherName() {
        return teacherName;
    }

    public void setTeacherName(String teacherName) {
        this.teacherName = teacherName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    public List<CourseDTO> getCourses() {
        return courses;
    }

    public void setCourses(List<CourseDTO> courses) {
        this.courses = courses;
    }
}
