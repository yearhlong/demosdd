package com.demosdd.blacklist.unit;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.demosdd.blacklist.api.BusinessException;
import com.demosdd.blacklist.api.ErrorCode;
import com.demosdd.blacklist.api.dto.BlacklistEntryResponse;
import com.demosdd.blacklist.api.dto.CreateBlacklistRequest;
import com.demosdd.blacklist.domain.BlacklistEntry;
import com.demosdd.blacklist.domain.BlacklistType;
import com.demosdd.blacklist.domain.BrNumberValidator;
import com.demosdd.blacklist.domain.RecordStatus;
import com.demosdd.blacklist.repository.BlacklistEntryRepository;
import com.demosdd.blacklist.service.BlacklistService;
import java.time.Instant;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;

@ExtendWith(MockitoExtension.class)
class BlacklistServiceCreateTest {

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
    void createsEntryWhenNoActiveDuplicate() {
        CreateBlacklistRequest request = new CreateBlacklistRequest(
                "BR12345678", BlacklistType.FRAUD, "Fraud reason", "remark");
        when(repository.existsByBrNumberAndBlacklistTypeAndStatus(
                "BR12345678", BlacklistType.FRAUD, RecordStatus.ACTIVE)).thenReturn(false);
        when(repository.save(any(BlacklistEntry.class))).thenAnswer(invocation -> {
            BlacklistEntry entry = invocation.getArgument(0);
            entry.setId(1L);
            entry.setVersion(0L);
            if (entry.getOperatedAt() == null) {
                entry.setOperatedAt(Instant.now());
            }
            return entry;
        });

        BlacklistEntryResponse result = service.createEntry(request);

        assertThat(result.id()).isEqualTo(1L);
        assertThat(result.operator()).isEqualTo("operator");
        assertThat(result.operatedAt()).isNotNull();
        verify(brNumberValidator).validate("BR12345678");
    }

    @Test
    void rejectsDuplicateActiveEntry() {
        CreateBlacklistRequest request = new CreateBlacklistRequest(
                "BR12345678", BlacklistType.FRAUD, "Fraud reason", null);
        when(repository.existsByBrNumberAndBlacklistTypeAndStatus(
                "BR12345678", BlacklistType.FRAUD, RecordStatus.ACTIVE)).thenReturn(true);

        assertThatThrownBy(() -> service.createEntry(request))
                .isInstanceOf(BusinessException.class)
                .extracting(ex -> ((BusinessException) ex).getCode())
                .isEqualTo(ErrorCode.DUPLICATE_ENTRY);
    }

    @Test
    void allowsCreateWhenOnlyInactiveExists() {
        CreateBlacklistRequest request = new CreateBlacklistRequest(
                "BR12345678", BlacklistType.FRAUD, "Fraud reason", null);
        when(repository.existsByBrNumberAndBlacklistTypeAndStatus(
                eq("BR12345678"), eq(BlacklistType.FRAUD), eq(RecordStatus.ACTIVE))).thenReturn(false);
        when(repository.save(any(BlacklistEntry.class))).thenAnswer(invocation -> invocation.getArgument(0));

        BlacklistEntryResponse result = service.createEntry(request);

        assertThat(result.status()).isEqualTo(RecordStatus.ACTIVE);
    }
}
