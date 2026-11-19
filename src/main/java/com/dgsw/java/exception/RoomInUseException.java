package com.dgsw.java.exception;

public class RoomInUseException extends BusinessException {
    public RoomInUseException() {
        super(ErrorCode.ROOM_IN_USE);
    }
}
