package com.demosdd.blacklist.api.dto;

import com.demosdd.blacklist.domain.BlacklistType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record UpdateBlacklistRequest(
        @NotNull(message = "黑名单类型不能为空") BlacklistType blacklistType,
        @NotBlank(message = "原因不能为空") @Size(max = 500, message = "原因不能超过500字") String reason,
        @Size(max = 1000, message = "备注不能超过1000字") String remark,
        @NotNull(message = "版本号不能为空") Long version
) {
}
