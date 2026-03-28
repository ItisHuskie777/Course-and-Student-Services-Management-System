package model;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;

public class Lab extends Activity {
        private final int capacity;

        public Lab(int id, String type, LocalDate startDate, LocalTime startTime,
                   LocalDate endDate, LocalTime endTime, String location,
                   DayOfWeek day, int capacity) {
            super(id, type, startDate, startTime, endDate, endTime, location, day);
            if (capacity < 0) {
                throw new IllegalArgumentException("Capacity must be non-negative");
            }
            this.capacity = capacity;
        }

        public int getCapacity() {
            return capacity;
        }

        @Override
        public String toString() {
            return "Lab{" +
                    "id: " + getId() +
                    ", startDate: " + getStartDate() +
                    ", startTime: " + getStartTime() +
                    ", endDate: " + getEndDate() +
                    ", endTime: " + getEndTime() +
                    ", location: '" + getLocation() + '\'' +
                    ", day: " + getDay() +
                    ", capacity: " + capacity +
                    '}';
        }
    }