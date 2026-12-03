package it.uniroma2.ispw.slotwave.exception;

import java.io.Serial;

public class OfferExpiredException extends Exception {
    @Serial
    private static final long serialVersionUID = 1L;

    public OfferExpiredException(String message) {
        super(message);
    }

    public OfferExpiredException(String message, Throwable cause) {
        super(message, cause);
    }
}
