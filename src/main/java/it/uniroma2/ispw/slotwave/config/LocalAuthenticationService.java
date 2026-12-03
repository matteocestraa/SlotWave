package it.uniroma2.ispw.slotwave.config;

import it.uniroma2.ispw.slotwave.dao.UserDAO;
import it.uniroma2.ispw.slotwave.exception.AuthenticationException;
import it.uniroma2.ispw.slotwave.model.User;
import it.uniroma2.ispw.slotwave.util.PasswordHasher;

public class LocalAuthenticationService implements AuthenticationService {
    private static final String WRONG_CREDENTIALS = "Email o password errati";

    private final UserDAO userDAO;

    public LocalAuthenticationService(UserDAO userDAO) {
        this.userDAO = userDAO;
    }

    @Override
    public User authenticate(String email, char[] password) throws AuthenticationException {
        User user = userDAO.findByEmail(email).orElseThrow(() -> new AuthenticationException(WRONG_CREDENTIALS));
        if (!PasswordHasher.matches(password, user.getPasswordHash())) {
            throw new AuthenticationException(WRONG_CREDENTIALS);
        }
        return user;
    }
}
