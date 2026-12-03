package it.uniroma2.ispw.slotwave.controller.application;

import it.uniroma2.ispw.slotwave.bean.CredentialsBean;
import it.uniroma2.ispw.slotwave.bean.UserBean;
import it.uniroma2.ispw.slotwave.config.AppContext;
import it.uniroma2.ispw.slotwave.exception.AuthenticationException;
import it.uniroma2.ispw.slotwave.model.User;

public class LoginController {
    public UserBean login(CredentialsBean credentials) throws AuthenticationException {
        try {
            User user = AppContext.get().getAuthenticationService()
                    .authenticate(credentials.getEmail(), credentials.getPassword());
            return BeanMapper.toBean(user);
        } finally {
            credentials.clearPassword();
        }
    }
}
