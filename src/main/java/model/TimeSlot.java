package model;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;

public class TimeSlot {
    private DayOfWeek day;
    private LocalDate startDate, endDate;
    private LocalTime startTime, endTime;
    public String courseCode;
    public final int activityId;
    public TimeSlotStatus status;
    public String location;      // Add location to TimeSlot since it's the necessary information for the timetable

    public TimeSlot(DayOfWeek day, LocalDate startDate, LocalTime startTime,
                    LocalDate endDate, LocalTime endTime, String courseCode,
                    int activityId, TimeSlotStatus status, String location) {

        if (courseCode == null) {
            throw new IllegalArgumentException(("Course code cannot be null"));
        }
        if (activityId < 0){
            throw new IllegalArgumentException("Activity ID must be no-negative");
        }

        this.day = day;
        this.startDate = startDate;
        this.startTime = startTime;
        this.endDate = endDate;
        this.endTime = endTime;
        this.courseCode = courseCode;
        this.activityId = activityId;
        this.status = status;
        this.location = location;
    }

    public boolean hasCourseCode(String courseCode) {
        return courseCode.equals(this.courseCode);
    }

    public boolean hasActivityId(int activityId) {
        return this.activityId == activityId;
    }


    public boolean isChosen() {
        return status == TimeSlotStatus.CHOSEN;
    }

    public DayOfWeek getDay() {
        return day;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public LocalDate getEndDate() {
        return endDate;
    }

    public LocalTime getStartTime() {
        return startTime;
    }

    public LocalTime getEndTime() {
        return endTime;
    }

    @Override
    public String toString() {
        return "TimeSlot{" +
                "day: " + day +
                ", startDate: " + startDate +
                ", startTime: " + startTime +
                ", endDate: " + endDate +
                ", endTime: " + endTime +
                ", courseCode: '" + courseCode + '\'' +
                ", activityId: " + activityId +
                ", status: " + status +
                ", location: " + location +
                '}';
    }
}