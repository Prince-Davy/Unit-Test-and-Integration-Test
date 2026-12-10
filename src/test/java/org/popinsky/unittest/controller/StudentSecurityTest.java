package org.popinsky.unittest.controller;

import org.junit.jupiter.api.Test;
import org.popinsky.unittest.application.port.StudentUseCases;
import org.popinsky.unittest.config.SecurityConfiguration;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import java.util.List;
import java.util.Map;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(StudentController.class)
@Import(SecurityConfiguration.class)
class StudentSecurityTest {
    @Autowired MockMvc mvc;
    @MockitoBean StudentUseCases students;
    @MockitoBean JwtDecoder decoder;
    private static final String API="/api/v1/students";

    private Jwt token(String role) {
        return Jwt.withTokenValue("test").header("alg","RS256").claim("sub","test-user")
                .claim("realm_access", Map.of("roles", List.of(role))).build();
    }
    @Test void anonymousRequestIsRejected() throws Exception {
        mvc.perform(get(API)).andExpect(status().isUnauthorized());
    }
    @Test void readerCanRead() throws Exception {
        when(decoder.decode("test")).thenReturn(token("student-reader"));
        when(students.list()).thenReturn(List.of());
        mvc.perform(get(API).header("Authorization","Bearer test")).andExpect(status().isOk());
    }
    @Test void readerCannotDelete() throws Exception {
        when(decoder.decode("test")).thenReturn(token("student-reader"));
        mvc.perform(delete(API+"/42").header("Authorization","Bearer test")).andExpect(status().isForbidden());
        verifyNoInteractions(students);
    }
    @Test void editorCanDelete() throws Exception {
        when(decoder.decode("test")).thenReturn(token("student-editor"));
        mvc.perform(delete(API+"/42").header("Authorization","Bearer test")).andExpect(status().isNoContent());
        verify(students).delete(42L);
    }
}
