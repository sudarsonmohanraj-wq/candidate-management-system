package org.example;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Valid;
import jakarta.validation.Validator;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;

@RestController
public class CandidateController {
    private final CandidateRepository candidateRepository;
    private final ObjectMapper objectMapper;
    private final Validator validator;

    public CandidateController(
            CandidateRepository candidateRepository,
            ObjectMapper objectMapper,
            Validator validator
    ) {
        this.candidateRepository = candidateRepository;
        this.objectMapper = objectMapper;
        this.validator = validator;
    }

    @GetMapping({"/candidates", "/candidate"})
    public Page<Candidate> getAllCandidates(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        int safeSize = Math.min(Math.max(size, 1), 100);
        int safePage = Math.max(page, 0);
        return candidateRepository.findAll(
                PageRequest.of(safePage, safeSize, Sort.by(Sort.Direction.ASC, "id"))
        );
    }

    @GetMapping({"/candidates/{id}", "/candidate/{id}"})
    public ResponseEntity<Candidate> getCandidate(@PathVariable Long id) {
        return candidateRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PostMapping({"/candidates", "/candidate"})
    public ResponseEntity<Candidate> createCandidate(@Valid @RequestBody Candidate candidate) {
        if (candidateRepository.existsByEmail(candidate.getEmail())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "A candidate with this email already exists");
        }
        Candidate newCandidate = new Candidate(
                candidate.getFirstName(),
                candidate.getLastName()
        );
        newCandidate.setEmail(candidate.getEmail());
        newCandidate.setPhone(candidate.getPhone());
        newCandidate.setLocation(candidate.getLocation());
        newCandidate.setCurrentTitle(candidate.getCurrentTitle());
        newCandidate.setYearsOfExperience(candidate.getYearsOfExperience());
        newCandidate.setExpectedSalary(candidate.getExpectedSalary());
        newCandidate.setStatus(candidate.getStatus());
        newCandidate.setResumeUrl(candidate.getResumeUrl());
        newCandidate.setNotes(candidate.getNotes());
        Candidate created = candidateRepository.save(newCandidate);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PutMapping({"/candidates/{id}", "/candidate/{id}"})
    public ResponseEntity<Candidate> updateCandidate(
            @PathVariable Long id,
            @RequestBody JsonNode changes
    ) {
        return applyCandidateChanges(id, changes);
    }

    @PatchMapping({"/candidates/{id}", "/candidate/{id}"})
    public ResponseEntity<Candidate> patchCandidate(
            @PathVariable Long id,
            @RequestBody JsonNode changes
    ) {
        return applyCandidateChanges(id, changes);
    }

    private ResponseEntity<Candidate> applyCandidateChanges(Long id, JsonNode body) {
        if (body == null || !body.isObject()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Candidate changes must be a JSON object");
        }
        Candidate changes;
        try {
            changes = objectMapper.treeToValue(body, Candidate.class);
        } catch (JsonProcessingException exception) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Candidate contains an invalid field value", exception);
        }
        Set<String> providedFields = new HashSet<>();
        body.fieldNames().forEachRemaining(providedFields::add);

        return candidateRepository.findById(id)
                .map(existing -> {
                    if (existing.updateFrom(changes, providedFields)) {
                        Set<ConstraintViolation<Candidate>> violations = validator.validate(existing);
                        if (!violations.isEmpty()) {
                            throw new ResponseStatusException(
                                    HttpStatus.BAD_REQUEST,
                                    violations.iterator().next().getMessage()
                            );
                        }
                        if (providedFields.contains("email")
                                && !Objects.equals(existing.getEmail(), changes.getEmail())
                                && candidateRepository.existsByEmailAndIdNot(changes.getEmail(), id)) {
                            throw new ResponseStatusException(
                                    HttpStatus.CONFLICT,
                                    "A candidate with this email already exists"
                            );
                        }
                        existing = candidateRepository.save(existing);
                    }
                    return ResponseEntity.ok(existing);
                })
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @DeleteMapping({"/candidates/{id}", "/candidate/{id}"})
    public ResponseEntity<Void> deleteCandidate(@PathVariable Long id) {
        if (candidateRepository.findById(id).isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        candidateRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}
