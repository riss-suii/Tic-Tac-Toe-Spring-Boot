package com.svi.exception;

import com.svi.constant.ErrorMessage;

public class StorageUnavailableException extends DomainException {
    public StorageUnavailableException() {
        super(ErrorMessage.STORAGE_UNAVAILABLE, null);
    }
}
