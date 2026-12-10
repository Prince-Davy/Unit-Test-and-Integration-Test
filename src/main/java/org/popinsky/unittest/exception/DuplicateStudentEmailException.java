package org.popinsky.unittest.exception;
public class DuplicateStudentEmailException extends RuntimeException {
    public DuplicateStudentEmailException() { super("A student with this email already exists"); }
}
