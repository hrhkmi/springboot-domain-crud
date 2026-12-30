package com.hairi.domaincrud.dto;

import com.hairi.domaincrud.model.DomainRecord;
import com.hairi.domaincrud.model.DomainStatus;

import java.time.LocalDate;
import java.time.LocalDateTime;

public record DomainResponse(
        Long id,
        String domainName,
        String ownerName,
        String ownerEmail,
        DomainStatus status,
        LocalDate expiryDate,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
    public static DomainResponse from(DomainRecord record) {
        return new DomainResponse(
                record.getId(),
                record.getDomainName(),
                record.getOwnerName(),
                record.getOwnerEmail(),
                record.getStatus(),
                record.getExpiryDate(),
                record.getCreatedAt(),
                record.getUpdatedAt()
        );
    }
}
