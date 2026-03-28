package system_tests;

import controller.AdminStaffController;
import controller.StudentController;
import external.MockAuthenticationService;
import external.MockEmailService;
import model.Activity;
import model.SharedContext;
import org.json.simple.parser.ParseException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import view.TextUserInterface;
import view.View;

import java.io.IOException;
import java.lang.reflect.Field;
import java.net.URISyntaxException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.DayOfWeek;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public class ChooseTutorialOrLabForCourseSystemTests extends TUITest {

    // Test 1: Successfully choose a lab activity (regular case)
    @Test
    public void chooseLabActivitySuccessfully() throws URISyntaxException, IOException, ParseException {
        setMockInput(
                "0", "CS101", "Introduction to CS", "Basic CS course",
                "n", "Prof. X", "x@example.com", "Dr. Y", "y@example.com",
                "1", "1", "1", "lab", "2025-04-14", "13:00", "2025-04-14", "15:00", "Lab A", "TUESDAY", "50", "false", "-1", "2", "CS101", "5", "CS101", "1", "-1"
        );
        View mockView = new TextUserInterface();
        SharedContext context = new SharedContext(mockView);
        loginAsAdminStaff(context);
        AdminStaffController adminStaffController = new AdminStaffController(context, mockView, new MockAuthenticationService(), new MockEmailService());
        adminStaffController.manageCourses();

        loginAsStudent(context);
        StudentController studentController = new StudentController(context, mockView, new MockAuthenticationService(), new MockEmailService());
        startOutputCapture();
        studentController.manageTimetable();

        // Verify that the lab activity selection is successful
        assertOutputContains("Activity chosen successfully");
    }

    // Test 2: Successfully choose a tutorial activity with other activities (no conflict)
    @Test
    void chooseTutorialActivityWithNoConflict() throws URISyntaxException, IOException, ParseException {
        setMockInput("0", "INF1A", "Introduction to Programming", "Intro to programming",
                "y", "Dr. John Smith", "john.smith@university.edu", "Ms. Jane Doe", "jane.doe@university.edu", "1", "0",
                "1", "lecture", "2025-04-14", "09:00", "2025-04-14", "10:00", "Room 101", "MONDAY", "true", "true",
                "2", "tutorial", "2025-04-15", "14:00", "2025-04-15", "15:00", "Room 202", "TUESDAY", "30", "false",
                "-1", "2", "INF1A", "5", "INF1A", "2", "-1");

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

        assertOutputContains("Activity chosen successfully");
    }

    // Test 3: Choose activity when timetable is empty
    @Test
    void chooseActivityNoTimetable() throws URISyntaxException, IOException, ParseException {
        setMockInput("0", "INF1A", "Introduction to Programming", "Intro to programming",
                "y", "Dr. John Smith", "john.smith@university.edu", "Ms. Jane Doe", "jane.doe@university.edu", "0", "1",
                "1", "lab", "2025-04-14", "09:00", "2025-04-14", "10:00", "Room 101", "MONDAY", "20", "false",
                "-1", "5", "INF1A", "1", "-1");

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

        assertOutputContains("No timetable found for your account");
    }

    // Test 4: Choose activity when course is not in system
    @Test
    void chooseActivityCourseNotInSystem() throws URISyntaxException, IOException, ParseException {
        setMockInput("0", "INF1A", "Introduction to Programming", "Intro to programming",
                "y", "Dr. John Smith", "john.smith@university.edu", "Ms. Jane Doe", "jane.doe@university.edu", "1", "0",
                "1", "lecture", "2025-04-14", "09:00", "2025-04-14", "10:00", "Room 101", "MONDAY", "true", "false",
                "-1", "2", "INF1A", "5", "INF1B", "-1");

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

        assertOutputContains("Course does not exist in the system");
    }

    // Test 5: Choose activity when course is not in timetable
    @Test
    void chooseActivityCourseNotInTimetable() throws URISyntaxException, IOException, ParseException {
        setMockInput("0", "INF1A", "Introduction to Programming", "Intro to programming",
                "y", "Dr. John Smith", "john.smith@hindeburg.ac.uk", "Ms. Jane Doe", "jane.doe@hindeburg.ac.uk", "1", "1",
                "1", "lecture", "2020-01-01", "09:00", "2020-01-01", "10:00", "Room 101", "MONDAY", "false", "false",
                "0", "MATH101", "Calculus I", "Calculus fundamentals",
                "y", "Dr. Alice Brown", "alice.brown@university.edu", "Mr. Bob White", "bob.white@university.edu", "0", "0",
                "1", "lecture", "2020-01-01", "09:00", "2020-01-01", "10:00", "Room 102", "MONDAY", "false", "false",
                "-1", "2", "INF1A", "5", "MATH101", "1", "-1");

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

        assertOutputContains("You need to add this course to your timetable first");
    }

    // Test 6: Choose activity with incorrect activity ID
    @Test
    void chooseActivityIncorrectID() throws URISyntaxException, IOException, ParseException {
        setMockInput("0", "INF1A", "Introduction to Programming", "Intro to programming",
                "y", "Dr. John Smith", "john.smith@university.edu", "Ms. Jane Doe", "jane.doe@university.edu", "0", "1",
                "1", "lab", "2025-04-14", "09:00", "2025-04-14", "10:00", "Room 101", "MONDAY", "20", "false",
                "-1", "2", "INF1A", "5", "INF1A", "9999", "-1");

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

        assertOutputContains("Activity not found");
    }

    // Test 7: Choose activity with empty course code
    @Test
    void chooseActivityEmptyCourseCode() throws URISyntaxException, IOException, ParseException {
        setMockInput("0", "INF1A", "Introduction to Programming", "Intro to programming",
                "y", "Dr. John Smith", "john.smith@university.edu", "Ms. Jane Doe", "jane.doe@university.edu", "0", "1",
                "1", "lab", "2025-04-14", "09:00", "2025-04-14", "10:00", "Room 101", "MONDAY", "20", "false",
                "-1", "2", "INF1A", "5", "", "-1");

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

        assertOutputContains("Course code cannot be empty");
    }

}