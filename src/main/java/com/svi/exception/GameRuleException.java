package com.svi.exception;

import com.svi.constant.ErrorMessage;

/** The request is well formed but not allowed in the current state of the game. */
public class GameRuleException extends DomainException {
    public GameRuleException(ErrorMessage reason) {
        super(reason, null);
    }
}
