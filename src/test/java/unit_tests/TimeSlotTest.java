package unit_tests;
import model.TimeSlot;
import model.TimeSlotStatus;
import org.junit.Before;
import org.junit.Test;
import static org.junit.Assert.*;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
public class TimeSlotTest {
    private TimeSlot timeSlot;

    @Before
    public void setUp() {
        timeSlot = new TimeSlot(
                DayOfWeek.MONDAY,
                LocalDate.of(2024, 1, 1),
                LocalTime.of(9, 0),
                LocalDate.of(2024, 1, 1),
                LocalTime.of(10, 0),
                "COMP123",
                1,
                TimeSlotStatus.UNCHOSEN,
                "George Square"
        );
    }

    @Test
    public void testHasCourseCode() {
        assertTrue(timeSlot.hasCourseCode("COMP123"));
        assertFalse(timeSlot.hasCourseCode("COMP456"));
    }

    @Test
    public void testHasActivityId() {
        assertTrue(timeSlot.hasActivityId(1));
        assertFalse(timeSlot.hasActivityId(2));
    }

    @Test
    public void testIsChosen() {
        assertFalse(timeSlot.isChosen());
        timeSlot.status = TimeSlotStatus.CHOSEN;
        assertTrue(timeSlot.isChosen());
    }

    @Test
    public void testGetters() {
        assertEquals(DayOfWeek.MONDAY, timeSlot.getDay());
        assertEquals(LocalDate.of(2024, 1, 1), timeSlot.getStartDate());
        assertEquals(LocalTime.of(9, 0), timeSlot.getStartTime());
        assertEquals(LocalDate.of(2024, 1, 1), timeSlot.getEndDate());
        assertEquals(LocalTime.of(10, 0), timeSlot.getEndTime());
    }
}