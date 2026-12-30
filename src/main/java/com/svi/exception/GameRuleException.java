package com.svi.exception;

import com.svi.enums.ErrorMessage;

public class GameRuleException extends DomainException {
    public GameRuleException(ErrorMessage reason) {
        super(reason, null);
    }
}
