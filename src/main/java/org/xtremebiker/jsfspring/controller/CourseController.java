package org.xtremebiker.jsfspring.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.xtremebiker.jsfspring.Service.CourseService;
import org.xtremebiker.jsfspring.Service.TeacherService;
import org.xtremebiker.jsfspring.controller.dto.CourseDTO;
import org.xtremebiker.jsfspring.controller.dto.CreateCourseRequest;
import org.xtremebiker.jsfspring.view.Course;
import org.xtremebiker.jsfspring.view.Teacher;

import javax.validation.Valid;
import java.util.List;
import java.util.stream.Collectors;

/**
 * REST API Controller for Course management operations.
 * Provides CRUD operations and teacher assignment functionality.
 */
@RestController
@RequestMapping("/api/v1/courses")
@CrossOrigin(origins = "*", maxAge = 3600)
public class CourseController {

    @Autowired
    private CourseService courseService;

    @Autowired
    private TeacherService teacherService;

    /**
     * Get all courses with pagination support
     * @param pageable Pagination parameters
     * @return Page of courses
     */
    @GetMapping
    public ResponseEntity<Page<CourseDTO>> getAllCourses(Pageable pageable) {
        List<Course> courses = courseService.findAllCourses();
        List<CourseDTO> courseDTOs = courses.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
        
        int start = (int) pageable.getOffset();
        int end = Math.min((start + pageable.getPageSize()), courseDTOs.size());
        
        if (start > courseDTOs.size()) {
            return ResponseEntity.ok(new PageImpl<>(List.of(), pageable, courseDTOs.size()));
        }
        
        Page<CourseDTO> page = new PageImpl<>(
                courseDTOs.subList(start, end),
                pageable,
                courseDTOs.size()
        );
        
        return ResponseEntity.ok(page);
    }

    /**
     * Get available courses for enrollment
     * @return List of available courses
     */
    @GetMapping("/available")
    public ResponseEntity<List<CourseDTO>> getAvailableCourses() {
        List<Course> courses = courseService.findAllCourses();
        List<CourseDTO> courseDTOs = courses.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
        return ResponseEntity.ok(courseDTOs);
    }

    /**
     * Get a course by ID
     * @param id Course ID
     * @return Course details
     */
    @GetMapping("/{id}")
    public ResponseEntity<CourseDTO> getCourseById(@PathVariable Long id) {
        Course course = courseService.findCourseById(id);
        if (course == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(convertToDTO(course));
    }

    /**
     * Create a new course
     * @param request Course data with optional teacher ID
     * @return Created course
     */
    @PostMapping
    public ResponseEntity<CourseDTO> createCourse(@Valid @RequestBody CreateCourseRequest request) {
        Course course = new Course();
        course.setCourseName(request.getCourseName());
        course.setDescription(request.getDescription());
        
        // Assign teacher if provided
        if (request.getTeacherId() != null) {
            Teacher teacher = teacherService.findTeacherById(request.getTeacherId());
            if (teacher != null) {
                course.setTeacher(teacher);
            }
        }
        
        courseService.saveCourse(course);
        return ResponseEntity.status(HttpStatus.CREATED).body(convertToDTO(course));
    }

    /**
     * Update an existing course
     * @param id Course ID
     * @param request Updated course data
     * @return Updated course
     */
    @PutMapping("/{id}")
    public ResponseEntity<CourseDTO> updateCourse(
            @PathVariable Long id,
            @Valid @RequestBody CreateCourseRequest request) {
        Course existingCourse = courseService.findCourseById(id);
        if (existingCourse == null) {
            return ResponseEntity.notFound().build();
        }
        
        existingCourse.setCourseName(request.getCourseName());
        existingCourse.setDescription(request.getDescription());
        
        // Update teacher assignment
        if (request.getTeacherId() != null) {
            Teacher teacher = teacherService.findTeacherById(request.getTeacherId());
            existingCourse.setTeacher(teacher);
        } else {
            existingCourse.setTeacher(null);
        }
        
        courseService.saveCourse(existingCourse);
        return ResponseEntity.ok(convertToDTO(existingCourse));
    }

    /**
     * Delete a course
     * @param id Course ID
     * @return No content on success
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCourse(@PathVariable Long id) {
        Course existingCourse = courseService.findCourseById(id);
        if (existingCourse == null) {
            return ResponseEntity.notFound().build();
        }
        courseService.deleteCourseById(id);
        return ResponseEntity.noContent().build();
    }

    // Helper method for DTO conversion
    private CourseDTO convertToDTO(Course course) {
        CourseDTO dto = new CourseDTO();
        dto.setCourseId(course.getCourseId());
        dto.setCourseName(course.getCourseName());
        dto.setDescription(course.getDescription());
        if (course.getTeacher() != null) {
            dto.setTeacherId(course.getTeacher().getTeacherId());
            dto.setTeacherName(course.getTeacher().getTeacherName());
        }
        return dto;
    }
}
