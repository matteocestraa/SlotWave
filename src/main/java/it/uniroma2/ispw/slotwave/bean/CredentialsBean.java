package it.uniroma2.ispw.slotwave.bean;

import it.uniroma2.ispw.slotwave.exception.InvalidInputException;

import java.util.Arrays;

public class CredentialsBean {
    private String email;
    private char[] password;

    public void setEmail(String email) throws InvalidInputException {
        this.email = AccountRules.normalizeEmail(email);
    }

    public void setPassword(char[] password) throws InvalidInputException {
        if (password == null || password.length == 0) {
            throw new InvalidInputException("Inserisci la password");
        }
        this.password = password.clone();
    }

    public String getEmail() {
        return email;
    }

    public char[] getPassword() {
        return password == null ? new char[0] : password.clone();
    }

    public void clearPassword() {
        if (password != null) {
            Arrays.fill(password, '\0');
        }
    }
}
