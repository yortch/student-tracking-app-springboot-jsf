package org.xtremebiker.jsfspring.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.xtremebiker.jsfspring.Service.StudentService;
import org.xtremebiker.jsfspring.Service.CourseService;
import org.xtremebiker.jsfspring.controller.dto.StudentDTO;
import org.xtremebiker.jsfspring.controller.dto.CourseDTO;
import org.xtremebiker.jsfspring.view.Student;
import org.xtremebiker.jsfspring.view.Course;

import javax.validation.Valid;
import java.util.List;
import java.util.stream.Collectors;

/**
 * REST API Controller for Student management operations.
 * Provides CRUD operations and course enrollment functionality.
 */
@RestController
@RequestMapping("/api/v1/students")
@CrossOrigin(origins = "*", maxAge = 3600)
public class StudentController {

    @Autowired
    private StudentService studentService;

    @Autowired
    private CourseService courseService;

    /**
     * Get all students with pagination support
     * @param pageable Pagination parameters (page, size, sort)
     * @return Page of students
     */
    @GetMapping
    public ResponseEntity<Page<StudentDTO>> getAllStudents(Pageable pageable) {
        List<Student> students = studentService.findAllStudents();
        List<StudentDTO> studentDTOs = students.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
        
        // Simple pagination - in production, push this to repository level
        int start = (int) pageable.getOffset();
        int end = Math.min((start + pageable.getPageSize()), studentDTOs.size());
        Page<StudentDTO> page = new PageImpl<>(
                studentDTOs.subList(start, end), 
                pageable, 
                studentDTOs.size()
        );
        
        return ResponseEntity.ok(page);
    }

    /**
     * Get a student by ID
     * @param id Student ID
     * @return Student details
     */
    @GetMapping("/{id}")
    public ResponseEntity<StudentDTO> getStudentById(@PathVariable Integer id) {
        Student student = studentService.findStudentById(id);
        if (student == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(convertToDTO(student));
    }

    /**
     * Create a new student
     * @param studentDTO Student data
     * @return Created student
     */
    @PostMapping
    public ResponseEntity<StudentDTO> createStudent(@Valid @RequestBody StudentDTO studentDTO) {
        Student student = convertToEntity(studentDTO);
        studentService.saveStudent(student);
        return ResponseEntity.status(HttpStatus.CREATED).body(convertToDTO(student));
    }

    /**
     * Update an existing student
     * @param id Student ID
     * @param studentDTO Updated student data
     * @return Updated student
     */
    @PutMapping("/{id}")
    public ResponseEntity<StudentDTO> updateStudent(
            @PathVariable Integer id, 
            @Valid @RequestBody StudentDTO studentDTO) {
        Student existingStudent = studentService.findStudentById(id);
        if (existingStudent == null) {
            return ResponseEntity.notFound().build();
        }
        
        existingStudent.setFirstName(studentDTO.getFirstName());
        existingStudent.setLastName(studentDTO.getLastName());
        existingStudent.setEmail(studentDTO.getEmail());
        
        studentService.saveStudent(existingStudent);
        return ResponseEntity.ok(convertToDTO(existingStudent));
    }

    /**
     * Delete a student
     * @param id Student ID
     * @return No content on success
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteStudent(@PathVariable Integer id) {
        Student existingStudent = studentService.findStudentById(id);
        if (existingStudent == null) {
            return ResponseEntity.notFound().build();
        }
        studentService.deleteStudentById(id);
        return ResponseEntity.noContent().build();
    }

    /**
     * Get courses enrolled by a student
     * @param id Student ID
     * @return List of enrolled courses
     */
    @GetMapping("/{id}/courses")
    public ResponseEntity<List<CourseDTO>> getStudentCourses(@PathVariable Integer id) {
        Student student = studentService.findStudentWithCourses(id);
        if (student == null) {
            return ResponseEntity.notFound().build();
        }
        
        List<CourseDTO> courseDTOs = student.getCourses().stream()
                .map(this::convertCourseToDTO)
                .collect(Collectors.toList());
        
        return ResponseEntity.ok(courseDTOs);
    }

    /**
     * Enroll a student in a course
     * @param studentId Student ID
     * @param courseId Course ID
     * @return Success message
     */
    @PostMapping("/{studentId}/courses/{courseId}")
    public ResponseEntity<Void> enrollInCourse(
            @PathVariable Integer studentId, 
            @PathVariable Long courseId) {
        try {
            studentService.registerStudentForCourse(studentId, courseId);
            return ResponseEntity.status(HttpStatus.CREATED).build();
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    /**
     * Drop a course for a student
     * @param studentId Student ID
     * @param courseId Course ID
     * @return No content on success
     */
    @DeleteMapping("/{studentId}/courses/{courseId}")
    public ResponseEntity<Void> dropCourse(
            @PathVariable Integer studentId, 
            @PathVariable Long courseId) {
        studentService.unregisterStudentFromCourse(studentId, courseId);
        return ResponseEntity.noContent().build();
    }

    // Helper methods for DTO conversion
    private StudentDTO convertToDTO(Student student) {
        StudentDTO dto = new StudentDTO();
        dto.setId(student.getId());
        dto.setFirstName(student.getFirstName());
        dto.setLastName(student.getLastName());
        dto.setEmail(student.getEmail());
        return dto;
    }

    private Student convertToEntity(StudentDTO dto) {
        Student student = new Student();
        student.setFirstName(dto.getFirstName());
        student.setLastName(dto.getLastName());
        student.setEmail(dto.getEmail());
        return student;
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
