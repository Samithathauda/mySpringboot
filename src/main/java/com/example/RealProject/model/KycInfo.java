package com.example.RealProject.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

/**
 * Know-Your-Customer details. {@code status} is assigned by the server
 * (always PENDING on creation); any value sent by the client is ignored.
 */
public record KycInfo(

        @NotNull(message = "kyc.dateOfBirth is required")
        @Past(message = "kyc.dateOfBirth must be in the past")
        LocalDate dateOfBirth,

        @NotBlank(message = "kyc.nationality is required")
        @Size(max = 50, message = "kyc.nationality must be at most 50 characters")
        String nationality,

        @Size(max = 100, message = "kyc.occupation must be at most 100 characters")
        String occupation,

        @Size(max = 100, message = "kyc.sourceOfFunds must be at most 100 characters")
        String sourceOfFunds,

        @NotNull(message = "kyc.documentType is required (NIC, PASSPORT, DRIVING_LICENSE)")
        KycDocumentType documentType,

        @NotBlank(message = "kyc.documentNumber is required")
        @Size(max = 30, message = "kyc.documentNumber must be at most 30 characters")
        String documentNumber,

        KycStatus status
) {

    public static final int MIN_AGE = 18;

    /** Customer must be at least {@value #MIN_AGE} years old. */
    @JsonIgnore
    @AssertTrue(message = "customer must be at least 18 years old")
    public boolean isAdult() {
        return dateOfBirth == null || !dateOfBirth.plusYears(MIN_AGE).isAfter(LocalDate.now());
    }

    public KycInfo withStatus(KycStatus newStatus) {
        return new KycInfo(dateOfBirth, nationality, occupation, sourceOfFunds,
                documentType, documentNumber, newStatus);
    }
}
