package it.uniroma2.ispw.slotwave.bean;

import it.uniroma2.ispw.slotwave.exception.InvalidInputException;

import java.util.Arrays;

public class RegistrationBean {
    private static final int NAME_MIN = 2;
    private static final int NAME_MAX = 80;

    private String fullName;
    private String email;
    private char[] password;

    public void setFullName(String fullName) throws InvalidInputException {
        String value = fullName == null ? "" : fullName.trim().replaceAll("\\s+", " ");
        if (value.length() < NAME_MIN || value.length() > NAME_MAX) {
            throw new InvalidInputException("Il nome deve avere tra " + NAME_MIN + " e " + NAME_MAX + " caratteri");
        }
        this.fullName = value;
    }

    public void setEmail(String email) throws InvalidInputException {
        this.email = AccountRules.normalizeEmail(email);
    }

    public void setPassword(char[] password, char[] confirmation) throws InvalidInputException {
        AccountRules.checkNewPassword(password, confirmation);
        this.password = password.clone();
    }

    public String getFullName() {
        return fullName;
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
