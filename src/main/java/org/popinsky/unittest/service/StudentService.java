package org.popinsky.unittest.service;

import org.popinsky.unittest.exception.StudentNotFoundException;
import org.popinsky.unittest.exception.DuplicateStudentEmailException;
import org.popinsky.unittest.model.Student;
import org.popinsky.unittest.repositiory.StudentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class StudentService {
    private final StudentRepository studentRepository;

    public StudentService(StudentRepository studentRepository) {
        this.studentRepository = studentRepository;
    }

    public List<Student> getAllStudent() {
        return studentRepository.findAll();
    }

    public Long getStudentById(Long studentId) {
        return studentRepository.findById(studentId)
                .map(Student::getId)
                .orElseThrow(() -> new StudentNotFoundException("Student not found"));
    }

    @Transactional
    public void addStudent(Student student) {
        if (Boolean.TRUE.equals(studentRepository.selectExistsEmail(student.getEmail()))) {
            throw new DuplicateStudentEmailException();
        }
        studentRepository.save(student);
    }

    @Transactional
    public void deletedStudentById(Long studentId) {
        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new StudentNotFoundException("Student not found"));
        studentRepository.delete(student);
    }
}
