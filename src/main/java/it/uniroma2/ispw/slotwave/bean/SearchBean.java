package it.uniroma2.ispw.slotwave.bean;

import it.uniroma2.ispw.slotwave.exception.InvalidInputException;

import java.time.LocalDate;

public class SearchBean {
    private String resourceId;
    private LocalDate date;

    public void setResourceId(String resourceId) throws InvalidInputException {
        if (resourceId == null || resourceId.isBlank()) {
            throw new InvalidInputException("Scegli una risorsa");
        }
        this.resourceId = resourceId;
    }

    public void setDate(LocalDate date) throws InvalidInputException {
        if (date == null) {
            throw new InvalidInputException("Scegli un giorno");
        }
        this.date = date;
    }

    public String getResourceId() {
        return resourceId;
    }

    public LocalDate getDate() {
        return date;
    }
}
