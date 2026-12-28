package com.svi.exception;

import com.svi.constant.ErrorMessage;

public class GameRuleException extends DomainException {
    public GameRuleException(ErrorMessage reason) {
        super(reason, null);
    }
}
