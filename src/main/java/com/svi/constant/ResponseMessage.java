package com.svi.constant;

public enum ResponseMessage {
    SAVED("Record saved."),
    FOUND("Records found."),
    DICE_WAITING("Waiting for the other player to press ROLL."),
    DICE_READY("Both players pressed ROLL."),
    SIGNAL_SAVED("Signal saved."),
    SIGNALS_FOUND("Signals found."),
    ROOM_JOINED("Room joined."),
    ROOM_DELETED("Room deleted."),
    MOVE_ACCEPTED("Move accepted.");

    private final String text;

    ResponseMessage(String text) {
        this.text = text;
    }

    public String text() {
        return text;
    }
}
