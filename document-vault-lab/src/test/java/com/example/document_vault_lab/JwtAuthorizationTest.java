package com.example.document_vault_lab;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.example.document_vault_lab.application.DocumentService;
import com.example.document_vault_lab.infraestructure.security.SecurityConfig;
import com.example.document_vault_lab.interfaces.rest.DocumentController;

@WebMvcTest(DocumentController.class)
@Import({SecurityConfig.class, DocumentService.class})
class JwtAuthorizationTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private JwtDecoder jwtDecoder;

    @MockitoBean
    private JwtEncoder jwtEncoder;

    @MockitoBean
    private AuthenticationManager authenticationManager;

    @Test
    void adminRoleFromJwtCanListDocuments() throws Exception {
        when(jwtDecoder.decode("admin-token")).thenReturn(token("ROLE_ADMIN"));

        mockMvc.perform(get("/documents").header("Authorization", "Bearer admin-token"))
                .andExpect(status().isOk());
    }

    @Test
    void userRoleFromJwtCannotListDocuments() throws Exception {
        when(jwtDecoder.decode("user-token")).thenReturn(token("ROLE_USER"));

        mockMvc.perform(get("/documents").header("Authorization", "Bearer user-token"))
                .andExpect(status().isForbidden());
    }

    @Test
    void anonymousUserCannotListDocuments() throws Exception {
        mockMvc.perform(get("/documents"))
                .andExpect(status().isUnauthorized());
    }

    private Jwt token(String role) {
        return Jwt.withTokenValue("test-token")
                .header("alg", "RS256")
                .subject("admin")
                .claim("roles", java.util.List.of(role))
                .build();
    }
}
