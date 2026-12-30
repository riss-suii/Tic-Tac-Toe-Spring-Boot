package com.svi.exception;

import com.svi.enums.ErrorMessage;

public class StorageException extends DomainException {
    public StorageException(ErrorMessage reason, Throwable cause) {
        super(reason, cause);
    }
}
