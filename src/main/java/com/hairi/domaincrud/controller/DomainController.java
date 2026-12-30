package com.hairi.domaincrud.controller;

import com.hairi.domaincrud.dto.DomainRequest;
import com.hairi.domaincrud.dto.DomainResponse;
import com.hairi.domaincrud.model.DomainStatus;
import com.hairi.domaincrud.service.DomainService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/domains")
public class DomainController {

    private final DomainService domainService;

    public DomainController(DomainService domainService) {
        this.domainService = domainService;
    }

    @GetMapping
    public List<DomainResponse> getAll(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) DomainStatus status
    ) {
        return domainService.findAll(search, status);
    }

    @GetMapping("/{id}")
    public DomainResponse getById(@PathVariable Long id) {
        return domainService.findById(id);
    }

    @PostMapping
    public ResponseEntity<DomainResponse> create(@Valid @RequestBody DomainRequest request) {
        DomainResponse created = domainService.create(request);
        URI location = URI.create("/api/domains/" + created.id());
        return ResponseEntity.created(location).body(created);
    }

    @PutMapping("/{id}")
    public DomainResponse update(@PathVariable Long id, @Valid @RequestBody DomainRequest request) {
        return domainService.update(id, request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        domainService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
