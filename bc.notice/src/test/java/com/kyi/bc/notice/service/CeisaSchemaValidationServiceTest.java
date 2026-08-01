package com.kyi.bc.notice.service;

import com.kyi.bc.notice.dto.ValidationResult;
import com.kyi.bc.notice.exception.BcPayloadValidationException;
import com.kyi.bc.notice.model.BcType;
import com.kyi.bc.notice.utils.BcPayloadValidator;

import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;

class CeisaSchemaValidationServiceTest {
    private final CeisaSchemaValidationService service =
            new CeisaSchemaValidationService(new BcPayloadValidator());

    @Test
    void returnsAllSchemaErrorsWithoutThrowing() {
        ValidationResult result =
                service.validate(BcType.BC23, Map.of("kodeDokumen", "23"));

        assertFalse(result.valid());
        assertFalse(result.errors().isEmpty());
    }

    @Test
    void blocksInvalidPayloadAtSubmissionBoundary() {
        assertThrows(BcPayloadValidationException.class,
                () -> service.validateOrThrow(BcType.BC30, Map.of("kodeDokumen", "30")));
    }
}
