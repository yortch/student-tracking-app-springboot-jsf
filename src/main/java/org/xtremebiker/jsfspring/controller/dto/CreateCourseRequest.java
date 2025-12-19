package org.xtremebiker.jsfspring.controller.dto;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;

/**
 * Request DTO for creating/updating a course.
 */
public class CreateCourseRequest {

    @NotBlank(message = "Course name is required")
    @Size(max = 100, message = "Course name must not exceed 100 characters")
    private String courseName;

    @Size(max = 255, message = "Description must not exceed 255 characters")
    private String description;

    private Long teacherId;

    // Constructors
    public CreateCourseRequest() {
    }

    public CreateCourseRequest(String courseName, String description, Long teacherId) {
        this.courseName = courseName;
        this.description = description;
        this.teacherId = teacherId;
    }

    // Getters and Setters
    public String getCourseName() {
        return courseName;
    }

    public void setCourseName(String courseName) {
        this.courseName = courseName;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Long getTeacherId() {
        return teacherId;
    }

    public void setTeacherId(Long teacherId) {
        this.teacherId = teacherId;
    }
}
