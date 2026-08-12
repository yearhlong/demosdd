package com.demosdd.blacklist.api;

import com.demosdd.blacklist.api.dto.ApiResponse;
import com.demosdd.blacklist.api.dto.ErrorBody;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Map<String, String> FIELD_LABELS = Map.of(
            "brNumber", "BR号",
            "blacklistType", "黑名单类型",
            "reason", "原因",
            "remark", "备注",
            "version", "版本号");

    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<ApiResponse<Void>> handleBusiness(BusinessException ex) {
        HttpStatus status = switch (ex.getCode()) {
            case VALIDATION_ERROR -> HttpStatus.BAD_REQUEST;
            case DUPLICATE_ENTRY, CONFLICT -> HttpStatus.CONFLICT;
            case NOT_FOUND -> HttpStatus.NOT_FOUND;
            case FORBIDDEN -> HttpStatus.FORBIDDEN;
        };
        return ResponseEntity.status(status)
                .body(ApiResponse.fail(new ErrorBody(ex.getCode(), ex.getMessage())));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiResponse<Void>> handleValidation(MethodArgumentNotValidException ex) {
        String message = ex.getBindingResult().getFieldErrors().stream()
                .findFirst()
                .map(this::formatFieldError)
                .orElse("参数校验失败");
        return ResponseEntity.badRequest()
                .body(ApiResponse.fail(new ErrorBody(ErrorCode.VALIDATION_ERROR, message)));
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ApiResponse<Void>> handleAccessDenied() {
        return ResponseEntity.status(HttpStatus.FORBIDDEN)
                .body(ApiResponse.fail(new ErrorBody(ErrorCode.FORBIDDEN, "权限不足")));
    }

    private String formatFieldError(FieldError error) {
        String label = FIELD_LABELS.getOrDefault(error.getField(), error.getField());
        return label + "：" + error.getDefaultMessage();
    }
}
