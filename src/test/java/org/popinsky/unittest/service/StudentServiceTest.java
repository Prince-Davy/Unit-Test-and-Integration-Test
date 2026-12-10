package org.popinsky.unittest.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.popinsky.unittest.Gender;
import org.popinsky.unittest.application.port.StudentStore;
import org.popinsky.unittest.domain.StudentData;
import org.popinsky.unittest.exception.DuplicateStudentEmailException;
import org.popinsky.unittest.exception.StudentNotFoundException;
import java.util.List;
import java.util.Optional;
import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class StudentServiceTest {
    @Mock StudentStore store;
    @InjectMocks StudentService service;
    private static final StudentData NEW = new StudentData(null,"Alex","alex@example.test",Gender.OTHER);
    private static final StudentData SAVED = NEW.withId(42L);

    @Test void listsStudents() {
        when(store.findAll()).thenReturn(List.of(SAVED));
        assertThat(service.list()).containsExactly(SAVED);
    }
    @Test void createsAndNormalizesStudent() {
        when(store.save(NEW)).thenReturn(SAVED);
        assertThat(service.create(new StudentData(99L," Alex "," ALEX@example.test ",Gender.OTHER))).isEqualTo(SAVED);
        verify(store).existsEmail(NEW.email());
    }
    @Test void rejectsDuplicate() {
        when(store.existsEmail(NEW.email())).thenReturn(true);
        assertThatThrownBy(() -> service.create(NEW)).isInstanceOf(DuplicateStudentEmailException.class);
        verify(store,never()).save(any());
    }
    @Test void getsExistingStudent() {
        when(store.findById(42L)).thenReturn(Optional.of(SAVED));
        assertThat(service.get(42L)).isEqualTo(SAVED);
    }
    @Test void rejectsMissingStudent() {
        when(store.findById(42L)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> service.get(42L)).isInstanceOf(StudentNotFoundException.class);
    }
    @Test void updatesStudent() {
        var next = new StudentData(42L,"New name",NEW.email(),Gender.OTHER);
        when(store.findById(42L)).thenReturn(Optional.of(SAVED));
        when(store.save(next)).thenReturn(next);
        assertThat(service.update(42L,next)).isEqualTo(next);
        verify(store,never()).existsEmail(any());
    }
    @Test void rejectsDuplicateDuringUpdate() {
        when(store.findById(42L)).thenReturn(Optional.of(SAVED));
        when(store.existsEmail("other@example.test")).thenReturn(true);
        assertThatThrownBy(() -> service.update(42L,new StudentData(null,"Alex","other@example.test",Gender.OTHER)))
                .isInstanceOf(DuplicateStudentEmailException.class);
        verify(store,never()).save(any());
    }
    @Test void deletesStudent() {
        when(store.findById(42L)).thenReturn(Optional.of(SAVED));
        service.delete(42L);
        verify(store).deleteById(42L);
    }
    @Test void rejectsDeletingMissingStudent() {
        when(store.findById(42L)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> service.delete(42L)).isInstanceOf(StudentNotFoundException.class);
        verify(store,never()).deleteById(any());
    }
}
