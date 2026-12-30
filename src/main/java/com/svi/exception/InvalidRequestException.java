package com.svi.exception;

import com.svi.enums.ErrorMessage;

public class InvalidRequestException extends DomainException {
    public InvalidRequestException() {
        super(ErrorMessage.BAD_REQUEST, null);
    }
}
