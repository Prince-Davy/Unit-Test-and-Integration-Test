package org.popinsky.unittest.application.port;

import org.popinsky.unittest.domain.StudentData;
import java.util.List;

public interface StudentUseCases {
    List<StudentData> list();
    StudentData get(Long id);
    StudentData create(StudentData student);
    StudentData update(Long id, StudentData student);
    void delete(Long id);
}
