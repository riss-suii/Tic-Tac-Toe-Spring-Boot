package com.svi.exception;

import com.svi.constant.ErrorMessage;

/** Base of the application's own errors. It knows nothing about HTTP. */
public abstract class DomainException extends RuntimeException {
    private final ErrorMessage reason;

    protected DomainException(ErrorMessage reason, Throwable cause) {
        super(reason.text(), cause);
        this.reason = reason;
    }

    public ErrorMessage reason() {
        return reason;
    }
}
