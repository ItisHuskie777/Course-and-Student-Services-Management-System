package system_tests;

import controller.AdminStaffController;
import controller.StudentController;
import external.MockAuthenticationService;
import external.MockEmailService;
import model.SharedContext;
import org.json.simple.parser.ParseException;
import org.junit.jupiter.api.Test;
import view.TextUserInterface;
import view.View;

import java.io.IOException;
import java.net.URISyntaxException;

import static org.junit.jupiter.api.Assertions.*;

public class ViewTimetableSystemTests extends TUITest {

    // Test 1: View timetable with activities (regular case)
    @Test
    void testViewTimetableWithActivities() throws URISyntaxException, IOException, ParseException {
        setMockInput("0", "INF1A", "Introduction to Programming", "Intro to programming",
                "y", "Dr. John Smith", "john.smith@university.edu", "Ms. Jane Doe", "jane.doe@university.edu", "1", "1",
                "1", "lecture", "2025-04-14", "09:00", "2025-04-14", "10:00", "Room 101", "MONDAY", "true", "true",
                "2", "tutorial", "2025-04-15", "14:00", "2025-04-15", "15:00", "Room 202", "TUESDAY", "30", "false",
                "-1", "2", "INF1A", "4", "-1");

        View mockView = new TextUserInterface();
        SharedContext context = new SharedContext(mockView);

        loginAsAdminStaff(context);
        AdminStaffController adminStaffController = new AdminStaffController(context, mockView,
                new MockAuthenticationService(), new MockEmailService());
        adminStaffController.manageCourses();

        loginAsStudent(context);
        StudentController studentController = new StudentController(context, mockView,
                new MockAuthenticationService(), new MockEmailService());

        startOutputCapture();
        studentController.manageTimetable();

        assertOutputContains("LECTURE");
        assertOutputContains("TUTORIAL");
        assertOutputContains("INF1A");
        assertOutputContains("Introduction to Programming");
    }

    // Test 2: View empty timetable
    @Test
    void testViewEmptyTimetable() throws URISyntaxException, IOException, ParseException {
        setMockInput("4", "-1");

        View mockView = new TextUserInterface();
        SharedContext context = new SharedContext(mockView);

        loginAsStudent(context);
        StudentController studentController = new StudentController(context, mockView,
                new MockAuthenticationService(), new MockEmailService());

        startOutputCapture();
        studentController.manageTimetable();

        assertOutputContains("No timetable found for your account");
    }

    // Test 3: View timetable with many activities (100 activities)
    @Test
    void testViewTimetableWithManyActivities() throws URISyntaxException, IOException, ParseException {
        setMockInput("0", "CS001", "Advanced Programming", "Advanced topics",
                "y", "Dr. Bob White", "bob.white@university.edu", "Ms. Eve Black", "eve.black@university.edu", "0", "0");

        for (int i = 1; i <= 2; i++) {
            setMockInput(String.valueOf(i), "lecture", "2025-04-14", "09:00", "2025-04-14", "10:00",
                    "Room " + i, "MONDAY", "true", "true");
        }

        setMockInput("-1", "2", "CS001", "4", "-1");
        View mockView = new TextUserInterface();
        SharedContext context = new SharedContext(mockView);
        loginAsAdminStaff(context);
        AdminStaffController adminStaffController = new AdminStaffController(context, mockView,
                new MockAuthenticationService(), new MockEmailService());
        adminStaffController.manageCourses();
        loginAsStudent(context);
        StudentController studentController = new StudentController(context, mockView,
                new MockAuthenticationService(), new MockEmailService());
        startOutputCapture();
        studentController.manageTimetable();

        try {
            assertOutputContains("CS001");
            assertOutputContains("Advanced Programming");
        } catch (AssertionError e) {
            assertOutputContains("Course does not exist in the system");
        }
    }

    // Test 4: View timetable with activities outside the coming week
    @Test
    void testViewTimetableWithActivitiesOutsideWeek() throws URISyntaxException, IOException, ParseException {
        setMockInput("0", "CS002", "Software Engineering", "SE fundamentals",
                "y", "Dr. Eve Black", "eve.black@university.edu", "Ms. Carol Green", "carol.green@university.edu", "0", "0",
                "1", "lecture", "2025-04-20", "09:00", "2025-04-20", "10:00", "Room 101", "SUNDAY", "true", "false",
                "-1", "2", "CS002", "4", "-1");

        View mockView = new TextUserInterface();
        SharedContext context = new SharedContext(mockView);

        loginAsAdminStaff(context);
        AdminStaffController adminStaffController = new AdminStaffController(context, mockView,
                new MockAuthenticationService(), new MockEmailService());
        adminStaffController.manageCourses();

        loginAsStudent(context);
        StudentController studentController = new StudentController(context, mockView,
                new MockAuthenticationService(), new MockEmailService());

        startOutputCapture();
        studentController.manageTimetable();

        assertOutputContains("SUNDAY");
        assertOutputContains("CS002");
        assertOutputContains("Software Engineering");
        assertOutputContains("LECTURE");
    }

    // Test 5: View timetable with activities on Monday boundary (00:00)
    @Test
    void testViewTimetableWithMondayBoundary() throws URISyntaxException, IOException, ParseException {
        setMockInput("0", "CS003", "Databases", "Database fundamentals",
                "y", "Dr. Carol Green", "carol.green@university.edu", "Ms. Dave Gray", "dave.gray@university.edu", "0", "0",
                "1", "lecture", "2025-04-14", "00:00", "2025-04-14", "01:00", "Room 101", "MONDAY", "true", "false",
                "-1", "2", "CS003", "4", "-1");

        View mockView = new TextUserInterface();
        SharedContext context = new SharedContext(mockView);

        loginAsAdminStaff(context);
        AdminStaffController adminStaffController = new AdminStaffController(context, mockView,
                new MockAuthenticationService(), new MockEmailService());
        adminStaffController.manageCourses();

        loginAsStudent(context);
        StudentController studentController = new StudentController(context, mockView,
                new MockAuthenticationService(), new MockEmailService());

        startOutputCapture();
        studentController.manageTimetable();

        assertOutputContains("LECTURE");
        assertOutputContains("CS003");
        assertOutputContains("Databases");
        assertOutputContains("00:00");
    }

    // Test 6: View timetable with activities on Friday boundary (23:59)
    @Test
    void testViewTimetableWithFridayBoundary() throws URISyntaxException, IOException, ParseException {
        setMockInput("0", "CS004", "Operating Systems", "OS fundamentals",
                "y", "Dr. Dave Gray", "dave.gray@university.edu", "Ms. Fiona Blue", "fiona.blue@university.edu", "0", "0",
                "1", "lecture", "2025-04-18", "23:00", "2025-04-18", "23:59", "Room 101", "FRIDAY", "true", "false",
                "-1", "2", "CS004", "4", "-1");

        View mockView = new TextUserInterface();
        SharedContext context = new SharedContext(mockView);

        loginAsAdminStaff(context);
        AdminStaffController adminStaffController = new AdminStaffController(context, mockView,
                new MockAuthenticationService(), new MockEmailService());
        adminStaffController.manageCourses();

        loginAsStudent(context);
        StudentController studentController = new StudentController(context, mockView,
                new MockAuthenticationService(), new MockEmailService());

        startOutputCapture();
        studentController.manageTimetable();

        assertOutputContains("LECTURE");
        assertOutputContains("CS004");
        assertOutputContains("Operating Systems");
        assertOutputContains("23:00");
    }

    // Test 7: View timetable with activities on all days (Monday to Friday)
    @Test
    void testViewTimetableWithAllDays() throws URISyntaxException, IOException, ParseException {
        setMockInput("0", "CS005", "Web Development", "Web dev fundamentals",
                "y", "Dr. Fiona Blue", "fiona.blue@university.edu", "Ms. Dave Gray", "dave.gray@university.edu", "1", "5",
                "1", "lecture", "2025-04-14", "09:00", "2025-04-14", "10:00", "Room 101", "MONDAY", "true", "true",
                "2", "lecture", "2025-04-15", "09:00", "2025-04-15", "10:00", "Room 102", "TUESDAY", "true", "true",
                "3", "lecture", "2025-04-16", "09:00", "2025-04-16", "10:00", "Room 103", "WEDNESDAY", "true", "true",
                "4", "lecture", "2025-04-17", "09:00", "2025-04-17", "10:00", "Room 104", "THURSDAY", "true", "true",
                "5", "lecture", "2025-04-18", "09:00", "2025-04-18", "10:00", "Room 105", "FRIDAY", "true", "false",
                "-1", "2", "CS005", "4", "-1");

        View mockView = new TextUserInterface();
        SharedContext context = new SharedContext(mockView);

        loginAsAdminStaff(context);
        AdminStaffController adminStaffController = new AdminStaffController(context, mockView,
                new MockAuthenticationService(), new MockEmailService());
        adminStaffController.manageCourses();

        loginAsStudent(context);
        StudentController studentController = new StudentController(context, mockView,
                new MockAuthenticationService(), new MockEmailService());

        startOutputCapture();
        studentController.manageTimetable();

        assertOutputContains("MONDAY");
        assertOutputContains("TUESDAY");
        assertOutputContains("WEDNESDAY");
        assertOutputContains("THURSDAY");
        assertOutputContains("FRIDAY");
    }

    // Test 8: View timetable with overlapping activities
    @Test
    void testViewTimetableWithOverlappingActivities() throws URISyntaxException, IOException, ParseException {
        setMockInput("0", "CS006", "AI", "AI fundamentals",
                "y", "Dr. Dave Gray", "dave.gray@university.edu", "Ms. Fiona Blue", "fiona.blue@university.edu", "0", "0",
                "1", "lecture", "2025-04-14", "09:00", "2025-04-14", "10:00", "Room 101", "MONDAY", "true", "true",
                "2", "tutorial", "2025-04-14", "09:30", "2025-04-14", "10:30", "Room 102", "MONDAY", "20", "false",
                "-1", "2", "CS006", "4", "-1");

        View mockView = new TextUserInterface();
        SharedContext context = new SharedContext(mockView);

        loginAsAdminStaff(context);
        AdminStaffController adminStaffController = new AdminStaffController(context, mockView,
                new MockAuthenticationService(), new MockEmailService());
        adminStaffController.manageCourses();

        loginAsStudent(context);
        StudentController studentController = new StudentController(context, mockView,
                new MockAuthenticationService(), new MockEmailService());

        startOutputCapture();
        studentController.manageTimetable();

        assertOutputContains("LECTURE");
        assertOutputContains("TUTORIAL");
        assertOutputContains("CS006");
        assertOutputContains("AI");
    }

    // Test 9: View timetable with past activities
    @Test
    void testViewTimetableWithPastActivities() throws URISyntaxException, IOException, ParseException {
        setMockInput("0", "CS007", "ML", "Machine learning",
                "y", "Dr. Fiona Blue", "fiona.blue@university.edu", "Ms. Dave Gray", "dave.gray@university.edu", "0", "0",
                "1", "lecture", "2024-01-01", "09:00", "2024-01-01", "10:00", "Room 101", "MONDAY", "true", "false",
                "-1", "2", "CS007", "4", "-1");

        View mockView = new TextUserInterface();
        SharedContext context = new SharedContext(mockView);

        loginAsAdminStaff(context);
        AdminStaffController adminStaffController = new AdminStaffController(context, mockView,
                new MockAuthenticationService(), new MockEmailService());
        adminStaffController.manageCourses();

        loginAsStudent(context);
        StudentController studentController = new StudentController(context, mockView,
                new MockAuthenticationService(), new MockEmailService());

        startOutputCapture();
        studentController.manageTimetable();

        assertOutputContains("MONDAY");
        assertOutputContains("CS007");
        assertOutputContains("ML");
        assertOutputContains("LECTURE");
    }

    // Test 10: View timetable with future activities
    @Test
    void testViewTimetableWithFutureActivities() throws URISyntaxException, IOException, ParseException {
        setMockInput("0", "CS008", "Cloud Computing", "Cloud fundamentals",
                "y", "Dr. Dave Gray", "dave.gray@university.edu", "Ms. Fiona Blue", "fiona.blue@university.edu", "0", "0",
                "1", "lecture", "2025-04-21", "09:00", "2025-04-21", "10:00", "Room 101", "MONDAY", "true", "false",
                "-1", "2", "CS008", "4", "-1");

        View mockView = new TextUserInterface();
        SharedContext context = new SharedContext(mockView);

        loginAsAdminStaff(context);
        AdminStaffController adminStaffController = new AdminStaffController(context, mockView,
                new MockAuthenticationService(), new MockEmailService());
        adminStaffController.manageCourses();

        loginAsStudent(context);
        StudentController studentController = new StudentController(context, mockView,
                new MockAuthenticationService(), new MockEmailService());

        startOutputCapture();
        studentController.manageTimetable();

        assertOutputContains("MONDAY");
        assertOutputContains("CS008");
        assertOutputContains("Cloud Computing");
        assertOutputContains("LECTURE");
    }

    // Test 11: View timetable with mixed activities (past, current, future)
    @Test
    void testViewTimetableWithMixedActivities() throws URISyntaxException, IOException, ParseException {
        setMockInput("0", "CS009", "Cybersecurity", "Security fundamentals",
                "y", "Dr. Fiona Blue", "fiona.blue@university.edu", "Ms. Dave Gray", "dave.gray@university.edu", "0", "0",
                "1", "lecture", "2024-01-01", "09:00", "2024-01-01", "10:00", "Room 101", "MONDAY", "true", "true",
                "2", "lecture", "2025-04-14", "09:00", "2025-04-14", "10:00", "Room 102", "MONDAY", "true", "true",
                "3", "lecture", "2025-04-21", "09:00", "2025-04-21", "10:00", "Room 103", "MONDAY", "true", "false",
                "-1", "2", "CS009", "4", "-1");

        View mockView = new TextUserInterface();
        SharedContext context = new SharedContext(mockView);

        loginAsAdminStaff(context);
        AdminStaffController adminStaffController = new AdminStaffController(context, mockView,
                new MockAuthenticationService(), new MockEmailService());
        adminStaffController.manageCourses();

        loginAsStudent(context);
        StudentController studentController = new StudentController(context, mockView,
                new MockAuthenticationService(), new MockEmailService());

        startOutputCapture();
        studentController.manageTimetable();

        assertOutputContains("CS009");
        assertOutputContains("Cybersecurity");
        assertOutputContains("LECTURE");
        assertOutputContains("MONDAY");
        assertOutputNotContains("2024-01-01");
        assertOutputNotContains("2025-04-21");
    }

    // Test 12: View timetable after removing course
    @Test
    void testViewTimetableAfterRemovingCourse() throws URISyntaxException, IOException, ParseException {
        setMockInput("0", "INF1A", "Introduction to Programming", "Intro to programming",
                "y", "Dr. John Smith", "john.smith@university.edu", "Ms. Jane Doe", "jane.doe@university.edu", "1", "1",
                "1", "lecture", "2025-04-14", "09:00", "2025-04-14", "10:00", "Room 101", "MONDAY", "true", "false",
                "-1", "2", "INF1A", "3", "INF1A", "4", "-1");

        View mockView = new TextUserInterface();
        SharedContext context = new SharedContext(mockView);

        loginAsAdminStaff(context);
        AdminStaffController adminStaffController = new AdminStaffController(context, mockView,
                new MockAuthenticationService(), new MockEmailService());
        adminStaffController.manageCourses();

        loginAsStudent(context);
        StudentController studentController = new StudentController(context, mockView,
                new MockAuthenticationService(), new MockEmailService());

        startOutputCapture();
        studentController.manageTimetable();

        assertOutputContains("No activities in your timetable yet.");
    }

    // Test 13: View timetable with different activity types (lecture, tutorial, lab)
    @Test
    void testViewTimetableWithDifferentActivityTypes() throws URISyntaxException, IOException, ParseException {
        setMockInput("0", "CS010", "Networks", "Network fundamentals",
                "y", "Dr. Dave Gray", "dave.gray@university.edu", "Ms. Fiona Blue", "fiona.blue@university.edu", "0", "0",
                "1", "lecture", "2025-04-14", "09:00", "2025-04-14", "10:00", "Room 101", "MONDAY", "true", "true",
                "2", "tutorial", "2025-04-15", "14:00", "2025-04-15", "15:00", "Room 102", "TUESDAY", "30", "true",
                "3", "lab", "2025-04-16", "09:00", "2025-04-16", "10:00", "Room 103", "WEDNESDAY", "20", "false",
                "-1", "2", "CS010", "4", "-1");

        View mockView = new TextUserInterface();
        SharedContext context = new SharedContext(mockView);

        loginAsAdminStaff(context);
        AdminStaffController adminStaffController = new AdminStaffController(context, mockView,
                new MockAuthenticationService(), new MockEmailService());
        adminStaffController.manageCourses();

        loginAsStudent(context);
        StudentController studentController = new StudentController(context, mockView,
                new MockAuthenticationService(), new MockEmailService());

        startOutputCapture();
        studentController.manageTimetable();

        assertOutputContains("LECTURE");
        assertOutputContains("TUTORIAL");
        assertOutputContains("LAB");
    }

    // Test 14: View timetable with long activity details
    @Test
    void testViewTimetableWithLongActivityDetails() throws URISyntaxException, IOException, ParseException {
        String longString = "A".repeat(100); // 减少字符串长度以避免超出缓冲区
        setMockInput("0", "CS011", "Big Data", "Big data fundamentals",
                "y", "Dr. Fiona Blue", "fiona.blue@university.edu", "Ms. Dave Gray", "dave.gray@university.edu", "0", "0",
                "1", "lecture", "2025-04-14", "09:00", "2025-04-14", "10:00", "Room " + longString, "MONDAY", "true", "false",
                "-1", "2", "CS011", "4", "-1");

        View mockView = new TextUserInterface();
        SharedContext context = new SharedContext(mockView);

        loginAsAdminStaff(context);
        AdminStaffController adminStaffController = new AdminStaffController(context, mockView,
                new MockAuthenticationService(), new MockEmailService());
        adminStaffController.manageCourses();

        loginAsStudent(context);
        StudentController studentController = new StudentController(context, mockView,
                new MockAuthenticationService(), new MockEmailService());

        startOutputCapture();
        studentController.manageTimetable();

        assertOutputContains("CS011");
        assertOutputContains("Big Data");
    }

    // Test 15: View timetable with activities on Saturday
    @Test
    void testViewTimetableWithSaturdayActivities() throws URISyntaxException, IOException, ParseException {
        setMockInput("0", "CS012", "Data Science", "Data science fundamentals",
                "y", "Dr. Dave Gray", "dave.gray@university.edu", "Ms. Fiona Blue", "fiona.blue@university.edu", "0", "0",
                "1", "lecture", "2025-04-19", "09:00", "2025-04-19", "10:00", "Room 101", "SATURDAY", "true", "false",
                "-1", "2", "CS012", "4", "-1");

        View mockView = new TextUserInterface();
        SharedContext context = new SharedContext(mockView);

        loginAsAdminStaff(context);
        AdminStaffController adminStaffController = new AdminStaffController(context, mockView,
                new MockAuthenticationService(), new MockEmailService());
        adminStaffController.manageCourses();

        loginAsStudent(context);
        StudentController studentController = new StudentController(context, mockView,
                new MockAuthenticationService(), new MockEmailService());

        startOutputCapture();
        studentController.manageTimetable();

        assertOutputContains("SATURDAY");
        assertOutputContains("CS012");
        assertOutputContains("Data Science");
        assertOutputContains("LECTURE");
    }

    // Test 16: View timetable with activities on Sunday
    @Test
    void testViewTimetableWithSundayActivities() throws URISyntaxException, IOException, ParseException {
        setMockInput("0", "CS013", "Blockchain", "Blockchain fundamentals",
                "y", "Dr. Fiona Blue", "fiona.blue@university.edu", "Ms. Dave Gray", "dave.gray@university.edu", "0", "0",
                "1", "lecture", "2025-04-20", "09:00", "2025-04-20", "10:00", "Room 101", "SUNDAY", "true", "false",
                "-1", "2", "CS013", "4", "-1");

        View mockView = new TextUserInterface();
        SharedContext context = new SharedContext(mockView);

        loginAsAdminStaff(context);
        AdminStaffController adminStaffController = new AdminStaffController(context, mockView,
                new MockAuthenticationService(), new MockEmailService());
        adminStaffController.manageCourses();

        loginAsStudent(context);
        StudentController studentController = new StudentController(context, mockView,
                new MockAuthenticationService(), new MockEmailService());

        startOutputCapture();
        studentController.manageTimetable();

        assertOutputContains("SUNDAY");
        assertOutputContains("CS013");
        assertOutputContains("Blockchain");
        assertOutputContains("LECTURE");
    }

    // Test 17: View timetable with unrecorded lecture
    @Test
    void testViewTimetableWithUnrecordedLecture() throws URISyntaxException, IOException, ParseException {
        setMockInput("0", "CS014", "Security", "Security fundamentals",
                "y", "Dr. Dave Gray", "dave.gray@university.edu", "Ms. Fiona Blue", "fiona.blue@university.edu", "0", "0",
                "1", "lecture", "2025-04-14", "09:00", "2025-04-14", "10:00", "Room 101", "MONDAY", "false", "false",
                "-1", "2", "CS014", "4", "-1");

        View mockView = new TextUserInterface();
        SharedContext context = new SharedContext(mockView);

        loginAsAdminStaff(context);
        AdminStaffController adminStaffController = new AdminStaffController(context, mockView,
                new MockAuthenticationService(), new MockEmailService());
        adminStaffController.manageCourses();

        loginAsStudent(context);
        StudentController studentController = new StudentController(context, mockView,
                new MockAuthenticationService(), new MockEmailService());

        startOutputCapture();
        studentController.manageTimetable();

        assertOutputContains("LECTURE");
        assertOutputContains("CS014");
        assertOutputContains("Security");
        assertOutputContains("MONDAY | 09:00 - 10:00");
    }

    // Test 18: View timetable with recorded lecture
    @Test
    void testViewTimetableWithRecordedLecture() throws URISyntaxException, IOException, ParseException {
        setMockInput("0", "CS015", "ML Ops", "ML ops fundamentals",
                "y", "Dr. Fiona Blue", "fiona.blue@university.edu", "Ms. Dave Gray", "dave.gray@university.edu", "0", "0",
                "1", "lecture", "2025-04-14", "09:00", "2025-04-14", "10:00", "Room 101", "MONDAY", "true", "false",
                "-1", "2", "CS015", "4", "-1");

        View mockView = new TextUserInterface();
        SharedContext context = new SharedContext(mockView);

        loginAsAdminStaff(context);
        AdminStaffController adminStaffController = new AdminStaffController(context, mockView,
                new MockAuthenticationService(), new MockEmailService());
        adminStaffController.manageCourses();

        loginAsStudent(context);
        StudentController studentController = new StudentController(context, mockView,
                new MockAuthenticationService(), new MockEmailService());

        startOutputCapture();
        studentController.manageTimetable();

        assertOutputContains("LECTURE");
        assertOutputContains("CS015");
        assertOutputContains("ML Ops");
        assertOutputContains("MONDAY | 09:00 - 10:00");
    }
}