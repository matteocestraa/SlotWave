package it.uniroma2.ispw.slotwave.exception;

import java.io.Serial;

public class EmailAlreadyRegisteredException extends Exception {
    @Serial
    private static final long serialVersionUID = 1L;

    private final String email;

    public EmailAlreadyRegisteredException(String email) {
        super("Esiste gia' un account con l'email " + email + ". Accedi oppure recupera la password.");
        this.email = email;
    }

    public String getEmail() {
        return email;
    }
}
