package parking;

import java.time.LocalDateTime;

public class Car {
    private final String number;
    private LocalDateTime entryTime;
    private int place = -1;

    public Car(String number) {
        this.number = number;
    }

    public String getNumber() {
        return number;
    }

    public LocalDateTime getEntryTime() {
        return entryTime;
    }

    public void setEntryTime(LocalDateTime entryTime) {
        this.entryTime = entryTime;
    }

    public int getPlace() {
        return place;
    }

    public void setPlace(int place) {
        this.place = place;
    }
}
