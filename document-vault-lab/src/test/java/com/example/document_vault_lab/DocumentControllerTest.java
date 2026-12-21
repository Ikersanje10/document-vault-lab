package com.example.document_vault_lab;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestBuilders.formLogin;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.unauthenticated;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.authenticated;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import com.example.document_vault_lab.infraestructure.security.SecurityConfig;
import com.example.document_vault_lab.interfaces.rest.DocumentController;

@WebMvcTest(DocumentController.class)
@Import(SecurityConfig.class)
public class DocumentControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    public void returnUnauthorizedWhenNoAuthentication() throws Exception {
        mockMvc.perform(get("/documents/1")).andExpect(status().isUnauthorized());
    }

    @Test
    @WithMockUser(username = "Ana", password = "ana1")
    public void returnAuthorizedWhenAskingForOwnDocuments() throws Exception {
        mockMvc.perform(get("/documents/1")).andExpect(status().isOk());
    }

    @Test
    @WithMockUser(username = "Ana", password = "ana1")
    public void returnForbiddenWhenAskingForNotOwnDocuments() throws Exception {
        mockMvc.perform(get("/documents/2")).andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = "Ana", password = "ana1")
    public void returnForbiddenWhenAskingForNotExistingDocument() throws Exception {
        mockMvc.perform(get("/documents/3")).andExpect(status().isNotFound());
    }

    @Test
    void acceptsValidLoginCredentials() throws Exception {
        mockMvc.perform(formLogin().user("Ana").password("ana1"))
                .andExpect(authenticated().withUsername("Ana"));
    }

    @Test
    void rejectsInvalidLoginCredentials() throws Exception {
        mockMvc.perform(formLogin().user("Ana").password("wrong"))
                .andExpect(unauthenticated())
                .andExpect(redirectedUrl("/login?error"));
    }
}
