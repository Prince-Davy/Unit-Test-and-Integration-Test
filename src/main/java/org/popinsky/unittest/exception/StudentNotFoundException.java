package org.popinsky.unittest.exception;
public class StudentNotFoundException extends RuntimeException {
    public StudentNotFoundException(String message) { super(message); }
}
