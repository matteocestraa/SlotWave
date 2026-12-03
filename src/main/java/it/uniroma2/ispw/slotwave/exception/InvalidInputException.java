package it.uniroma2.ispw.slotwave.exception;

import java.io.Serial;

public class InvalidInputException extends Exception {
    @Serial
    private static final long serialVersionUID = 1L;

    public InvalidInputException(String message) {
        super(message);
    }

    public InvalidInputException(String message, Throwable cause) {
        super(message, cause);
    }
}
