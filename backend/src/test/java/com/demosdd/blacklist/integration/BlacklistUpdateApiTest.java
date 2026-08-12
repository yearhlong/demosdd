package com.demosdd.blacklist.integration;

import static org.hamcrest.Matchers.is;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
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
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class BlacklistUpdateApiTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private BlacklistEntryRepository repository;

    private BlacklistEntry activeEntry;

    @BeforeEach
    void setUp() {
        repository.deleteAll();
        activeEntry = new BlacklistEntry();
        activeEntry.setBrNumber("BR55667788");
        activeEntry.setBlacklistType(BlacklistType.FRAUD);
        activeEntry.setReason("Original reason");
        activeEntry.setStatus(RecordStatus.ACTIVE);
        activeEntry.setOperator("operator");
        activeEntry.setOperatedAt(Instant.now());
        activeEntry.setCreatedAt(Instant.now());
        activeEntry.setUpdatedAt(Instant.now());
        activeEntry = repository.save(activeEntry);
    }

    @Test
    void updatesEntry() throws Exception {
        String payload = """
                {
                  "blacklistType": "COMPLAINT",
                  "reason": "Updated reason",
                  "remark": "Updated",
                  "version": %d
                }
                """.formatted(activeEntry.getVersion());

        mockMvc.perform(put("/api/v1/gov-enterprise-blacklist/{id}", activeEntry.getId())
                        .with(httpBasic("operator", "operator"))
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success", is(true)))
                .andExpect(jsonPath("$.data.blacklistType", is("COMPLAINT")));
    }

    @Test
    void returnsNotFoundForMissingOrInactive() throws Exception {
        String payload = """
                {
                  "blacklistType": "COMPLAINT",
                  "reason": "Updated reason",
                  "version": 0
                }
                """;

        mockMvc.perform(put("/api/v1/gov-enterprise-blacklist/{id}", 99999L)
                        .with(httpBasic("operator", "operator"))
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isNotFound());
    }

    @Test
    void returnsConflictOnVersionMismatch() throws Exception {
        String payload = """
                {
                  "blacklistType": "COMPLAINT",
                  "reason": "Updated reason",
                  "version": %d
                }
                """.formatted(activeEntry.getVersion() + 1);

        mockMvc.perform(put("/api/v1/gov-enterprise-blacklist/{id}", activeEntry.getId())
                        .with(httpBasic("operator", "operator"))
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isConflict());
    }
}
