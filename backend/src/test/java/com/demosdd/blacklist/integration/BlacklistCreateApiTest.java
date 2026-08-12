package com.demosdd.blacklist.integration;

import static org.hamcrest.Matchers.is;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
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
class BlacklistCreateApiTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private BlacklistEntryRepository repository;

    @BeforeEach
    void setUp() {
        repository.deleteAll();
    }

    @Test
    void createsEntryForOperator() throws Exception {
        String payload = """
                {
                  "brNumber": "BR11223344",
                  "blacklistType": "FRAUD",
                  "reason": "Fraud activity",
                  "remark": "Created in test"
                }
                """;

        mockMvc.perform(post("/api/v1/gov-enterprise-blacklist")
                        .with(httpBasic("operator", "operator"))
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success", is(true)))
                .andExpect(jsonPath("$.data.brNumber", is("BR11223344")));
    }

    @Test
    void rejectsInvalidPayload() throws Exception {
        String payload = """
                {
                  "brNumber": "BAD",
                  "blacklistType": "FRAUD",
                  "reason": ""
                }
                """;

        mockMvc.perform(post("/api/v1/gov-enterprise-blacklist")
                        .with(httpBasic("operator", "operator"))
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isBadRequest());
    }

    @Test
    void rejectsDuplicateActiveEntry() throws Exception {
        BlacklistEntry existing = new BlacklistEntry();
        existing.setBrNumber("BR11223344");
        existing.setBlacklistType(BlacklistType.FRAUD);
        existing.setReason("Existing");
        existing.setStatus(RecordStatus.ACTIVE);
        existing.setOperator("operator");
        existing.setOperatedAt(Instant.now());
        existing.setCreatedAt(Instant.now());
        existing.setUpdatedAt(Instant.now());
        repository.save(existing);

        String payload = """
                {
                  "brNumber": "BR11223344",
                  "blacklistType": "FRAUD",
                  "reason": "Fraud activity"
                }
                """;

        mockMvc.perform(post("/api/v1/gov-enterprise-blacklist")
                        .with(httpBasic("operator", "operator"))
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isConflict());
    }

    @Test
    void viewerCannotCreate() throws Exception {
        String payload = """
                {
                  "brNumber": "BR11223344",
                  "blacklistType": "FRAUD",
                  "reason": "Fraud activity"
                }
                """;

        mockMvc.perform(post("/api/v1/gov-enterprise-blacklist")
                        .with(httpBasic("viewer", "viewer"))
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isForbidden());
    }
}
