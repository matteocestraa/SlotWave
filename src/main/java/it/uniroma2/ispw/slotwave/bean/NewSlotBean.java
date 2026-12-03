package it.uniroma2.ispw.slotwave.bean;

import it.uniroma2.ispw.slotwave.exception.InvalidInputException;

import java.time.LocalDate;
import java.time.LocalTime;

public class NewSlotBean {
    private String resourceId;
    private LocalDate date;
    private LocalTime startTime;
    private LocalTime endTime;
    private int capacity;

    public void setResourceId(String resourceId) throws InvalidInputException {
        this.resourceId = NewResourceBean.requireText(resourceId, "Scegli una risorsa");
    }

    public void setDate(LocalDate date) throws InvalidInputException {
        if (date == null) {
            throw new InvalidInputException("Scegli un giorno");
        }
        this.date = date;
    }

    public void setTimes(LocalTime start, LocalTime end) throws InvalidInputException {
        if (start == null || end == null || !end.isAfter(start)) {
            throw new InvalidInputException("L'orario di fine deve seguire quello di inizio");
        }
        this.startTime = start;
        this.endTime = end;
    }

    public void setCapacity(int capacity) throws InvalidInputException {
        if (capacity <= 0) {
            throw new InvalidInputException("La capienza deve essere almeno 1");
        }
        this.capacity = capacity;
    }

    public String getResourceId() {
        return resourceId;
    }

    public LocalDate getDate() {
        return date;
    }

    public LocalTime getStartTime() {
        return startTime;
    }

    public LocalTime getEndTime() {
        return endTime;
    }

    public int getCapacity() {
        return capacity;
    }
}
