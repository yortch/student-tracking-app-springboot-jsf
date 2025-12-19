package org.xtremebiker.jsfspring.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.xtremebiker.jsfspring.Service.TeacherService;
import org.xtremebiker.jsfspring.controller.dto.TeacherDTO;
import org.xtremebiker.jsfspring.controller.dto.CourseDTO;
import org.xtremebiker.jsfspring.view.Teacher;
import org.xtremebiker.jsfspring.view.Course;

import javax.validation.Valid;
import java.util.List;
import java.util.stream.Collectors;

/**
 * REST API Controller for Teacher management operations.
 * Provides CRUD operations and course assignment functionality.
 */
@RestController
@RequestMapping("/api/v1/teachers")
@CrossOrigin(origins = "*", maxAge = 3600)
public class TeacherController {

    @Autowired
    private TeacherService teacherService;

    /**
     * Get all teachers with pagination support
     * @param pageable Pagination parameters
     * @return Page of teachers
     */
    @GetMapping
    public ResponseEntity<Page<TeacherDTO>> getAllTeachers(Pageable pageable) {
        List<Teacher> teachers = teacherService.findAllTeachers();
        List<TeacherDTO> teacherDTOs = teachers.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
        
        int start = (int) pageable.getOffset();
        int end = Math.min((start + pageable.getPageSize()), teacherDTOs.size());
        
        if (start > teacherDTOs.size()) {
            return ResponseEntity.ok(new PageImpl<>(List.of(), pageable, teacherDTOs.size()));
        }
        
        Page<TeacherDTO> page = new PageImpl<>(
                teacherDTOs.subList(start, end),
                pageable,
                teacherDTOs.size()
        );
        
        return ResponseEntity.ok(page);
    }

    /**
     * Get a teacher by ID
     * @param id Teacher ID
     * @return Teacher details
     */
    @GetMapping("/{id}")
    public ResponseEntity<TeacherDTO> getTeacherById(@PathVariable Long id) {
        Teacher teacher = teacherService.findTeacherById(id);
        if (teacher == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(convertToDTO(teacher));
    }

    /**
     * Create a new teacher
     * @param teacherDTO Teacher data
     * @return Created teacher
     */
    @PostMapping
    public ResponseEntity<TeacherDTO> createTeacher(@Valid @RequestBody TeacherDTO teacherDTO) {
        Teacher teacher = convertToEntity(teacherDTO);
        teacherService.saveTeacher(teacher);
        return ResponseEntity.status(HttpStatus.CREATED).body(convertToDTO(teacher));
    }

    /**
     * Update an existing teacher
     * @param id Teacher ID
     * @param teacherDTO Updated teacher data
     * @return Updated teacher
     */
    @PutMapping("/{id}")
    public ResponseEntity<TeacherDTO> updateTeacher(
            @PathVariable Long id,
            @Valid @RequestBody TeacherDTO teacherDTO) {
        Teacher existingTeacher = teacherService.findTeacherById(id);
        if (existingTeacher == null) {
            return ResponseEntity.notFound().build();
        }
        
        existingTeacher.setTeacherName(teacherDTO.getTeacherName());
        existingTeacher.setEmail(teacherDTO.getEmail());
        existingTeacher.setPhoneNumber(teacherDTO.getPhoneNumber());
        
        teacherService.saveTeacher(existingTeacher);
        return ResponseEntity.ok(convertToDTO(existingTeacher));
    }

    /**
     * Delete a teacher
     * @param id Teacher ID
     * @return No content on success
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTeacher(@PathVariable Long id) {
        Teacher existingTeacher = teacherService.findTeacherById(id);
        if (existingTeacher == null) {
            return ResponseEntity.notFound().build();
        }
        teacherService.deleteTeacherById(id);
        return ResponseEntity.noContent().build();
    }

    /**
     * Get courses assigned to a teacher
     * @param id Teacher ID
     * @return List of assigned courses
     */
    @GetMapping("/{id}/courses")
    public ResponseEntity<List<CourseDTO>> getTeacherCourses(@PathVariable Long id) {
        Teacher teacher = teacherService.findTeacherById(id);
        if (teacher == null) {
            return ResponseEntity.notFound().build();
        }
        
        List<Course> courses = teacherService.findCoursesByTeacherId(id);
        List<CourseDTO> courseDTOs = courses.stream()
                .map(this::convertCourseToDTO)
                .collect(Collectors.toList());
        
        return ResponseEntity.ok(courseDTOs);
    }

    // Helper methods for DTO conversion
    private TeacherDTO convertToDTO(Teacher teacher) {
        TeacherDTO dto = new TeacherDTO();
        dto.setTeacherId(teacher.getTeacherId());
        dto.setTeacherName(teacher.getTeacherName());
        dto.setEmail(teacher.getEmail());
        dto.setPhoneNumber(teacher.getPhoneNumber());
        return dto;
    }

    private Teacher convertToEntity(TeacherDTO dto) {
        Teacher teacher = new Teacher();
        teacher.setTeacherName(dto.getTeacherName());
        teacher.setEmail(dto.getEmail());
        teacher.setPhoneNumber(dto.getPhoneNumber());
        return teacher;
    }

    private CourseDTO convertCourseToDTO(Course course) {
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
