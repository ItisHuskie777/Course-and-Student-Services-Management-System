package system_tests;

import controller.AdminStaffController;
import controller.MenuController;
import controller.StudentController;
import external.MockAuthenticationService;
import external.MockEmailService;
import model.Course;
import model.CourseManager;
import model.SharedContext;
import org.json.simple.parser.ParseException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import view.TextUserInterface;
import view.View;

import java.io.IOException;
import java.lang.reflect.Field;
import java.net.URISyntaxException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.DayOfWeek;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class ViewCoursesSystemTests extends TUITest {

    // Test 1: View all courses with no courses
    @Test
    void testViewAllWithNoCourse() throws NoSuchFieldException, IllegalAccessException, URISyntaxException, IOException, ParseException {
        setMockInput("0", "-1");

        View mockView = new TextUserInterface();
        SharedContext context = new SharedContext(mockView);

        loginAsStudent(context);
        StudentController studentController = new StudentController(context, mockView,
                new MockAuthenticationService(), new MockEmailService());

        startOutputCapture();
        studentController.manageTimetable();

        assertOutputContains("No courses available in the system.");
    }

    // Test 2: View all courses with one course
    @Test
    void testViewAllWithOneCourse() throws NoSuchFieldException, IllegalAccessException, URISyntaxException, IOException, ParseException {
        setMockInput("0", "INF1A", "Introduction to Programming", "Intro to programming",
                "y", "Dr. John Smith", "john.smith@hindeburg.ac.uk", "Ms. Jane Doe", "jane.doe@hindeburg.ac.uk", "1", "1",
                "1", "lecture", "2020-01-01", "09:00", "2020-01-01", "10:00", "Room 101", "MONDAY", "false", "false",
                "-1", "2", "INF1A", "0", "-1");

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

        assertOutputContains("INF1A : Introduction to Programming");
    }

    // Test 3: View all courses with multiple courses
    @Test
    void testViewAllWithMultipleCourses() throws NoSuchFieldException, IllegalAccessException, URISyntaxException, IOException, ParseException {
        setMockInput("0", "INF1A", "Introduction to Programming", "Intro to programming",
                "y", "Dr. John Smith", "john.smith@hindeburg.ac.uk", "Ms. Jane Doe", "jane.doe@hindeburg.ac.uk", "1", "1",
                "1", "lecture", "2020-01-01", "09:00", "2020-01-01", "10:00", "Room 101", "MONDAY", "false", "false",
                "0", "MATH101", "Calculus I", "Calculus fundamentals",
                "y", "Dr. Alice Brown", "alice.brown@university.edu", "Mr. Bob White", "bob.white@university.edu", "0", "0",
                "1", "lecture", "2020-01-01", "09:00", "2020-01-01", "10:00", "Room 102", "MONDAY", "false", "false",
                "-1", "2", "INF1A", "2", "MATH101", "0", "-1");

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

        assertOutputContains("INF1A : Introduction to Programming");
        assertOutputContains("MATH101 : Calculus I");
    }

    // Test 4: View specific course with one course fail to be added
    @Test
    void testViewAllWithOneCourseFailed() throws NoSuchFieldException, IllegalAccessException, URISyntaxException, IOException, ParseException {
        setMockInput("0", "INF1A", "Introduction to Programming", "Intro to programming",
                "y", "Dr. John Smith", "john.smith@hindeburg.ac.uk", "Ms. Jane Doe", "jane.doe@hindeburg.ac.uk", "1", "1",
                "1", "lecture", "2020-01-01", "09:00", "2020-01-01", "10:00", "Room 101", "MONDAY", "false", "false",
                "0", "<CS001", "Introduction to CS", "This course has fun content but hard courseworks",
                "y", "Osiemnascie Lat", "osiemnascielat@hindeburg.ac.uk", "Huskie", "huskie@hindeburg.ac.uk", "8", "0", "false",
                "-1", "2", "INF1A", "2", "MATH101", "0", "-1");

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

        assertOutputContains("INF1A : Introduction to Programming");
    }
}