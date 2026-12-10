package org.popinsky.unittest.controller;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.popinsky.unittest.Gender;
import org.popinsky.unittest.domain.StudentData;
import org.popinsky.unittest.application.port.StudentUseCases;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/v1/students")
public class StudentController {
    private final StudentUseCases students;
    public StudentController(StudentUseCases students) { this.students = students; }

    @GetMapping({"", "/all"})
    public List<StudentData> list() { return students.list(); }

    @GetMapping("/{id}")
    public StudentData get(@PathVariable("id") Long id) { return students.get(id); }

    @GetMapping("/id")
    public Long getLegacyId(@RequestParam("studentId") Long id) { return students.get(id).id(); }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public StudentData create(@Valid @RequestBody StudentRequest request) {
        return students.create(request.toDomain());
    }

    @PutMapping("/{id}")
    public StudentData update(@PathVariable("id") Long id, @Valid @RequestBody StudentRequest request) {
        return students.update(id, request.toDomain());
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable("id") Long id) { students.delete(id); }

    public record StudentRequest(@NotBlank @Size(max=120) String name,
        @NotBlank @Email @Size(max=254) String email, @NotNull Gender gender) {
        StudentData toDomain() { return new StudentData(null, name, email, gender); }
    }
}
