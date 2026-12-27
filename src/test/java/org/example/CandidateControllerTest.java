package org.example;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicInteger;

import static org.hamcrest.Matchers.nullValue;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.forwardedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(CandidateController.class)
@Import(SpaWebConfig.class)
@AutoConfigureMockMvc(addFilters = false)
class CandidateControllerTest {
    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private CandidateRepository candidateRepository;

    @MockitoBean
    private JwtAuthenticationFilter jwtAuthenticationFilter;

    @Test
    void frontendRoutesForwardToIndex() throws Exception {
        mockMvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(forwardedUrl("/index.html"));
        mockMvc.perform(get("/login"))
                .andExpect(status().isOk())
                .andExpect(forwardedUrl("/index.html"));
        mockMvc.perform(get("/register"))
                .andExpect(status().isOk())
                .andExpect(forwardedUrl("/index.html"));
        mockMvc.perform(get("/dashboard"))
                .andExpect(status().isOk())
                .andExpect(forwardedUrl("/index.html"));
    }

    @Test
    void candidateListIsPaginated() throws Exception {
        Candidate ada = candidate(1L, "Ada", "Lovelace");
        when(candidateRepository.findAll(any(Pageable.class)))
                .thenReturn(new PageImpl<>(java.util.List.of(ada), org.springframework.data.domain.PageRequest.of(0, 5), 1000001));

        mockMvc.perform(get("/candidates?page=0&size=5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].firstName").value("Ada"))
                .andExpect(jsonPath("$.totalElements").value(1000001));
    }

    @Test
    void candidateCrudOperations() throws Exception {
        Candidate ada = candidate(1L, "Ada", "Lovelace");
        Candidate updatedAda = candidate(1L, "Augusta Ada", "King");
        when(candidateRepository.save(any(Candidate.class))).thenReturn(ada, updatedAda);
        AtomicInteger lookupCount = new AtomicInteger();
        when(candidateRepository.findById(1L)).thenAnswer(invocation ->
                lookupCount.getAndIncrement() < 3 ? Optional.of(ada) : Optional.empty()
        );

        mockMvc.perform(post("/candidates")
                        .contentType("application/json")
                        .content(candidateJson("Ada", "Lovelace")))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.firstName").value("Ada"))
                .andExpect(jsonPath("$.lastName").value("Lovelace"))
                .andExpect(jsonPath("$.email").value("ada@example.com"))
                .andExpect(jsonPath("$.status").value("NEW"));

        mockMvc.perform(get("/candidates/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.firstName").value("Ada"));

        mockMvc.perform(put("/candidates/1")
                        .contentType("application/json")
                        .content("{\"firstName\":\"Augusta Ada\",\"lastName\":\"King\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.firstName").value("Augusta Ada"));

        mockMvc.perform(delete("/candidates/1"))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/candidates/1"))
                .andExpect(status().isNotFound());

        ArgumentCaptor<Candidate> savedCandidates = ArgumentCaptor.forClass(Candidate.class);
        verify(candidateRepository, times(2)).save(savedCandidates.capture());
        Candidate createdCandidate = savedCandidates.getAllValues().get(0);
        assertEquals("ada@example.com", createdCandidate.getEmail());
        assertEquals("555-0100", createdCandidate.getPhone());
        assertEquals("London", createdCandidate.getLocation());
        assertEquals("Mathematician", createdCandidate.getCurrentTitle());
        assertEquals(new BigDecimal("3.5"), createdCandidate.getYearsOfExperience());
        assertEquals(new BigDecimal("90000.00"), createdCandidate.getExpectedSalary());
        assertEquals(CandidateStatus.NEW, createdCandidate.getStatus());
        assertNull(createdCandidate.getResumeUrl());
        assertNull(createdCandidate.getNotes());
    }

    @Test
    void candidatePatchChangesOnlyProvidedField() throws Exception {
        Candidate candidate = candidate(1L, "Ada", "Lovelace");
        when(candidateRepository.findById(1L)).thenReturn(Optional.of(candidate));
        when(candidateRepository.save(any(Candidate.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        mockMvc.perform(patch("/candidates/1")
                        .contentType("application/json")
                        .content("{\"firstName\":\"Augusta Ada\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.firstName").value("Augusta Ada"))
                .andExpect(jsonPath("$.lastName").value("Lovelace"));

        verify(candidateRepository).save(candidate);
    }

    @Test
    void candidatePatchSkipsSaveWhenNothingChanged() throws Exception {
        Candidate candidate = candidate(1L, "Ada", "Lovelace");
        when(candidateRepository.findById(1L)).thenReturn(Optional.of(candidate));

        mockMvc.perform(patch("/candidates/1")
                        .contentType("application/json")
                        .content("{\"firstName\":\"Ada\",\"lastName\":\"Lovelace\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.firstName").value("Ada"))
                .andExpect(jsonPath("$.lastName").value("Lovelace"));

        verify(candidateRepository, never()).save(any(Candidate.class));
    }

    @Test
    void candidatePatchCanClearOptionalFieldsAndKeepsOmittedFields() throws Exception {
        Candidate candidate = candidate(1L, "Ada", "Lovelace");
        candidate.setCurrentTitle("Mathematician");
        when(candidateRepository.findById(1L)).thenReturn(Optional.of(candidate));
        when(candidateRepository.save(any(Candidate.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        mockMvc.perform(patch("/candidates/1")
                        .contentType("application/json")
                        .content("{\"currentTitle\":null}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.currentTitle").value(nullValue()))
                .andExpect(jsonPath("$.email").value("ada@example.com"));

        verify(candidateRepository).save(candidate);
    }

    @Test
    void candidatePatchRejectsUnknownStatus() throws Exception {
        Candidate candidate = candidate(1L, "Ada", "Lovelace");
        when(candidateRepository.findById(1L)).thenReturn(Optional.of(candidate));

        mockMvc.perform(patch("/candidates/1")
                        .contentType("application/json")
                        .content("{\"status\":\"ACTIVE\"}"))
                .andExpect(status().isBadRequest());

        verify(candidateRepository, never()).save(any(Candidate.class));
    }

    private static Candidate candidate(Long id, String firstName, String lastName) {
        Candidate candidate = new Candidate(id, firstName, lastName);
        candidate.setEmail("ada@example.com");
        candidate.setPhone("555-0100");
        candidate.setLocation("London");
        candidate.setYearsOfExperience(new BigDecimal("3.5"));
        candidate.setExpectedSalary(new BigDecimal("90000.00"));
        candidate.setStatus(CandidateStatus.NEW);
        return candidate;
    }

    private static String candidateJson(String firstName, String lastName) {
        return """
                {
                  "firstName":"%s",
                  "lastName":"%s",
                  "email":"ada@example.com",
                  "phone":"555-0100",
                  "location":"London",
                  "currentTitle":"Mathematician",
                  "yearsOfExperience":3.5,
                  "expectedSalary":90000.00,
                  "status":"NEW",
                  "resumeUrl":null,
                  "notes":null
                }
                """.formatted(firstName, lastName);
    }
}
