package com.kyi.bc.notice.dto;

import java.util.List;

public record ValidationResult(boolean valid, String kodeDokumen, List<String> errors) {
}
