package com.example.f1.validation;

import com.example.f1.api.dto.BetRequest;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

class BetRequestValidationTest {

    static Validator validator;

    @BeforeAll
    static void init() {
        validator = Validation.buildDefaultValidatorFactory().getValidator();
    }

    @Test
    void amountMustBePositive() {
        var br = new BetRequest("1", "E", "D", new BigDecimal("0"));
        var v = validator.validate(br);
        assertThat(v).isNotEmpty();
    }

    @Test
    void fieldsCantBeBlankOrNull() {
        var br = new BetRequest(null, "", "", new BigDecimal("1"));
        var v = validator.validate(br);
        assertThat(v.size()).isGreaterThanOrEqualTo(3);
    }
}
