package com.demosdd.blacklist.api.dto;

import com.demosdd.blacklist.api.ErrorCode;

public record ErrorBody(ErrorCode code, String message) {
}
