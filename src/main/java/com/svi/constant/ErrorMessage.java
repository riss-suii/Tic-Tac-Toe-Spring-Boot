package com.svi.constant;

public enum ErrorMessage {
    BAD_REQUEST("GEN-400", "Invalid request."),
    NOT_FOUND("REC-404", "Record not found."),
    SERVER_ERROR("GEN-500", "The server ran into an unexpected exception."),
    METHOD_NOT_ALLOWED("GEN-405", "Method not allowed."),
    UNSUPPORTED_MEDIA_TYPE("GEN-415", "Unsupported media type."),
    NOT_ACCEPTABLE("GEN-406", "Not acceptable."),
    CELL_OCCUPIED("GAME-CELL-TAKEN", "location is already taken"),
    NOT_YOUR_TURN("GAME-NOT-YOUR-TURN", "It is not your turn."),
    GAME_OVER("GAME-OVER", "The game is already over."),
    ROOM_FULL("ROOM-FULL", "The room already has two players."),
    ROOM_NOT_STARTED("ROOM-NOT-STARTED", "The game has not started."),
    UNABLE_TO_SAVE("STORAGE-SAVE-FAILED", "Unable to save record"),
    UNABLE_TO_READ("STORAGE-READ-FAILED", "Unable to read records"),
    UNABLE_TO_DELETE("STORAGE-DELETE-FAILED", "Unable to delete record");

    private final String code;
    private final String text;

    ErrorMessage(String code, String text) {
        this.code = code;
        this.text = text;
    }

    public String code() {
        return code;
    }

    public String text() {
        return text;
    }
}
