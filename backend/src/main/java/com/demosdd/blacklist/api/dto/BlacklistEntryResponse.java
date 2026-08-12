package com.demosdd.blacklist.api.dto;

import com.demosdd.blacklist.domain.BlacklistType;
import com.demosdd.blacklist.domain.RecordStatus;
import java.time.Instant;

public record BlacklistEntryResponse(
        Long id,
        String brNumber,
        BlacklistType blacklistType,
        String blacklistTypeLabel,
        String reason,
        String remark,
        RecordStatus status,
        String operator,
        Instant operatedAt,
        Long version
) {
}
