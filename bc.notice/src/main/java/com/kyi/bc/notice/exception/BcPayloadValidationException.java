package com.kyi.bc.notice.exception;

import java.util.List;

public class BcPayloadValidationException extends IllegalArgumentException {
    private final List<String> errors;

    public BcPayloadValidationException(List<String> errors) {
        super("Invalid BC payload: " + String.join("; ", errors));
        this.errors = List.copyOf(errors);
    }

    public List<String> getErrors() {
        return errors;
    }
}
