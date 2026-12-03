package it.uniroma2.ispw.slotwave.config;

import it.uniroma2.ispw.slotwave.exception.AuthenticationException;
import it.uniroma2.ispw.slotwave.model.User;

public interface AuthenticationService {
    User authenticate(String email, char[] password) throws AuthenticationException;
}
