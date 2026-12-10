package org.popinsky.unittest.service;

import org.popinsky.unittest.application.port.StudentStore;
import org.popinsky.unittest.application.port.StudentUseCases;
import org.popinsky.unittest.domain.StudentData;
import org.popinsky.unittest.exception.DuplicateStudentEmailException;
import org.popinsky.unittest.exception.StudentNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.Locale;

@Service
@Transactional(readOnly = true)
public class StudentService implements StudentUseCases {
    private final StudentStore store;

    public StudentService(StudentStore store) { this.store = store; }

    @Override public List<StudentData> list() { return store.findAll(); }

    @Override public StudentData get(Long id) {
        return store.findById(id).orElseThrow(() -> new StudentNotFoundException("Student not found"));
    }

    @Override @Transactional public StudentData create(StudentData student) {
        StudentData normalized = normalized(student, null);
        if (store.existsEmail(normalized.email())) throw new DuplicateStudentEmailException();
        return store.save(normalized);
    }

    @Override @Transactional public StudentData update(Long id, StudentData student) {
        StudentData current = get(id);
        StudentData next = normalized(student, id);
        if (!current.email().equals(next.email()) && store.existsEmail(next.email())) {
            throw new DuplicateStudentEmailException();
        }
        return store.save(next);
    }

    @Override @Transactional public void delete(Long id) {
        get(id);
        store.deleteById(id);
    }

    private StudentData normalized(StudentData s, Long id) {
        return new StudentData(id, s.name().strip(), s.email().strip().toLowerCase(Locale.ROOT), s.gender());
    }
}
