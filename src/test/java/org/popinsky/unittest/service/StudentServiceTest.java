package org.popinsky.unittest.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.popinsky.unittest.Gender;
import org.popinsky.unittest.exception.DuplicateStudentEmailException;
import org.popinsky.unittest.exception.StudentNotFoundException;
import org.popinsky.unittest.model.Student;
import org.popinsky.unittest.repositiory.StudentRepository;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class StudentServiceTest {
    @Mock
    StudentRepository repository;
    @InjectMocks
    StudentService service;

    @Test
    void listsStudents() {
        Student student = new Student("Alex", "alex@example.test", Gender.OTHER);
        when(repository.findAll()).thenReturn(List.of(student));
        assertThat(service.getAllStudent()).containsExactly(student);
    }

    @Test
    void savesNewStudent() {
        Student student = new Student("Alex", "alex@example.test", Gender.OTHER);
        when(repository.selectExistsEmail(student.getEmail())).thenReturn(false);
        service.addStudent(student);
        verify(repository).save(student);
    }

    @Test
    void rejectsDuplicateEmail() {
        Student student = new Student("Alex", "alex@example.test", Gender.OTHER);
        when(repository.selectExistsEmail(student.getEmail())).thenReturn(true);
        assertThatThrownBy(() -> service.addStudent(student))
                .isInstanceOf(DuplicateStudentEmailException.class);
        verify(repository, never()).save(any());
    }

    @Test
    void returnsExistingId() {
        Student student = new Student("Alex", "alex@example.test", Gender.OTHER);
        student.setId(42L);
        when(repository.findById(42L)).thenReturn(Optional.of(student));
        assertThat(service.getStudentById(42L)).isEqualTo(42L);
    }

    @Test
    void rejectsUnknownId() {
        when(repository.findById(42L)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> service.getStudentById(42L))
                .isInstanceOf(StudentNotFoundException.class);
    }

    @Test
    void deletesExistingStudent() {
        Student student = new Student("Alex", "alex@example.test", Gender.OTHER);
        when(repository.findById(42L)).thenReturn(Optional.of(student));
        service.deletedStudentById(42L);
        verify(repository).delete(student);
    }

    @Test
    void rejectsDeletionOfUnknownStudent() {
        when(repository.findById(42L)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> service.deletedStudentById(42L))
                .isInstanceOf(StudentNotFoundException.class);
        verify(repository, never()).delete(any());
    }
}
