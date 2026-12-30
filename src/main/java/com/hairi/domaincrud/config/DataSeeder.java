package com.hairi.domaincrud.config;

import com.hairi.domaincrud.model.DomainRecord;
import com.hairi.domaincrud.model.DomainStatus;
import com.hairi.domaincrud.repository.DomainRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.List;

@Component
public class DataSeeder implements CommandLineRunner {

    private final DomainRepository repository;

    public DataSeeder(DomainRepository repository) {
        this.repository = repository;
    }

    @Override
    public void run(String... args) {
        if (repository.count() > 0) {
            return;
        }
        repository.saveAll(List.of(
                new DomainRecord(
                        "web.plus",
                        "Webplus Solutions",
                        "admin@web.plus",
                        DomainStatus.ACTIVE,
                        LocalDate.of(2027, 12, 31)
                ),
                new DomainRecord(
                        "stallseeker.my",
                        "Hairi Hakimi",
                        "hairihakimi006@gmail.com",
                        DomainStatus.PENDING,
                        LocalDate.of(2027, 6, 30)
                ),
                new DomainRecord(
                        "gmi.edu.my",
                        "German-Malaysian Institute",
                        "it@gmi.edu.my",
                        DomainStatus.ACTIVE,
                        LocalDate.of(2028, 3, 15)
                )
        ));
    }
}
