package it.uniroma2.ispw.slotwave.bean;

import it.uniroma2.ispw.slotwave.exception.InvalidInputException;

public class ResetRequestBean {
    private String email;

    public void setEmail(String email) throws InvalidInputException {
        this.email = AccountRules.normalizeEmail(email);
    }

    public String getEmail() {
        return email;
    }
}
