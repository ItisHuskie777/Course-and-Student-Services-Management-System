package system_tests;

import controller.AdminStaffController;
import controller.StudentController;
import external.MockAuthenticationService;
import external.MockEmailService;
import model.AuthenticatedUser;
import model.SharedContext;
import org.json.simple.parser.ParseException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import view.TextUserInterface;
import view.View;

import java.io.IOException;
import java.net.URISyntaxException;
import java.util.concurrent.CountDownLatch;

import static org.junit.jupiter.api.Assertions.*;

public class AddCourseToTimetableSystemTests extends TUITest {

    @Test
    void testAddCourseToTimetableSuccess() throws URISyntaxException, IOException, ParseException {
        setMockInput("0", "INF1A", "Introduction to Programming", "Intro to programming",
                "y", "Dr. John Smith", "john.smith@hindeburg.ac.uk", "Ms. Jane Doe", "jane.doe@hindeburg.ac.uk", "1", "1",
                "1", "lecture", "2020-01-01", "09:00", "2020-01-01", "10:00", "Room 101", "MONDAY", "true", "true",
                "2", "tutorial", "2020-01-01", "14:00", "2020-01-01", "15:00", "Room 202", "TUESDAY", "30", "false",
                "-1", "2", "INF1A", "-1"
        );// Exit course creation menu

        View mockView = new TextUserInterface();
        SharedContext context = new SharedContext(mockView);
        loginAsAdminStaff(context);
        AdminStaffController adminStaffController = new AdminStaffController(context, mockView, new MockAuthenticationService(), new MockEmailService());
        adminStaffController.manageCourses();

        loginAsStudent(context);
        StudentController studentController = new StudentController(context, mockView, new MockAuthenticationService(), new MockEmailService());
        startOutputCapture();
        studentController.manageTimetable();
        assertOutputContains("Course 'INF1A' has been added to your timetable");
    }

    // Test 2: Course code not in the system
    @Test
    void testAddCourseToTimetableInvalidCourseCodeExclamation() throws URISyntaxException, IOException, ParseException {
        setMockInput("0", "INF1A", "Introduction to Programming", "Intro to programming",
                "y", "Dr. John Smith", "john.smith@hindeburg.ac.uk", "Ms. Jane Doe", "jane.doe@hindeburg.ac.uk", "1", "1",
                "1", "lecture", "2020-01-01", "09:00", "2020-01-01", "10:00", "Room 101", "MONDAY", "true", "true",
                "2", "tutorial", "2020-01-01", "14:00", "2020-01-01", "15:00", "Room 202", "TUESDAY", "30", "false",
                "-1", "2", "INF1B", "-1"
        );// Exit course creation menu

        View mockView = new TextUserInterface();
        SharedContext context = new SharedContext(mockView);
        loginAsAdminStaff(context);
        AdminStaffController adminStaffController = new AdminStaffController(context, mockView, new MockAuthenticationService(), new MockEmailService());
        adminStaffController.manageCourses();

        loginAsStudent(context);
        StudentController studentController = new StudentController(context, mockView, new MockAuthenticationService(), new MockEmailService());
        startOutputCapture();
        studentController.manageTimetable();
        assertOutputContains("Course does not exist in the system");
    }

    // Test 10: Invalid course code with space
    @Test
    void testAddCourseToTimetableInvalidCourseCodeSpace() throws URISyntaxException, IOException, ParseException {
        setMockInput("0", "INF1A", "Introduction to Programming", "Intro to programming",
                "y", "Dr. John Smith", "john.smith@hindeburg.ac.uk", "Ms. Jane Doe", "jane.doe@hindeburg.ac.uk", "1", "1",
                "1", "lecture", "2020-01-01", "09:00", "2020-01-01", "10:00", "Room 101", "MONDAY", "true", "true",
                "2", "tutorial", "2020-01-01", "14:00", "2020-01-01", "15:00", "Room 202", "TUESDAY", "30", "false",
                "-1", "2", "INF 1A", "-1"
        );// Exit course creation menu

        View mockView = new TextUserInterface();
        SharedContext context = new SharedContext(mockView);
        loginAsAdminStaff(context);
        AdminStaffController adminStaffController = new AdminStaffController(context, mockView, new MockAuthenticationService(), new MockEmailService());
        adminStaffController.manageCourses();

        loginAsStudent(context);
        StudentController studentController = new StudentController(context, mockView, new MockAuthenticationService(), new MockEmailService());
        startOutputCapture();
        studentController.manageTimetable();
        assertOutputContains("Course does not exist in the system");
    }

    // Test 11: Empty course code
    @Test
    void testAddCourseToTimetableEmptyCourseCode() throws URISyntaxException, IOException, ParseException {
        setMockInput("0", "INF1A", "Introduction to Programming", "Intro to programming",
                "y", "Dr. John Smith", "john.smith@hindeburg.ac.uk", "Ms. Jane Doe", "jane.doe@hindeburg.ac.uk", "1", "1",
                "1", "lecture", "2020-01-01", "09:00", "2020-01-01", "10:00", "Room 101", "MONDAY", "true", "fasle",
                "-1", "2", "", "-1"
        );// Exit course creation menu

        View mockView = new TextUserInterface();
        SharedContext context = new SharedContext(mockView);
        loginAsAdminStaff(context);
        AdminStaffController adminStaffController = new AdminStaffController(context, mockView, new MockAuthenticationService(), new MockEmailService());
        adminStaffController.manageCourses();

        loginAsStudent(context);
        StudentController studentController = new StudentController(context, mockView, new MockAuthenticationService(), new MockEmailService());
        startOutputCapture();
        studentController.manageTimetable();
        assertOutputContains("Course code cannot be empty");
    }

    // Test 13: Non-existent course code
    @Test
    void testAddCourseToTimetableNonExistentCourse() throws URISyntaxException, IOException, ParseException {
        setMockInput("0", "INF1A", "Introduction to Programming", "Intro to programming",
                "y", "Dr. John Smith", "john.smith@hindeburg.ac.uk", "Ms. Jane Doe", "jane.doe@hindeburg.ac.uk", "1", "1",
                "1", "lecture", "2020-01-01", "09:00", "2020-01-01", "10:00", "Room 101", "MONDAY", "true", "fasle",
                "-1", "2", "CS001", "-1"
        );// Exit course creation menu

        View mockView = new TextUserInterface();
        SharedContext context = new SharedContext(mockView);
        loginAsAdminStaff(context);
        AdminStaffController adminStaffController = new AdminStaffController(context, mockView, new MockAuthenticationService(), new MockEmailService());
        adminStaffController.manageCourses();

        loginAsStudent(context);
        StudentController studentController = new StudentController(context, mockView, new MockAuthenticationService(), new MockEmailService());
        startOutputCapture();
        studentController.manageTimetable();
        assertOutputContains("Course does not exist in the system");
    }

    // Test 14: Activity clash (both unrecorded lectures)
    @Test
    void testAddCourseToTimetableBothUnrecLectureClash() throws URISyntaxException, IOException, ParseException {
        setMockInput("0", "INF1A", "Introduction to Programming", "Intro to programming",
                "y", "Dr. John Smith", "john.smith@hindeburg.ac.uk", "Ms. Jane Doe", "jane.doe@hindeburg.ac.uk", "1", "1",
                "1", "lecture", "2020-01-01", "09:00", "2020-01-01", "10:00", "Room 101", "MONDAY", "false", "false",
                "0", "MATH101", "Calculus I", "Calculus fundamentals",
                "y", "Dr. Alice Brown", "alice.brown@university.edu", "Mr. Bob White", "bob.white@university.edu", "0", "0",
                "1", "lecture", "2020-01-01", "09:00", "2020-01-01", "10:00", "Room 102", "MONDAY", "false", "false",
                "-1", "2", "INF1A", "2", "MATH101", "-1");
        View mockView = new TextUserInterface();
        SharedContext context = new SharedContext(mockView);
        loginAsAdminStaff(context);
        AdminStaffController adminStaffController = new AdminStaffController(context, mockView, new MockAuthenticationService(), new MockEmailService());
        adminStaffController.manageCourses();

        loginAsStudent(context);
        StudentController studentController = new StudentController(context, mockView, new MockAuthenticationService(), new MockEmailService());
        startOutputCapture();
        studentController.manageTimetable();
        assertOutputContains("You have at least one clash with an unrecorded lecture. The course cannot be added to your timetable");
    }

    // Test 15: Activity clash (unrecorded then recorded lecture)
    @Test
    void testAddCourseToTimetableUnrecThenRecLectureClash() throws URISyntaxException, IOException, ParseException {
        setMockInput("0", "INF1A", "Introduction to Programming", "Intro to programming",
                "y", "Dr. John Smith", "john.smith@hindeburg.ac.uk", "Ms. Jane Doe", "jane.doe@hindeburg.ac.uk", "1", "1",
                "1", "lecture", "2020-01-01", "09:00", "2020-01-01", "10:00", "Room 101", "MONDAY", "false", "false",
                "0", "MATH101", "Calculus I", "Calculus fundamentals",
                "y", "Dr. Alice Brown", "alice.brown@university.edu", "Mr. Bob White", "bob.white@university.edu", "0", "0",
                "1", "lecture", "2020-01-01", "09:00", "2020-01-01", "10:00", "Room 102", "MONDAY", "true", "false",
                "-1", "2", "INF1A", "2", "MATH101", "-1");
        View mockView = new TextUserInterface();
        SharedContext context = new SharedContext(mockView);
        loginAsAdminStaff(context);
        AdminStaffController adminStaffController = new AdminStaffController(context, mockView, new MockAuthenticationService(), new MockEmailService());
        adminStaffController.manageCourses();

        loginAsStudent(context);
        StudentController studentController = new StudentController(context, mockView, new MockAuthenticationService(), new MockEmailService());
        startOutputCapture();
        studentController.manageTimetable();
        assertOutputContains("You have at least one clash with an unrecorded lecture. The course cannot be added to your timetable");
    }

    // Test 16: Activity clash (recorded then unrecorded lecture)
    @Test
    void testAddCourseToTimetableRecThenUnrecLectureClash() throws URISyntaxException, IOException, ParseException {
        setMockInput("0", "INF1A", "Introduction to Programming", "Intro to programming",
                "y", "Dr. John Smith", "john.smith@hindeburg.ac.uk", "Ms. Jane Doe", "jane.doe@hindeburg.ac.uk", "1", "1",
                "1", "lecture", "2020-01-01", "09:00", "2020-01-01", "10:00", "Room 101", "MONDAY", "true", "false",
                "0", "MATH101", "Calculus I", "Calculus fundamentals",
                "y", "Dr. Alice Brown", "alice.brown@university.edu", "Mr. Bob White", "bob.white@university.edu", "0", "0",
                "1", "lecture", "2020-01-01", "09:00", "2020-01-01", "10:00", "Room 102", "MONDAY", "false", "false",
                "-1", "2", "INF1A", "2", "MATH101", "-1");
        View mockView = new TextUserInterface();
        SharedContext context = new SharedContext(mockView);
        loginAsAdminStaff(context);
        AdminStaffController adminStaffController = new AdminStaffController(context, mockView, new MockAuthenticationService(), new MockEmailService());
        adminStaffController.manageCourses();

        loginAsStudent(context);
        StudentController studentController = new StudentController(context, mockView, new MockAuthenticationService(), new MockEmailService());
        startOutputCapture();
        studentController.manageTimetable();
        assertOutputContains("You have at least one clash with an unrecorded lecture. The course cannot be added to your timetable");
    }

    // Test 17: Activity clash (tutorial and lab)
    @Test
    void testAddCourseToTimetableActivityClash() throws URISyntaxException, IOException, ParseException {
        setMockInput("0", "INF1A", "Introduction to Programming", "Intro to programming",
                "y", "Dr. John Smith", "john.smith@hindeburg.ac.uk", "Ms. Jane Doe", "jane.doe@hindeburg.ac.uk", "1", "1",
                "1", "tutorial", "2020-01-01", "09:00", "2020-01-01", "10:00", "Room 101", "MONDAY", "30", "false",
                "0", "MATH101", "Calculus I", "Calculus fundamentals",
                "y", "Dr. Alice Brown", "alice.brown@university.edu", "Mr. Bob White", "bob.white@university.edu", "0", "0",
                "1", "lab", "2020-01-01", "09:00", "2020-01-01", "10:00", "Room 102", "MONDAY", "20", "false",
                "-1", "2", "INF1A", "2", "MATH101", "-1");
        View mockView = new TextUserInterface();
        SharedContext context = new SharedContext(mockView);
        loginAsAdminStaff(context);
        AdminStaffController adminStaffController = new AdminStaffController(context, mockView, new MockAuthenticationService(), new MockEmailService());
        adminStaffController.manageCourses();

        loginAsStudent(context);
        StudentController studentController = new StudentController(context, mockView, new MockAuthenticationService(), new MockEmailService());
        startOutputCapture();
        studentController.manageTimetable();
        assertOutputContains("You have at least one clash with another activity");
    }

    // Test 18: Empty timetable
    @Test
    void testAddCourseToTimetableEmptyTimetable() throws URISyntaxException, IOException, ParseException {
        setMockInput("0", "INF1A", "Introduction to Programming", "Intro to programming",
                "y", "Dr. John Smith", "john.smith@hindeburg.ac.uk", "Ms. Jane Doe", "jane.doe@hindeburg.ac.uk", "1", "1",
                "1", "lecture", "2020-01-01", "09:00", "2020-01-01", "10:00", "Room 101", "MONDAY", "true", "false",
                "-1", "2", "INF1A", "-1");
        View mockView = new TextUserInterface();
        SharedContext context = new SharedContext(mockView);
        loginAsAdminStaff(context);
        AdminStaffController adminStaffController = new AdminStaffController(context, mockView, new MockAuthenticationService(), new MockEmailService());
        adminStaffController.manageCourses();

        loginAsStudent(context);
        StudentController studentController = new StudentController(context, mockView, new MockAuthenticationService(), new MockEmailService());
        startOutputCapture();
        studentController.manageTimetable();
        assertOutputContains("Course 'INF1A' has been added to your timetable");
    }

    // Test 19: Duplicate course in timetable
    @Test
    void testAddCourseToTimetableDuplicate() throws URISyntaxException, IOException, ParseException {
        setMockInput("0", "INF1A", "Introduction to Programming", "Intro to programming",
                "y", "Dr. John Smith", "john.smith@hindeburg.ac.uk", "Ms. Jane Doe", "jane.doe@hindeburg.ac.uk", "1", "1",
                "1", "lecture", "2020-01-01", "09:00", "2020-01-01", "10:00", "Room 101", "MONDAY", "true", "false",
                "-1", "2", "INF1A", "2", "INF1A", "-1");
        View mockView = new TextUserInterface();
        SharedContext context = new SharedContext(mockView);
        loginAsAdminStaff(context);
        AdminStaffController adminStaffController = new AdminStaffController(context, mockView, new MockAuthenticationService(), new MockEmailService());
        adminStaffController.manageCourses();

        loginAsStudent(context);
        StudentController studentController = new StudentController(context, mockView, new MockAuthenticationService(), new MockEmailService());
        startOutputCapture();
        studentController.manageTimetable();
        assertOutputContains("Course 'INF1A' already exists in your timetable");
    }

}