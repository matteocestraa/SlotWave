package it.uniroma2.ispw.slotwave.bean;

import it.uniroma2.ispw.slotwave.exception.InvalidInputException;

public class NewResourceBean {
    private String name;
    private String type;

    public void setName(String name) throws InvalidInputException {
        this.name = requireText(name, "Inserisci il nome della risorsa");
    }

    public void setType(String type) throws InvalidInputException {
        this.type = requireText(type, "Inserisci il tipo di risorsa");
    }

    public String getName() {
        return name;
    }

    public String getType() {
        return type;
    }

    static String requireText(String value, String error) throws InvalidInputException {
        if (value == null || value.isBlank()) {
            throw new InvalidInputException(error);
        }
        return value.trim();
    }
}
