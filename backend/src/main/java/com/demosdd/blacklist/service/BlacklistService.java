package com.demosdd.blacklist.service;

import com.demosdd.blacklist.api.BusinessException;
import com.demosdd.blacklist.api.ErrorCode;
import com.demosdd.blacklist.api.dto.BlacklistEntryResponse;
import com.demosdd.blacklist.api.dto.CreateBlacklistRequest;
import com.demosdd.blacklist.api.dto.PageResponse;
import com.demosdd.blacklist.api.dto.UpdateBlacklistRequest;
import com.demosdd.blacklist.domain.BlacklistEntry;
import com.demosdd.blacklist.domain.BlacklistType;
import com.demosdd.blacklist.domain.BrNumberValidator;
import com.demosdd.blacklist.domain.RecordStatus;
import com.demosdd.blacklist.repository.BlacklistEntryRepository;
import java.time.Instant;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class BlacklistService {

    private final BlacklistEntryRepository repository;
    private final BrNumberValidator brNumberValidator;

    public BlacklistService(BlacklistEntryRepository repository, BrNumberValidator brNumberValidator) {
        this.repository = repository;
        this.brNumberValidator = brNumberValidator;
    }

    public PageResponse<BlacklistEntryResponse> listEntries(
            int page,
            int size,
            String keyword,
            BlacklistType blacklistType,
            String sort) {

        Pageable pageable = buildPageable(page, size, sort);
        String normalizedKeyword = (keyword == null || keyword.isBlank()) ? null : keyword.trim();

        Page<BlacklistEntry> result = repository.findActiveEntries(
                RecordStatus.ACTIVE,
                normalizedKeyword,
                blacklistType,
                pageable);

        return new PageResponse<>(
                result.getContent().stream().map(this::toResponse).toList(),
                result.getNumber(),
                result.getSize(),
                result.getTotalElements(),
                result.getTotalPages());
    }

    @Transactional
    public BlacklistEntryResponse createEntry(CreateBlacklistRequest request) {
        brNumberValidator.validate(request.brNumber());
        String brNumber = request.brNumber().trim();

        if (repository.existsByBrNumberAndBlacklistTypeAndStatus(
                brNumber, request.blacklistType(), RecordStatus.ACTIVE)) {
            throw new BusinessException(
                    ErrorCode.DUPLICATE_ENTRY,
                    "该BR号与类型已存在有效黑名单记录");
        }

        Instant now = Instant.now();
        BlacklistEntry entry = new BlacklistEntry();
        entry.setBrNumber(brNumber);
        entry.setBlacklistType(request.blacklistType());
        entry.setReason(request.reason().trim());
        entry.setRemark(normalizeRemark(request.remark()));
        entry.setStatus(RecordStatus.ACTIVE);
        entry.setOperator(currentOperator());
        entry.setOperatedAt(now);
        entry.setCreatedAt(now);
        entry.setUpdatedAt(now);

        return toResponse(repository.save(entry));
    }

    @Transactional
    public BlacklistEntryResponse updateEntry(Long id, UpdateBlacklistRequest request) {
        BlacklistEntry entry = repository.findByIdAndStatus(id, RecordStatus.ACTIVE)
                .orElseThrow(() -> new BusinessException(ErrorCode.NOT_FOUND, "记录不存在或已失效"));

        if (!entry.getVersion().equals(request.version())) {
            throw new BusinessException(ErrorCode.CONFLICT, "记录已被他人修改，请刷新后重试");
        }

        entry.setBlacklistType(request.blacklistType());
        entry.setReason(request.reason().trim());
        entry.setRemark(normalizeRemark(request.remark()));
        entry.setOperator(currentOperator());
        Instant now = Instant.now();
        entry.setOperatedAt(now);
        entry.setUpdatedAt(now);

        return toResponse(repository.save(entry));
    }

    @Transactional
    public void deleteEntry(Long id) {
        BlacklistEntry entry = repository.findByIdAndStatus(id, RecordStatus.ACTIVE)
                .orElseThrow(() -> new BusinessException(ErrorCode.NOT_FOUND, "记录不存在或已失效"));

        entry.setStatus(RecordStatus.INACTIVE);
        entry.setOperator(currentOperator());
        Instant now = Instant.now();
        entry.setOperatedAt(now);
        entry.setUpdatedAt(now);
        repository.save(entry);
    }

    private Pageable buildPageable(int page, int size, String sort) {
        int safePage = Math.max(page, 0);
        int safeSize = size <= 0 ? 20 : Math.min(size, 100);

        Sort sortSpec = Sort.by(Sort.Direction.DESC, "operatedAt");
        if (sort != null && !sort.isBlank()) {
            String[] parts = sort.split(",");
            String property = parts[0].trim();
            Sort.Direction direction = parts.length > 1 && "asc".equalsIgnoreCase(parts[1].trim())
                    ? Sort.Direction.ASC
                    : Sort.Direction.DESC;
            sortSpec = Sort.by(direction, property);
        }
        return PageRequest.of(safePage, safeSize, sortSpec);
    }

    private String normalizeRemark(String remark) {
        if (remark == null || remark.isBlank()) {
            return null;
        }
        return remark.trim();
    }

    private String currentOperator() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || authentication.getName() == null || authentication.getName().isBlank()) {
            return "system";
        }
        return authentication.getName();
    }

    BlacklistEntryResponse toResponse(BlacklistEntry entry) {
        return new BlacklistEntryResponse(
                entry.getId(),
                entry.getBrNumber(),
                entry.getBlacklistType(),
                entry.getBlacklistType().getLabel(),
                entry.getReason(),
                entry.getRemark(),
                entry.getStatus(),
                entry.getOperator(),
                entry.getOperatedAt(),
                entry.getVersion());
    }
}
