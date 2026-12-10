package org.popinsky.unittest.controller;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.popinsky.unittest.Gender;
import org.popinsky.unittest.model.Student;
import org.popinsky.unittest.service.StudentService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/students")
public class StudentController {
    private final StudentService studentService;

    public StudentController(StudentService studentService) {
        this.studentService = studentService;
    }

    @GetMapping("/all")
    public List<Student> getAllStudents() {
        return studentService.getAllStudent();
    }

    @GetMapping("/id")
    public Long getStudentById(@RequestParam("studentId") Long studentId) {
        return studentService.getStudentById(studentId);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public void addStudent(@Valid @RequestBody CreateStudentRequest request) {
        studentService.addStudent(new Student(request.name(), request.email(), request.gender()));
    }

    @DeleteMapping("/{studentId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteStudent(@PathVariable("studentId") Long studentId) {
        studentService.deletedStudentById(studentId);
    }

    public record CreateStudentRequest(
            @NotBlank String name,
            @NotBlank @Email String email,
            @NotNull Gender gender) {
    }
}
