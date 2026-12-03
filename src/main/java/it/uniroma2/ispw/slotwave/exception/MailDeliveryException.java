package it.uniroma2.ispw.slotwave.exception;

import java.io.Serial;

public class MailDeliveryException extends Exception {
    @Serial
    private static final long serialVersionUID = 1L;

    public MailDeliveryException(String message, Throwable cause) {
        super(message, cause);
    }
}
