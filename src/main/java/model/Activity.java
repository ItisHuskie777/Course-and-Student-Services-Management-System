package model;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;

public abstract class Activity {

    //TODO (CL) - add type
    private final int id;
    private final String type; // TODO (CL): remove this field, as it is not used in the constructor
    private final LocalDate startDate;
    private final LocalTime startTime;
    private final LocalDate endDate;
    private final LocalTime endTime;
    private final String location;
    private final DayOfWeek day;


    // TODO(CL) - make constructors more efficent
    public Activity (int id, String type, LocalDate startDate, LocalTime startTime,
                     LocalDate endDate, LocalTime endTime, String location, DayOfWeek day) {
        if (id < 0) {
            throw new IllegalArgumentException("ID must be non-negative");
        }
        if (type == null || startDate == null || startTime == null || endDate == null ||
                endTime == null || location == null || day == null){
            throw new IllegalArgumentException("Parameters cannot be null");
        }

        this.id = id;
        this.type = type;
        this.startDate = startDate;
        this.startTime = startTime;
        this.endDate = endDate;
        this.endTime = endTime;
        this.location = location;
        // TODO (CL)- startDate.getDayOfWeek() will ignore the day parameter, and calculate the startDate dat dynamically
        //this.day = startDate.getDayOfWeek();
        this.day = day;
    }

    public boolean hasId(int id) {
        return this.id == id;
    }

    public String getType() { return type; }

    public int getId() {
        return id;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public LocalTime getStartTime() {
        return startTime;
    }

    public LocalDate getEndDate() {
        return endDate;
    }

    public LocalTime getEndTime() {
        return endTime;
    }

    public String getLocation() {
        return location;
    }

    public DayOfWeek getDay() {
        return day;
    }

    @Override
    public String toString() {
        return "Activity{" +
                "id: " + id +
                ", type: '" + type + '\'' +
                ", startDate: " + startDate +
                ", startTime: " + startTime +
                ", endDate: " + endDate +
                ", endTime: " + endTime +
                ", location: '" + location + '\'' +
                ", day: " + day +
                '}';
    }
}

