package com.demosdd.blacklist.integration;

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.demosdd.blacklist.domain.BlacklistEntry;
import com.demosdd.blacklist.domain.BlacklistType;
import com.demosdd.blacklist.domain.RecordStatus;
import com.demosdd.blacklist.repository.BlacklistEntryRepository;
import java.time.Instant;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class BlacklistListApiTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private BlacklistEntryRepository repository;

    @BeforeEach
    void setUp() {
        repository.deleteAll();
        BlacklistEntry active = new BlacklistEntry();
        active.setBrNumber("BR12345678");
        active.setBlacklistType(BlacklistType.FRAUD);
        active.setReason("Fraud case");
        active.setStatus(RecordStatus.ACTIVE);
        active.setOperator("operator");
        active.setOperatedAt(Instant.parse("2026-01-01T00:00:00Z"));
        active.setCreatedAt(Instant.parse("2026-01-01T00:00:00Z"));
        active.setUpdatedAt(Instant.parse("2026-01-01T00:00:00Z"));
        repository.save(active);

        BlacklistEntry inactive = new BlacklistEntry();
        inactive.setBrNumber("BR87654321");
        inactive.setBlacklistType(BlacklistType.COMPLAINT);
        inactive.setReason("Old complaint");
        inactive.setStatus(RecordStatus.INACTIVE);
        inactive.setOperator("operator");
        inactive.setOperatedAt(Instant.parse("2025-01-01T00:00:00Z"));
        inactive.setCreatedAt(Instant.parse("2025-01-01T00:00:00Z"));
        inactive.setUpdatedAt(Instant.parse("2025-01-01T00:00:00Z"));
        repository.save(inactive);
    }

    @Test
    void returnsPaginatedActiveEntriesForViewer() throws Exception {
        mockMvc.perform(get("/api/v1/gov-enterprise-blacklist")
                        .with(httpBasic("viewer", "viewer")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success", is(true)))
                .andExpect(jsonPath("$.data.content", hasSize(1)))
                .andExpect(jsonPath("$.data.content[0].brNumber", is("BR12345678")))
                .andExpect(jsonPath("$.data.size", is(20)))
                .andExpect(jsonPath("$.data.totalElements", is(1)));
    }

    @Test
    void filtersByKeyword() throws Exception {
        mockMvc.perform(get("/api/v1/gov-enterprise-blacklist")
                        .param("keyword", "Fraud")
                        .with(httpBasic("viewer", "viewer")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.content", hasSize(1)));
    }

    @Test
    void rejectsAnonymousAccess() throws Exception {
        mockMvc.perform(get("/api/v1/gov-enterprise-blacklist"))
                .andExpect(status().isUnauthorized());
    }
}
