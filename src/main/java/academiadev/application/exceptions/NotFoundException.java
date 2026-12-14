package academiadev.application.exceptions;

import academiadev.domain.exceptions.BusinessException;

public class NotFoundException extends BusinessException {

    public NotFoundException(String message) {
        super(message);
    }
}
