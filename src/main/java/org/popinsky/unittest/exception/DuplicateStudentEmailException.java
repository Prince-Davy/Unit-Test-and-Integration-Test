package org.popinsky.unittest.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.CONFLICT)
public class DuplicateStudentEmailException extends RuntimeException {
    public DuplicateStudentEmailException() {
        super("A student with this email already exists");
    }
}
