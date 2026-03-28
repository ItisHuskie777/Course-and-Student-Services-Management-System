package model;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

import org.tinylog.Logger;

public class Timetable {
    private final String studentEmail;
    private final List<TimeSlot> timeSlots = new ArrayList<>();

    public Timetable(String studentEmail) {
        this.studentEmail = studentEmail;
    }

    public void addTimeSlot(String courseCode, DayOfWeek day, LocalDate startDate, LocalTime startTime, LocalDate
            endDate, LocalTime endTime, int activityId, String location) {
        TimeSlot timeSlot = new TimeSlot(day, startDate, startTime, endDate, endTime, courseCode, activityId, TimeSlotStatus.UNCHOSEN, location);
        timeSlots.add(timeSlot);
    }

    public String[] checkConflicts(LocalDate startDate, LocalTime startTime, LocalDate endDate, LocalTime endTime) {
        String[] conflictData = new String[2];

        for (TimeSlot slot : timeSlots) {
            LocalDate slotStartDate = slot.getStartDate();
            LocalDate slotEndDate = slot.getEndDate();
            LocalTime slotStartTime = slot.getStartTime();
            LocalTime slotEndTime = slot.getEndTime();

            // the only time dates don't overlap is if the end of one timeslot is before the other's start
            boolean dateOverlap = !(endDate.isBefore(slotStartDate) || startDate.isAfter(slotEndDate));

            boolean sameWeekday = startDate.getDayOfWeek() == slotStartDate.getDayOfWeek();

            boolean timeOverlap = startTime.isBefore(slotEndTime) && slotStartTime.isBefore(endTime);

            if (dateOverlap && sameWeekday && timeOverlap) {
                conflictData[0] = slot.courseCode;
                conflictData[1] = String.valueOf(slot.activityId);
                return conflictData;
            }
        }
        return null;  // if no conflicts return null
    }

    public boolean chooseActivity(String courseCode, int activityId) {
        for (TimeSlot slot : timeSlots) {
            if (slot.courseCode.equals(courseCode) && slot.activityId == activityId) {
                slot.status = TimeSlotStatus.CHOSEN;
                return true;
            }
        }
        return false; // if no slot was found
    }

    public boolean hasStudentEmail(String email) {
        return studentEmail.equals(email);
    }

    /**
     * Checks if the timetable contains any slots for the specified course
     * @param courseCode The course code to check
     * @return true if the timetable has slots for this course, false otherwise
     */

    public boolean hasSlotsForCourse(String courseCode) {
        for (TimeSlot slot : timeSlots) {
            if (slot.hasCourseCode(courseCode)) {
                return true;
            }
        }
        return false;
    }

    public int numChosenActivities() {
        int count = 0;
        for (TimeSlot slot : timeSlots) {
            if (slot.status == TimeSlotStatus.CHOSEN) {
                count++;
            }
        }
        return count;
    }

    public void removeSlotsForCourse(String courseCode) {
        Iterator<TimeSlot> iterator = timeSlots.iterator();
        while (iterator.hasNext()) {
            TimeSlot slot = iterator.next();
            if (slot.hasCourseCode(courseCode)) {
                iterator.remove(); // Remove the slot if it matches the course code
            }
        }
    }

    /**
     * Gets a copy of the time slots list to prevent external modification
     * @return A copy of the time slots list
     */
    public List<TimeSlot> getTimeSlots() {
        return new ArrayList<>(timeSlots);
    }

    @Override
    public String toString() {
        String result = "Timetable for " + studentEmail + ":\n";
        for (TimeSlot slot : timeSlots) {
            result += slot.toString() + "\n";
        }
        return result;
    }
}