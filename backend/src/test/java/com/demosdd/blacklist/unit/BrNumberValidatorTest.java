package com.demosdd.blacklist.unit;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.demosdd.blacklist.api.BusinessException;
import com.demosdd.blacklist.api.ErrorCode;
import com.demosdd.blacklist.domain.DefaultBrNumberValidator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class BrNumberValidatorTest {

    private DefaultBrNumberValidator validator;

    @BeforeEach
    void setUp() {
        validator = new DefaultBrNumberValidator();
    }

    @Test
    void acceptsValidBrNumber() {
        assertThatCode(() -> validator.validate("ABCD1234")).doesNotThrowAnyException();
        assertThatCode(() -> validator.validate("12345678")).doesNotThrowAnyException();
        assertThatCode(() -> validator.validate("AB-12-CD-34")).doesNotThrowAnyException();
    }

    @Test
    void rejectsTooShortBrNumber() {
        assertThatThrownBy(() -> validator.validate("ABC1234"))
                .isInstanceOf(BusinessException.class)
                .extracting(ex -> ((BusinessException) ex).getCode())
                .isEqualTo(ErrorCode.VALIDATION_ERROR);
    }

    @Test
    void rejectsTooLongBrNumber() {
        assertThatThrownBy(() -> validator.validate("A".repeat(21)))
                .isInstanceOf(BusinessException.class);
    }

    @Test
    void rejectsInvalidCharacters() {
        assertThatThrownBy(() -> validator.validate("ABCD_12345"))
                .isInstanceOf(BusinessException.class);
    }

    @Test
    void rejectsBlankBrNumber() {
        assertThatThrownBy(() -> validator.validate("   "))
                .isInstanceOf(BusinessException.class);
    }
}
