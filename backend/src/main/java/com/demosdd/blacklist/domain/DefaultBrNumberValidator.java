package com.demosdd.blacklist.domain;

import com.demosdd.blacklist.api.BusinessException;
import com.demosdd.blacklist.api.ErrorCode;
import org.springframework.stereotype.Component;

@Component
public class DefaultBrNumberValidator implements BrNumberValidator {

    private static final String PATTERN = "^[A-Za-z0-9-]{8,20}$";

    @Override
    public void validate(String brNumber) {
        if (brNumber == null || brNumber.isBlank()) {
            throw new BusinessException(ErrorCode.VALIDATION_ERROR, "BR号不能为空");
        }
        String trimmed = brNumber.trim();
        if (!trimmed.matches(PATTERN)) {
            throw new BusinessException(ErrorCode.VALIDATION_ERROR,
                    "BR号必须为8-20位字母、数字或连字符");
        }
    }
}
