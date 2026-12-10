package org.popinsky.unittest.controller;

import org.junit.jupiter.api.Test;
import org.popinsky.unittest.exception.DuplicateStudentEmailException;
import org.popinsky.unittest.exception.StudentNotFoundException;
import org.popinsky.unittest.service.StudentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(StudentController.class)
class StudentControllerTest {
    @Autowired
    MockMvc mvc;
    @MockitoBean
    StudentService service;

    @Test
    void createsValidStudent() throws Exception {
        mvc.perform(post("/api/v1/students")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"name":"Alex","email":"alex@example.test","gender":"OTHER"}
                        """))
                .andExpect(status().isCreated());
        verify(service).addStudent(argThat(student -> student.getId() == null
                && "alex@example.test".equals(student.getEmail())));
    }

    @Test
    void rejectsInvalidEmail() throws Exception {
        mvc.perform(post("/api/v1/students")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"name":"Alex","email":"invalid","gender":"OTHER"}
                        """))
                .andExpect(status().isBadRequest());
        verifyNoInteractions(service);
    }

    @Test
    void returnsConflictForDuplicateEmail() throws Exception {
        doThrow(new DuplicateStudentEmailException()).when(service).addStudent(any());
        mvc.perform(post("/api/v1/students")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"name":"Alex","email":"alex@example.test","gender":"OTHER"}
                        """))
                .andExpect(status().isConflict());
    }

    @Test
    void returnsNotFoundForUnknownStudent() throws Exception {
        when(service.getStudentById(42L)).thenThrow(new StudentNotFoundException("Student not found"));
        mvc.perform(get("/api/v1/students/id").param("studentId", "42"))
                .andExpect(status().isNotFound());
    }

    @Test
    void returnsNoContentOnDeletion() throws Exception {
        mvc.perform(delete("/api/v1/students/42"))
                .andExpect(status().isNoContent());
        verify(service).deletedStudentById(42L);
    }
}
