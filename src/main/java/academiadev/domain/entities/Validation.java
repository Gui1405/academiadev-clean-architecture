package academiadev.domain.entities;

import academiadev.domain.exceptions.BusinessException;

final class Validation {

    private Validation() {
    }

    static String requireText(String value, String message) {
        if (value == null || value.isBlank()) {
            throw new BusinessException(message);
        }
        return value.trim();
    }

    static <T> T requireNonNull(T value, String message) {
        if (value == null) {
            throw new BusinessException(message);
        }
        return value;
    }
}
