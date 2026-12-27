package org.example;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.hibernate.annotations.DynamicUpdate;
import org.hibernate.annotations.Generated;
import org.hibernate.generator.EventType;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Objects;
import java.util.Set;
import java.util.function.Consumer;

@Entity
@DynamicUpdate
public class Candidate {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Size(max = 100)
    @Column(nullable = false, length = 100)
    private String firstName;

    @NotBlank
    @Size(max = 100)
    @Column(nullable = false, length = 100)
    private String lastName;

    @NotBlank
    @Email
    @Size(max = 255)
    @Column(nullable = false, unique = true, length = 255)
    private String email;

    @NotBlank
    @Size(max = 20)
    @Column(nullable = false, length = 20)
    private String phone;

    @NotBlank
    @Size(max = 150)
    @Column(nullable = false, length = 150)
    private String location;

    @Size(max = 150)
    @Column(length = 150)
    private String currentTitle;

    @Digits(integer = 3, fraction = 1)
    @Column(precision = 4, scale = 1)
    private BigDecimal yearsOfExperience;

    @Digits(integer = 10, fraction = 2)
    @Column(precision = 12, scale = 2)
    private BigDecimal expectedSalary;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 50)
    private CandidateStatus status;

    @Size(max = 500)
    @Column(length = 500)
    private String resumeUrl;

    @Column(columnDefinition = "TEXT")
    private String notes;

    @Generated(event = EventType.INSERT)
    @Column(nullable = false, insertable = false, updatable = false)
    private LocalDateTime createdAt;

    @Generated(event = {EventType.INSERT, EventType.UPDATE})
    @Column(nullable = false, insertable = false, updatable = false)
    private LocalDateTime updatedAt;

    public Candidate() {
    }

    public Candidate(String firstName, String lastName) {
        this.firstName = firstName;
        this.lastName = lastName;
    }

    public Candidate(Long id, String firstName, String lastName) {
        this.id = id;
        this.firstName = firstName;
        this.lastName = lastName;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public String getCurrentTitle() {
        return currentTitle;
    }

    public void setCurrentTitle(String currentTitle) {
        this.currentTitle = currentTitle;
    }

    public BigDecimal getYearsOfExperience() {
        return yearsOfExperience;
    }

    public void setYearsOfExperience(BigDecimal yearsOfExperience) {
        this.yearsOfExperience = yearsOfExperience;
    }

    public BigDecimal getExpectedSalary() {
        return expectedSalary;
    }

    public void setExpectedSalary(BigDecimal expectedSalary) {
        this.expectedSalary = expectedSalary;
    }

    public CandidateStatus getStatus() {
        return status;
    }

    public void setStatus(CandidateStatus status) {
        this.status = status;
    }

    public String getResumeUrl() {
        return resumeUrl;
    }

    public void setResumeUrl(String resumeUrl) {
        this.resumeUrl = resumeUrl;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public boolean updateFrom(Candidate changes, Set<String> providedFields) {
        boolean changed = false;
        changed |= updateIfProvided(providedFields, "firstName", changes.firstName, firstName, this::setFirstName);
        changed |= updateIfProvided(providedFields, "lastName", changes.lastName, lastName, this::setLastName);
        changed |= updateIfProvided(providedFields, "email", changes.email, email, this::setEmail);
        changed |= updateIfProvided(providedFields, "phone", changes.phone, phone, this::setPhone);
        changed |= updateIfProvided(providedFields, "location", changes.location, location, this::setLocation);
        changed |= updateIfProvided(providedFields, "currentTitle", changes.currentTitle, currentTitle, this::setCurrentTitle);
        changed |= updateIfProvided(
                providedFields,
                "yearsOfExperience",
                changes.yearsOfExperience,
                yearsOfExperience,
                this::setYearsOfExperience
        );
        changed |= updateIfProvided(
                providedFields,
                "expectedSalary",
                changes.expectedSalary,
                expectedSalary,
                this::setExpectedSalary
        );
        changed |= updateIfProvided(providedFields, "status", changes.status, status, this::setStatus);
        changed |= updateIfProvided(providedFields, "resumeUrl", changes.resumeUrl, resumeUrl, this::setResumeUrl);
        changed |= updateIfProvided(providedFields, "notes", changes.notes, notes, this::setNotes);
        return changed;
    }

    private static <T> boolean updateIfProvided(
            Set<String> providedFields,
            String field,
            T value,
            T currentValue,
            Consumer<T> setter
    ) {
        if (!providedFields.contains(field) || Objects.equals(value, currentValue)) {
            return false;
        }
        setter.accept(value);
        return true;
    }
}
