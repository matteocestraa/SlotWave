package it.uniroma2.ispw.slotwave.bean;

import it.uniroma2.ispw.slotwave.exception.InvalidInputException;

import java.util.Arrays;
import java.util.regex.Pattern;

public class NewPasswordBean {
    private static final Pattern CODE_FORMAT = Pattern.compile("^\\d{6}$");

    private String email;
    private String code;
    private char[] password;

    public void setEmail(String email) throws InvalidInputException {
        this.email = AccountRules.normalizeEmail(email);
    }

    public void setCode(String code) throws InvalidInputException {
        String value = code == null ? "" : code.replace(" ", "").trim();
        if (!CODE_FORMAT.matcher(value).matches()) {
            throw new InvalidInputException("Il codice e' composto da 6 cifre");
        }
        this.code = value;
    }

    public void setPassword(char[] password, char[] confirmation) throws InvalidInputException {
        AccountRules.checkNewPassword(password, confirmation);
        this.password = password.clone();
    }

    public String getEmail() {
        return email;
    }

    public String getCode() {
        return code;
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
