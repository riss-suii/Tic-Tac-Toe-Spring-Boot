package com.svi.constant;

public enum ErrorMessage {
    BAD_REQUEST("Invalid request."),
    NOT_FOUND("Record not found."),
    SERVER_ERROR("The server ran into an unexpected exception."),
    METHOD_NOT_ALLOWED("Method not allowed."),
    UNSUPPORTED_MEDIA_TYPE("Unsupported media type."),
    NOT_ACCEPTABLE("Not acceptable."),
    CELL_OCCUPIED("location is already taken"),
    NOT_YOUR_TURN("It is not your turn."),
    GAME_OVER("The game is already over."),
    ROOM_FULL("The room already has two players."),
    ROOM_NOT_STARTED("The game has not started."),
    UNABLE_TO_SAVE("Unable to save record"),
    UNABLE_TO_READ("Unable to read records"),
    UNABLE_TO_DELETE("Unable to delete record");

    private final String text;

    ErrorMessage(String text) {
        this.text = text;
    }

    public String text() {
        return text;
    }
}
