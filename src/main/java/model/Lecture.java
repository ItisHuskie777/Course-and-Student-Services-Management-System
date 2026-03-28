package model;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;

public class Lecture extends Activity {
    private final boolean recorded;

    public Lecture(int id, String type, LocalDate startDate, LocalTime startTime,
                   LocalDate endDate, LocalTime endTime, String location,
                   DayOfWeek day, boolean recorded) {
        super(id, type, startDate, startTime, endDate, endTime,  location, day);
        this.recorded = recorded;
    }

    public boolean isRecorded() {
        return recorded;
    }

    @Override
    public String toString() {
        return "Lecture{" +
                "id: " + getId() +
                ", type: " + getType() +
                ", startDate: " + getStartDate() +
                ", startTime: " + getStartTime() +
                ", endDate: " + getEndDate() +
                ", endTime: " + getEndTime() +
                ", location: '" + getLocation() + '\'' +
                ", day: " + getDay() +
                ", recorded: " + recorded +
                '}';
    }
}