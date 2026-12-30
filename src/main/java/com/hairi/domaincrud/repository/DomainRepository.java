package com.hairi.domaincrud.repository;

import com.hairi.domaincrud.model.DomainRecord;
import com.hairi.domaincrud.model.DomainStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface DomainRepository extends JpaRepository<DomainRecord, Long> {

    boolean existsByDomainNameIgnoreCase(String domainName);

    boolean existsByDomainNameIgnoreCaseAndIdNot(String domainName, Long id);

    @Query("""
            SELECT d FROM DomainRecord d
            WHERE (:status IS NULL OR d.status = :status)
              AND (:search IS NULL
                   OR LOWER(d.domainName) LIKE LOWER(CONCAT('%', :search, '%'))
                   OR LOWER(d.ownerName) LIKE LOWER(CONCAT('%', :search, '%')))
            ORDER BY d.id ASC
            """)
    List<DomainRecord> searchDomains(@Param("status") DomainStatus status, @Param("search") String search);
}
