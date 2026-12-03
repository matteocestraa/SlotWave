package it.uniroma2.ispw.slotwave.bean;

import it.uniroma2.ispw.slotwave.exception.InvalidInputException;

import java.util.Arrays;
import java.util.Locale;

public final class AccountRules {
    public static final int PASSWORD_MIN = 8;
    public static final int PASSWORD_MAX = 64;
    public static final String STRENGTH_HINT = "Almeno " + PASSWORD_MIN + " caratteri, con almeno una lettera e un numero";

    private static final int EMAIL_MAX = 160;
    private static final int LOCAL_MAX = 64;
    private static final int LABEL_MAX = 63;
    private static final String LOCAL_SYMBOLS = "._%+-";

    private AccountRules() {
    }

    public static String normalizeEmail(String email) throws InvalidInputException {
        String value = email == null ? "" : email.trim().toLowerCase(Locale.ROOT);
        if (value.isEmpty()) {
            throw new InvalidInputException("Inserisci l'indirizzo email");
        }
        if (value.length() > EMAIL_MAX || !isValidEmail(value)) {
            throw new InvalidInputException("Inserisci un indirizzo email valido (es. nome@gmail.com)");
        }
        return value;
    }

    private static boolean isValidEmail(String value) {
        int at = value.indexOf('@');
        if (at <= 0 || at != value.lastIndexOf('@')) {
            return false;
        }
        String local = value.substring(0, at);
        String[] labels = value.substring(at + 1).split("\\.", -1);
        if (local.length() > LOCAL_MAX || local.startsWith(".") || local.endsWith(".") || local.contains("..")
                || !local.chars().allMatch(c -> isAsciiAlnum(c) || LOCAL_SYMBOLS.indexOf(c) >= 0)) {
            return false;
        }
        if (labels.length < 2) {
            return false;
        }
        for (String label : labels) {
            if (label.isEmpty() || label.length() > LABEL_MAX || label.startsWith("-") || label.endsWith("-")
                    || !label.chars().allMatch(c -> isAsciiAlnum(c) || c == '-')) {
                return false;
            }
        }
        String tld = labels[labels.length - 1];
        return tld.length() >= 2 && tld.chars().allMatch(c -> c >= 'a' && c <= 'z');
    }

    private static boolean isAsciiAlnum(int c) {
        return (c >= 'a' && c <= 'z') || (c >= '0' && c <= '9');
    }

    public static boolean isStrong(char[] password) {
        if (password == null || password.length < PASSWORD_MIN || password.length > PASSWORD_MAX) {
            return false;
        }
        boolean letter = false;
        boolean digit = false;
        for (char c : password) {
            letter |= Character.isLetter(c);
            digit |= Character.isDigit(c);
        }
        return letter && digit;
    }

    public static void checkNewPassword(char[] password, char[] confirmation) throws InvalidInputException {
        if (password == null || password.length == 0) {
            throw new InvalidInputException("Inserisci la nuova password");
        }
        if (!isStrong(password)) {
            throw new InvalidInputException("Password troppo debole: " + STRENGTH_HINT.toLowerCase(Locale.ROOT)
                    + " (massimo " + PASSWORD_MAX + ")");
        }
        if (!Arrays.equals(password, confirmation)) {
            throw new InvalidInputException("Le due password non coincidono");
        }
    }
}
