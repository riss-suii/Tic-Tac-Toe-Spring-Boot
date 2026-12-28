package com.svi.exception;

import com.svi.constant.ErrorMessage;

public class RecordNotFoundException extends DomainException {
    public RecordNotFoundException() {
        super(ErrorMessage.NOT_FOUND, null);
    }
}
