package com.demosdd.blacklist.unit;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import com.demosdd.blacklist.api.BusinessException;
import com.demosdd.blacklist.api.ErrorCode;
import com.demosdd.blacklist.domain.BlacklistEntry;
import com.demosdd.blacklist.domain.BlacklistType;
import com.demosdd.blacklist.domain.BrNumberValidator;
import com.demosdd.blacklist.domain.RecordStatus;
import com.demosdd.blacklist.repository.BlacklistEntryRepository;
import com.demosdd.blacklist.service.BlacklistService;
import java.time.Instant;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;

@ExtendWith(MockitoExtension.class)
class BlacklistServiceDeleteTest {

    @Mock
    private BlacklistEntryRepository repository;

    @Mock
    private BrNumberValidator brNumberValidator;

    private BlacklistService service;

    @BeforeEach
    void setUp() {
        service = new BlacklistService(repository, brNumberValidator);
        SecurityContextHolder.getContext()
                .setAuthentication(new UsernamePasswordAuthenticationToken("operator", "operator"));
    }

    @Test
    void marksActiveEntryAsInactive() {
        BlacklistEntry entry = sampleActiveEntry();
        when(repository.findByIdAndStatus(1L, RecordStatus.ACTIVE)).thenReturn(Optional.of(entry));
        when(repository.save(any(BlacklistEntry.class))).thenAnswer(invocation -> invocation.getArgument(0));

        service.deleteEntry(1L);

        assertThat(entry.getStatus()).isEqualTo(RecordStatus.INACTIVE);
        assertThat(entry.getOperator()).isEqualTo("operator");
    }

    @Test
    void throwsNotFoundForAlreadyInactiveOrMissingRecord() {
        when(repository.findByIdAndStatus(1L, RecordStatus.ACTIVE)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.deleteEntry(1L))
                .isInstanceOf(BusinessException.class)
                .extracting(ex -> ((BusinessException) ex).getCode())
                .isEqualTo(ErrorCode.NOT_FOUND);
    }

    private BlacklistEntry sampleActiveEntry() {
        BlacklistEntry entry = new BlacklistEntry();
        entry.setId(1L);
        entry.setBrNumber("BR12345678");
        entry.setBlacklistType(BlacklistType.FRAUD);
        entry.setReason("Original reason");
        entry.setStatus(RecordStatus.ACTIVE);
        entry.setOperator("operator");
        entry.setOperatedAt(Instant.parse("2026-01-01T00:00:00Z"));
        entry.setCreatedAt(Instant.parse("2026-01-01T00:00:00Z"));
        entry.setUpdatedAt(Instant.parse("2026-01-01T00:00:00Z"));
        entry.setVersion(1L);
        return entry;
    }
}
