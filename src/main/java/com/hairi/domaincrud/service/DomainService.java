package com.hairi.domaincrud.service;

import com.hairi.domaincrud.dto.DomainRequest;
import com.hairi.domaincrud.dto.DomainResponse;
import com.hairi.domaincrud.exception.DuplicateDomainException;
import com.hairi.domaincrud.exception.ResourceNotFoundException;
import com.hairi.domaincrud.model.DomainRecord;
import com.hairi.domaincrud.model.DomainStatus;
import com.hairi.domaincrud.repository.DomainRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;

@Service
@Transactional(readOnly = true)
public class DomainService {

    private final DomainRepository repository;

    public DomainService(DomainRepository repository) {
        this.repository = repository;
    }

    public List<DomainResponse> findAll(String search, DomainStatus status) {
        String normalizedSearch = (search != null && !search.isBlank()) ? search.trim() : null;
        return repository.searchDomains(status, normalizedSearch)
                .stream()
                .map(DomainResponse::from)
                .toList();
    }

    public DomainResponse findById(Long id) {
        return DomainResponse.from(getOrThrow(id));
    }

    @Transactional
    public DomainResponse create(DomainRequest request) {
        String normalizedDomain = request.domainName().trim().toLowerCase(Locale.ROOT);
        if (repository.existsByDomainNameIgnoreCase(normalizedDomain)) {
            throw new DuplicateDomainException("Domain already exists: " + normalizedDomain);
        }

        DomainRecord record = new DomainRecord(
                normalizedDomain,
                request.ownerName().trim(),
                request.ownerEmail().trim().toLowerCase(Locale.ROOT),
                request.status(),
                request.expiryDate()
        );
        return DomainResponse.from(repository.save(record));
    }

    @Transactional
    public DomainResponse update(Long id, DomainRequest request) {
        DomainRecord existing = getOrThrow(id);
        String normalizedDomain = request.domainName().trim().toLowerCase(Locale.ROOT);

        if (repository.existsByDomainNameIgnoreCaseAndIdNot(normalizedDomain, id)) {
            throw new DuplicateDomainException("Domain already exists: " + normalizedDomain);
        }

        existing.setDomainName(normalizedDomain);
        existing.setOwnerName(request.ownerName().trim());
        existing.setOwnerEmail(request.ownerEmail().trim().toLowerCase(Locale.ROOT));
        existing.setStatus(request.status());
        existing.setExpiryDate(request.expiryDate());
        return DomainResponse.from(repository.save(existing));
    }

    @Transactional
    public void delete(Long id) {
        DomainRecord existing = getOrThrow(id);
        repository.delete(existing);
    }

    private DomainRecord getOrThrow(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Domain not found with id: " + id));
    }
}
