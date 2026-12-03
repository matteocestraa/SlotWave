package it.uniroma2.ispw.slotwave.exception;

import java.io.Serial;

public class InvalidResetCodeException extends Exception {
    @Serial
    private static final long serialVersionUID = 1L;

    private final boolean restartRequired;

    public InvalidResetCodeException(String message, boolean restartRequired) {
        super(message);
        this.restartRequired = restartRequired;
    }

    public boolean isRestartRequired() {
        return restartRequired;
    }
}
