package org.example;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest({CandidateController.class, SpaWebConfig.class})
@Import(SecurityConfig.class)
class CandidateSecurityTest {
    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private CandidateRepository candidateRepository;

    @MockitoBean
    private AuthAccountRepository accountRepository;

    @MockitoBean
    private JwtService jwtService;

    @MockitoBean
    private UserSessionCache userSessionCache;

    @Test
    void candidateEndpointRequiresValidBearerToken() throws Exception {
        mockMvc.perform(get("/candidates"))
                .andExpect(status().isUnauthorized());

        when(jwtService.extractEmail("valid-token")).thenReturn("recruiter@example.com");
        when(jwtService.extractSessionId("valid-token")).thenReturn("active-session");
        when(userSessionCache.isActive("active-session", "recruiter@example.com")).thenReturn(true);
        when(accountRepository.existsByEmail("recruiter@example.com")).thenReturn(true);

        mockMvc.perform(get("/candidates").header("Authorization", "Bearer valid-token"))
                .andExpect(status().isOk());
    }

    @Test
    void cachedSessionMustBeActiveForEveryCandidateApiRequest() throws Exception {
        when(jwtService.extractEmail("expired-session-token")).thenReturn("recruiter@example.com");
        when(jwtService.extractSessionId("expired-session-token")).thenReturn("expired-session");
        when(userSessionCache.isActive("expired-session", "recruiter@example.com")).thenReturn(false);

        mockMvc.perform(get("/candidates").header("Authorization", "Bearer expired-session-token"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void everyCandidateApiRouteRequiresAuthentication() throws Exception {
        mockMvc.perform(get("/candidate"))
                .andExpect(status().isUnauthorized());
        mockMvc.perform(get("/candidates/1"))
                .andExpect(status().isUnauthorized());
        mockMvc.perform(get("/candidate/1"))
                .andExpect(status().isUnauthorized());
        mockMvc.perform(post("/auth/logout"))
                .andExpect(status().isUnauthorized());
        mockMvc.perform(post("/candidates")
                        .contentType(APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isUnauthorized());
        mockMvc.perform(post("/candidate")
                        .contentType(APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isUnauthorized());
        mockMvc.perform(put("/candidates/1")
                        .contentType(APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isUnauthorized());
        mockMvc.perform(put("/candidate/1")
                        .contentType(APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isUnauthorized());
        mockMvc.perform(patch("/candidates/1")
                        .contentType(APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isUnauthorized());
        mockMvc.perform(patch("/candidate/1")
                        .contentType(APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isUnauthorized());
        mockMvc.perform(delete("/candidates/1"))
                .andExpect(status().isUnauthorized());
        mockMvc.perform(delete("/candidate/1"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void dashboardShellIsPublicButCandidateApiRemainsProtected() throws Exception {
        mockMvc.perform(get("/dashboard"))
                .andExpect(status().isOk());

        mockMvc.perform(get("/candidates"))
                .andExpect(status().isUnauthorized());
    }
}
