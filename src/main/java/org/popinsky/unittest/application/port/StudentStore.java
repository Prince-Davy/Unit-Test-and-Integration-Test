package org.popinsky.unittest.application.port;

import org.popinsky.unittest.domain.StudentData;
import java.util.List;
import java.util.Optional;

public interface StudentStore {
    List<StudentData> findAll();
    Optional<StudentData> findById(Long id);
    boolean existsEmail(String email);
    StudentData save(StudentData student);
    void deleteById(Long id);
}
