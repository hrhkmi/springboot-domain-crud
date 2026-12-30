package com.hairi.domaincrud;

import com.hairi.domaincrud.model.DomainRecord;
import com.hairi.domaincrud.model.DomainStatus;
import com.hairi.domaincrud.repository.DomainRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import java.time.LocalDate;
import java.util.List;

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
class DomainControllerTest {

    @Autowired
    private WebApplicationContext context;

    @Autowired
    private DomainRepository repository;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.webAppContextSetup(context).build();
        repository.deleteAll();
    }

    @Test
    void fullCrudLifecycleWorks() throws Exception {
        String createPayload = """
                {
                  "domainName": "MyTestDomain.MY",
                  "ownerName": "Hairi Hakimi",
                  "ownerEmail": "hairihakimi006@gmail.com",
                  "status": "ACTIVE",
                  "expiryDate": "2027-12-31"
                }
                """;

        // CREATE -> 201 + Location header
        var createResult = mockMvc.perform(post("/api/domains")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createPayload))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.domainName", is("mytestdomain.my")))
                .andExpect(jsonPath("$.ownerName", is("Hairi Hakimi")))
                .andExpect(jsonPath("$.status", is("ACTIVE")))
                .andReturn();

        String id = createResult.getResponse().getContentAsString()
                .replaceAll(".*\"id\"\\s*:\\s*(\\d+).*", "$1");

        // Verify RFC-compliant Location header points to the new resource
        String location = createResult.getResponse().getHeader("Location");
        if (!("/api/domains/" + id).equals(location)) {
            throw new AssertionError("Expected Location /api/domains/" + id + " but got " + location);
        }

        // READ ALL -> 200
        mockMvc.perform(get("/api/domains"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)));

        // SEARCH -> 200
        mockMvc.perform(get("/api/domains").param("search", "mytest"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)));

        // READ BY ID -> 200
        mockMvc.perform(get("/api/domains/" + id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.domainName", is("mytestdomain.my")));

        // UPDATE -> 200
        String updatePayload = """
                {
                  "domainName": "mytestdomain.my",
                  "ownerName": "Hairi Updated",
                  "ownerEmail": "hairihakimi006@gmail.com",
                  "status": "PENDING",
                  "expiryDate": "2028-06-30"
                }
                """;
        mockMvc.perform(put("/api/domains/" + id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(updatePayload))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.ownerName", is("Hairi Updated")))
                .andExpect(jsonPath("$.status", is("PENDING")));

        // DELETE -> 204
        mockMvc.perform(delete("/api/domains/" + id))
                .andExpect(status().isNoContent());

        // READ AFTER DELETE -> 404
        mockMvc.perform(get("/api/domains/" + id))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status", is(404)));
    }

    @Test
    void filterByStatusAndSearchWorks() throws Exception {
        repository.saveAll(List.of(
                new DomainRecord("web.plus", "Webplus Solutions", "admin@web.plus",
                        DomainStatus.ACTIVE, LocalDate.of(2027, 12, 31)),
                new DomainRecord("stallseeker.my", "Hairi Hakimi", "hairihakimi006@gmail.com",
                        DomainStatus.PENDING, LocalDate.of(2027, 6, 30)),
                new DomainRecord("gmi.edu.my", "German-Malaysian Institute", "it@gmi.edu.my",
                        DomainStatus.ACTIVE, LocalDate.of(2028, 3, 15))
        ));

        mockMvc.perform(get("/api/domains").param("status", "ACTIVE"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)));

        mockMvc.perform(get("/api/domains").param("status", "PENDING"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].domainName", is("stallseeker.my")));

        mockMvc.perform(get("/api/domains").param("status", "ACTIVE").param("search", "web"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].domainName", is("web.plus")));
    }

    @Test
    void duplicateDomainReturns409Conflict() throws Exception {
        String payload = """
                {
                  "domainName": "duplicate.my",
                  "ownerName": "Test User",
                  "ownerEmail": "test@duplicate.my",
                  "status": "ACTIVE",
                  "expiryDate": "2027-10-10"
                }
                """;

        mockMvc.perform(post("/api/domains")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isCreated())
                .andExpect(header().exists("Location"));

        mockMvc.perform(post("/api/domains")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status", is(409)));
    }

    @Test
    void invalidPayloadReturns400WithFieldErrors() throws Exception {
        String invalidPayload = """
                {
                  "domainName": "not a domain",
                  "ownerName": "",
                  "ownerEmail": "bad-email",
                  "status": "ACTIVE",
                  "expiryDate": "2027-10-10"
                }
                """;

        mockMvc.perform(post("/api/domains")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidPayload))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status", is(400)))
                .andExpect(jsonPath("$.fieldErrors.domainName").exists())
                .andExpect(jsonPath("$.fieldErrors.ownerName").exists())
                .andExpect(jsonPath("$.fieldErrors.ownerEmail").exists());
    }

    @Test
    void malformedJsonAndInvalidQueryParamReturn400() throws Exception {
        String badEnumPayload = """
                {
                  "domainName": "badstatus.my",
                  "ownerName": "Test",
                  "ownerEmail": "test@badstatus.my",
                  "status": "UNKNOWN",
                  "expiryDate": "2027-10-10"
                }
                """;

        mockMvc.perform(post("/api/domains")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(badEnumPayload))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status", is(400)))
                .andExpect(jsonPath("$.message").exists());

        mockMvc.perform(get("/api/domains").param("status", "UNKNOWN"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status", is(400)))
                .andExpect(jsonPath("$.message").exists());
    }
}
