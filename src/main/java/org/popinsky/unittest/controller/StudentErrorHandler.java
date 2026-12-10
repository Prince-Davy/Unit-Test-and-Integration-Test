package org.popinsky.unittest.controller;

import org.popinsky.unittest.exception.DuplicateStudentEmailException;
import org.popinsky.unittest.exception.StudentNotFoundException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.*;

@RestControllerAdvice
public class StudentErrorHandler {
    @ExceptionHandler(StudentNotFoundException.class)
    public ProblemDetail notFound() {
        return ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, "Student not found");
    }

    @ExceptionHandler(DuplicateStudentEmailException.class)
    public ProblemDetail duplicate() {
        return ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, "A student with this email already exists");
    }
}
