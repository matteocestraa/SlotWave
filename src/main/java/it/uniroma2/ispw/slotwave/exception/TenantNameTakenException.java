package it.uniroma2.ispw.slotwave.exception;

import java.io.Serial;

public class TenantNameTakenException extends Exception {
    @Serial
    private static final long serialVersionUID = 1L;

    public TenantNameTakenException(String name) {
        super("Esiste gia' una struttura chiamata \"" + name + "\": scegli un nome diverso (es. aggiungi la citta').");
    }
}
