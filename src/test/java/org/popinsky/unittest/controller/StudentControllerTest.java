package org.popinsky.unittest.controller;

import org.junit.jupiter.api.Test;
import org.popinsky.unittest.Gender;
import org.popinsky.unittest.application.port.StudentUseCases;
import org.popinsky.unittest.config.SecurityConfiguration;
import org.popinsky.unittest.domain.StudentData;
import org.popinsky.unittest.exception.DuplicateStudentEmailException;
import org.popinsky.unittest.exception.StudentNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(StudentController.class)
@Import(SecurityConfiguration.class)
@ActiveProfiles("local-demo")
class StudentControllerTest {
    @Autowired MockMvc mvc;
    @MockitoBean StudentUseCases students;
    private static final String API="/api/v1/students";
    private static final String BODY="{\"name\":\"Alex\",\"email\":\"alex@example.test\",\"gender\":\"OTHER\"}";
    private static final StudentData SAVED=new StudentData(42L,"Alex","alex@example.test",Gender.OTHER);

    @Test void createsStudent() throws Exception {
        when(students.create(any())).thenReturn(SAVED);
        mvc.perform(post(API).contentType(MediaType.APPLICATION_JSON).content(BODY))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.id").value(42));
    }
    @Test void rejectsInvalidEmail() throws Exception {
        mvc.perform(post(API).contentType(MediaType.APPLICATION_JSON).content(BODY.replace("alex@example.test","invalid")))
                .andExpect(status().isBadRequest());
        verifyNoInteractions(students);
    }
    @Test void rejectsDuplicate() throws Exception {
        when(students.create(any())).thenThrow(new DuplicateStudentEmailException());
        mvc.perform(post(API).contentType(MediaType.APPLICATION_JSON).content(BODY)).andExpect(status().isConflict());
    }
    @Test void returnsNotFound() throws Exception {
        when(students.get(42L)).thenThrow(new StudentNotFoundException("Student not found"));
        mvc.perform(get(API+"/42")).andExpect(status().isNotFound());
    }
    @Test void updatesStudent() throws Exception {
        when(students.update(eq(42L),any())).thenReturn(SAVED);
        mvc.perform(put(API+"/42").contentType(MediaType.APPLICATION_JSON).content(BODY))
                .andExpect(status().isOk()).andExpect(jsonPath("$.email").value("alex@example.test"));
    }
    @Test void deletesStudent() throws Exception {
        mvc.perform(delete(API+"/42")).andExpect(status().isNoContent());
        verify(students).delete(42L);
    }
}
