package com.demosdd.blacklist.api;

import com.demosdd.blacklist.api.dto.ApiResponse;
import com.demosdd.blacklist.api.dto.BlacklistEntryResponse;
import com.demosdd.blacklist.api.dto.CreateBlacklistRequest;
import com.demosdd.blacklist.api.dto.PageResponse;
import com.demosdd.blacklist.api.dto.UpdateBlacklistRequest;
import com.demosdd.blacklist.domain.BlacklistType;
import com.demosdd.blacklist.service.BlacklistService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/gov-enterprise-blacklist")
public class BlacklistController {

    private final BlacklistService service;

    public BlacklistController(BlacklistService service) {
        this.service = service;
    }

    @GetMapping
    @PreAuthorize("hasAuthority('GOV_BL_VIEW')")
    public ApiResponse<PageResponse<BlacklistEntryResponse>> list(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) BlacklistType blacklistType,
            @RequestParam(defaultValue = "operatedAt,desc") String sort) {

        return ApiResponse.ok(service.listEntries(page, size, keyword, blacklistType, sort));
    }

    @PostMapping
    @PreAuthorize("hasAuthority('GOV_BL_WRITE')")
    public ResponseEntity<ApiResponse<BlacklistEntryResponse>> create(@Valid @RequestBody CreateBlacklistRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok(service.createEntry(request)));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('GOV_BL_WRITE')")
    public ApiResponse<BlacklistEntryResponse> update(
            @PathVariable Long id, @Valid @RequestBody UpdateBlacklistRequest request) {
        return ApiResponse.ok(service.updateEntry(id, request));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('GOV_BL_WRITE')")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        service.deleteEntry(id);
        return ApiResponse.ok(null);
    }
}
