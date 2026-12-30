package com.hairi.domaincrud.dto;

import com.hairi.domaincrud.model.DomainStatus;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record DomainRequest(
        @NotBlank(message = "Domain name is required")
        @Pattern(
                regexp = "^[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}$",
                message = "Invalid domain format (e.g. example.my)"
        )
        String domainName,

        @NotBlank(message = "Owner name is required")
        @Size(max = 100, message = "Owner name must be at most 100 characters")
        String ownerName,

        @NotBlank(message = "Owner email is required")
        @Email(message = "Please provide a valid email address")
        String ownerEmail,

        @NotNull(message = "Status is required (ACTIVE, PENDING, or EXPIRED)")
        DomainStatus status,

        @NotNull(message = "Expiry date is required (YYYY-MM-DD)")
        LocalDate expiryDate
) {
}
