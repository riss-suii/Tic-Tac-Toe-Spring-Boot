package com.svi.exception;

import com.svi.constant.ErrorMessage;

public class InvalidRequestException extends DomainException {
    public InvalidRequestException() {
        super(ErrorMessage.BAD_REQUEST, null);
    }
}
