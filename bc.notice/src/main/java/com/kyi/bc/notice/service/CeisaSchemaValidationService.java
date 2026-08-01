package com.kyi.bc.notice.service;

import com.kyi.bc.notice.dto.ValidationResult;
import com.kyi.bc.notice.exception.BcPayloadValidationException;
import com.kyi.bc.notice.model.BcType;
import com.kyi.bc.notice.utils.BcPayloadValidator;

import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public class CeisaSchemaValidationService {
    private final BcPayloadValidator validator;

    public CeisaSchemaValidationService(BcPayloadValidator validator) {
        this.validator = validator;
    }

    public ValidationResult validate(BcType type, Map<String, Object> payload) {
        try {
            validator.validate(type, payload);
            return new ValidationResult(true, type.kode(), List.of());
        } catch (BcPayloadValidationException exception) {
            return new ValidationResult(false, type.kode(), exception.getErrors());
        }
    }

    public void validateOrThrow(BcType type, Map<String, Object> payload) {
        ValidationResult result = validate(type, payload);
        if (!result.valid()) {
            throw new BcPayloadValidationException(result.errors());
        }
    }
}
