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

public class RemoveCourseSystemTests extends TUITest {

    // Test 1: Successfully remove a course (regular case)
    @Test
    public void testRemoveCourseSuccessfully() throws URISyntaxException, IOException, ParseException {
        // Set up inputs for both adding and then removing a course in one sequence
        setMockInput("0", "INF1A", "Introduction to Programming", "Intro to programming",
                "y", "Dr. John Smith", "john.smith@hindeburg.ac.uk", "Ms. Jane Doe", "jane.doe@hindeburg.ac.uk", "1", "1",
                "1", "lecture", "2020-01-01", "09:00", "2020-01-01", "10:00", "Room 101", "MONDAY", "true", "fasle",
                "1", "INF1A", "-1");

        View mockView = new TextUserInterface();
        SharedContext context = new SharedContext(mockView);
        loginAsAdminStaff(context);

        AdminStaffController adminStaffController = new AdminStaffController(context, mockView,
                new MockAuthenticationService(), new MockEmailService());

        // Start capturing output before running the controller
        startOutputCapture();

        // Run the controller once with the full sequence of inputs
        adminStaffController.manageCourses();

        // Verify the course was removed
        assertOutputContains("Course removed successfully and notifications sent to all affected users!");
    }

    // Test 2: Successfully remove a course with multiple students affected
    @Test
    public void testRemoveCourseWithMultipleStudents() throws URISyntaxException, IOException, ParseException {
        // Setup: Add a course
        setMockInput("0", "INF1A", "Introduction to Programming", "Intro to programming",
                "y", "Dr. John Smith", "john.smith@university.edu", "Ms. Jane Doe", "jane.doe@university.edu", "1", "1",
                "1", "lecture", "2025-04-14", "09:00", "2025-04-14", "10:00", "Room 101", "MONDAY", "true", "false",
                "-1", "2", "INF1A", "-1", "1", "INF1A", "-1");

        View mockView = new TextUserInterface();
        SharedContext context = new SharedContext(mockView);
        loginAsAdminStaff(context);

        AdminStaffController adminStaffController = new AdminStaffController(context, mockView,
                new MockAuthenticationService(), new MockEmailService());
        adminStaffController.manageCourses();

        // Add course to student's timetable
        loginAsStudent(context);
        StudentController studentController = new StudentController(context, mockView,
                new MockAuthenticationService(), new MockEmailService());
        studentController.manageTimetable();

        // Remove the course
        loginAsAdminStaff(context);

        // Create a new admin controller
        AdminStaffController adminStaffController2 = new AdminStaffController(context, mockView,
                new MockAuthenticationService(), new MockEmailService());

        startOutputCapture();
        adminStaffController2.manageCourses();

        // Verify the course was removed and student timetables are updated
        assertOutputContains("Course removed successfully and notifications sent to all affected users!");
    }

    // Test 3: Remove a course when no courses exist
    @Test
    public void testRemoveCourseNoCoursesExist() throws URISyntaxException, IOException, ParseException {
        // Setup: No courses added
        setMockInput("1", "INF1A", "-1");

        View mockView = new TextUserInterface();
        SharedContext context = new SharedContext(mockView);
        loginAsAdminStaff(context);

        AdminStaffController adminStaffController = new AdminStaffController(context, mockView,
                new MockAuthenticationService(), new MockEmailService());

        startOutputCapture();
        adminStaffController.manageCourses();

        // Verify error message
        assertOutputContains("There are no courses in the system to remove");
    }

    // Test 4: Remove a course from multiple courses
    @Test
    public void testRemoveCourseFromMultipleCourses() throws URISyntaxException, IOException, ParseException {
        // Setup: Add first course
        setMockInput("0", "INF1A", "Introduction to Programming", "Intro to programming",
                "y", "Dr. John Smith", "john.smith@university.edu", "Ms. Jane Doe", "jane.doe@university.edu", "1", "1",
                "1", "lecture", "2025-04-14", "09:00", "2025-04-14", "10:00", "Room 101", "MONDAY", "true", "false", "0", "MATH101", "Calculus I", "Calculus fundamentals",
                "y", "Dr. Alice Brown", "alice.brown@university.edu", "Mr. Bob White", "bob.white@university.edu", "0", "0",
                "1", "lecture", "2025-04-15", "09:00", "2025-04-15", "10:00", "Room 102", "TUESDAY", "true", "false",
                "-1", "1", "INF1A", "-1", "1", "MATH101", "-1"
        );

        View mockView = new TextUserInterface();
        SharedContext context = new SharedContext(mockView);
        loginAsAdminStaff(context);

        AdminStaffController adminStaffController = new AdminStaffController(context, mockView,
                new MockAuthenticationService(), new MockEmailService());
        adminStaffController.manageCourses();

        // Create a new admin controller
        AdminStaffController adminStaffController2 = new AdminStaffController(context, mockView,
                new MockAuthenticationService(), new MockEmailService());
        adminStaffController2.manageCourses();

        // Create a new admin controller
        AdminStaffController adminStaffController3 = new AdminStaffController(context, mockView,
                new MockAuthenticationService(), new MockEmailService());

        startOutputCapture();
        adminStaffController3.manageCourses();

        // Verify INF1A was removed, MATH101 remains
        assertOutputContains("Course removed successfully");
        assertOutputContains("Course removed successfully");
    }

    // Test 5: Remove a course when student timetable is empty
    @Test
    public void testRemoveCourseWithEmptyStudentTimetable() throws URISyntaxException, IOException, ParseException {
        setMockInput("0", "INF1A", "Introduction to Programming", "Intro to programming",
                "y", "Dr. John Smith", "john.smith@university.edu", "Ms. Jane Doe", "jane.doe@university.edu", "1", "1",
                "1", "lecture", "2025-04-14", "09:00", "2025-04-14", "10:00", "Room 101", "MONDAY", "true", "false",
                "-1", "2", "INF1A", "3", "INF1A", "-1", "1", "INF1A", "-1");

        View mockView = new TextUserInterface();
        SharedContext context = new SharedContext(mockView);
        loginAsAdminStaff(context);

        AdminStaffController adminStaffController = new AdminStaffController(context, mockView,
                new MockAuthenticationService(), new MockEmailService());
        adminStaffController.manageCourses();

        // Add course to student's timetable
        loginAsStudent(context);
        StudentController studentController = new StudentController(context, mockView,
                new MockAuthenticationService(), new MockEmailService());
        studentController.manageTimetable();

        // Remove the course
        loginAsAdminStaff(context);

        // Create a new admin controller
        AdminStaffController adminStaffController2 = new AdminStaffController(context, mockView,
                new MockAuthenticationService(), new MockEmailService());

        startOutputCapture();
        adminStaffController2.manageCourses();

        // Verify the course was removed and student timetables are updated
        assertOutputContains("Course removed successfully");
    }

    // Test 6: Remove a course when student timetable does not contain the course
    @Test
    public void testRemoveCourseNotInStudentTimetable() throws URISyntaxException, IOException, ParseException {
        setMockInput("0", "INF1A", "Introduction to Programming", "Intro to programming",
                "y", "Dr. John Smith", "john.smith@university.edu", "Ms. Jane Doe", "jane.doe@university.edu", "1", "1",
                "1", "lecture", "2025-04-14", "09:00", "2025-04-14", "10:00", "Room 101", "MONDAY", "true", "false", "0", "MATH101", "Calculus I", "Calculus fundamentals",
                "y", "Dr. Alice Brown", "alice.brown@university.edu", "Mr. Bob White", "bob.white@university.edu", "0", "0",
                "1", "lecture", "2025-04-15", "09:00", "2025-04-15", "10:00", "Room 102", "TUESDAY", "true", "false",
                "-1", "2", "INF1A", "-1", "1", "MATH101", "-1"
        );

        View mockView = new TextUserInterface();
        SharedContext context = new SharedContext(mockView);
        loginAsAdminStaff(context);

        AdminStaffController adminStaffController = new AdminStaffController(context, mockView,
                new MockAuthenticationService(), new MockEmailService());
        adminStaffController.manageCourses();

        // Create a new admin controller
        StudentController studentController = new StudentController(context, mockView,
                new MockAuthenticationService(), new MockEmailService());
        studentController.manageTimetable();

        // Create a new admin controller
        AdminStaffController adminStaffController3 = new AdminStaffController(context, mockView,
                new MockAuthenticationService(), new MockEmailService());

        startOutputCapture();
        adminStaffController3.manageCourses();

        // Verify INF1A was removed, MATH101 remains
        assertOutputContains("Course removed successfully");
    }

    // Test 8: Remove a course with non-existent course code
    @Test
    public void testRemoveCourseNonExistentCourseCode() throws URISyntaxException, IOException, ParseException {
        // Setup: Add a course
        setMockInput("0", "INF1A", "Introduction to Programming", "Intro to programming",
                "y", "Dr. John Smith", "john.smith@university.edu", "Ms. Jane Doe", "jane.doe@university.edu", "1", "1",
                "1", "lecture", "2025-04-14", "09:00", "2025-04-14", "10:00", "Room 101", "MONDAY", "true", "false",
                "1", "CS001", "-1");

        View mockView = new TextUserInterface();
        SharedContext context = new SharedContext(mockView);
        loginAsAdminStaff(context);

        AdminStaffController adminStaffController = new AdminStaffController(context, mockView,
                new MockAuthenticationService(), new MockEmailService());

        startOutputCapture();
        adminStaffController.manageCourses();

        // Verify error message
        assertOutputContains("Course with that code does not exist");
    }

    // Test 9: Remove a course with empty course code
    @Test
    public void testRemoveCourseEmptyCourseCode() throws URISyntaxException, IOException, ParseException {
        // Setup: Add a course
        setMockInput("0", "INF1A", "Introduction to Programming", "Intro to programming",
                "y", "Dr. John Smith", "john.smith@university.edu", "Ms. Jane Doe", "jane.doe@university.edu", "1", "1",
                "1", "lecture", "2025-04-14", "09:00", "2025-04-14", "10:00", "Room 101", "MONDAY", "true", "false",
                "1", "", "-1");

        View mockView = new TextUserInterface();
        SharedContext context = new SharedContext(mockView);
        loginAsAdminStaff(context);

        AdminStaffController adminStaffController = new AdminStaffController(context, mockView,
                new MockAuthenticationService(), new MockEmailService());

        startOutputCapture();
        adminStaffController.manageCourses();

        // Verify error message
        assertOutputContains("Provided courseCode is invalid");
    }
}