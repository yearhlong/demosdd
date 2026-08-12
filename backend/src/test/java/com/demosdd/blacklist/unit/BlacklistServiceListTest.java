package com.demosdd.blacklist.unit;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.demosdd.blacklist.api.dto.PageResponse;
import com.demosdd.blacklist.api.dto.BlacklistEntryResponse;
import com.demosdd.blacklist.domain.BlacklistEntry;
import com.demosdd.blacklist.domain.BlacklistType;
import com.demosdd.blacklist.domain.BrNumberValidator;
import com.demosdd.blacklist.domain.RecordStatus;
import com.demosdd.blacklist.repository.BlacklistEntryRepository;
import com.demosdd.blacklist.service.BlacklistService;
import java.time.Instant;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

@ExtendWith(MockitoExtension.class)
class BlacklistServiceListTest {

    @Mock
    private BlacklistEntryRepository repository;

    @Mock
    private BrNumberValidator brNumberValidator;

    private BlacklistService service;

    @BeforeEach
    void setUp() {
        service = new BlacklistService(repository, brNumberValidator);
    }

    @Test
    void listsOnlyActiveEntriesWithDefaultPageSize() {
        BlacklistEntry entry = sampleEntry("BR12345678", BlacklistType.FRAUD);
        Page<BlacklistEntry> page = new PageImpl<>(List.of(entry), PageRequest.of(0, 20), 1);
        when(repository.findActiveEntries(eq(RecordStatus.ACTIVE), eq(null), eq(null), any(Pageable.class)))
                .thenReturn(page);

        PageResponse<BlacklistEntryResponse> result = service.listEntries(0, 20, null, null, "operatedAt,desc");

        assertThat(result.content()).hasSize(1);
        assertThat(result.size()).isEqualTo(20);
        assertThat(result.content().get(0).brNumber()).isEqualTo("BR12345678");

        ArgumentCaptor<Pageable> pageableCaptor = ArgumentCaptor.forClass(Pageable.class);
        verify(repository).findActiveEntries(eq(RecordStatus.ACTIVE), eq(null), eq(null), pageableCaptor.capture());
        assertThat(pageableCaptor.getValue().getPageSize()).isEqualTo(20);
    }

    @Test
    void appliesKeywordAndTypeFilter() {
        when(repository.findActiveEntries(
                eq(RecordStatus.ACTIVE), eq("fraud"), eq(BlacklistType.FRAUD), any(Pageable.class)))
                .thenReturn(Page.empty());

        service.listEntries(0, 20, "fraud", BlacklistType.FRAUD, "operatedAt,desc");

        verify(repository).findActiveEntries(
                eq(RecordStatus.ACTIVE), eq("fraud"), eq(BlacklistType.FRAUD), any(Pageable.class));
    }

    @Test
    void appliesAscendingSort() {
        when(repository.findActiveEntries(eq(RecordStatus.ACTIVE), eq(null), eq(null), any(Pageable.class)))
                .thenReturn(Page.empty());

        service.listEntries(0, 20, null, null, "operatedAt,asc");

        ArgumentCaptor<Pageable> pageableCaptor = ArgumentCaptor.forClass(Pageable.class);
        verify(repository).findActiveEntries(eq(RecordStatus.ACTIVE), eq(null), eq(null), pageableCaptor.capture());
        assertThat(pageableCaptor.getValue().getSort().getOrderFor("operatedAt").getDirection().isAscending())
                .isTrue();
    }

    private BlacklistEntry sampleEntry(String brNumber, BlacklistType type) {
        BlacklistEntry entry = new BlacklistEntry();
        entry.setId(1L);
        entry.setBrNumber(brNumber);
        entry.setBlacklistType(type);
        entry.setReason("Test reason");
        entry.setStatus(RecordStatus.ACTIVE);
        entry.setOperator("operator");
        entry.setOperatedAt(Instant.parse("2026-01-01T00:00:00Z"));
        entry.setCreatedAt(Instant.parse("2026-01-01T00:00:00Z"));
        entry.setUpdatedAt(Instant.parse("2026-01-01T00:00:00Z"));
        entry.setVersion(0L);
        return entry;
    }
}
