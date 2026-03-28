package system_tests;

import controller.AdminStaffController;
import external.MockAuthenticationService;
import external.MockEmailService;
import model.Course;
import model.CourseManager;
import model.SharedContext;
import org.json.simple.parser.ParseException;
import org.junit.jupiter.api.Test;
import view.TextUserInterface;
import view.View;

import java.io.IOException;
import java.lang.reflect.Field;
import java.net.URISyntaxException;
import java.util.HashMap;

import static org.junit.jupiter.api.Assertions.*;

public class AddFaqQaSystemTests extends TUITest {

    // Test 1: Successfully add FAQ item to root with no tag (regular case)
    @Test
    public void testAddFaqQARootNoTag() throws URISyntaxException, IOException, ParseException {
        View mockView = new TextUserInterface();
        SharedContext context = new SharedContext(mockView);
        loginAsAdminStaff(context);

        setMockInput("-2", "Test topic", "Question", "Answer", "N", "-1");
        AdminStaffController adminStaffController = new AdminStaffController(context, new TextUserInterface(),
                new MockAuthenticationService(), new MockEmailService());

        startOutputCapture();
        adminStaffController.manageFAQ();

        assertOutputContains("The new FAQ item was added.");
        assertEquals("Test topic", context.getFAQ().getSections().get(0).getTopic());
    }


    // Test 2: Successfully add FAQ item to root with valid tag
    @Test
    public void testAddFaqQARootTagCorrectCourse() throws NoSuchFieldException, IllegalAccessException, URISyntaxException, IOException, ParseException {
        setMockInput("0", "INF1A", "Introduction to Programming", "Intro to programming",
                "y", "Dr. John Smith", "john.smith@hindeburg.ac.uk", "Ms. Jane Doe", "jane.doe@hindeburg.ac.uk", "1", "1",
                "1", "lecture", "2020-01-01", "09:00", "2020-01-01", "10:00", "Room 101", "MONDAY", "true", "fasle",
                "-1", "-2", "Test topic", "Question", "Answer", "Y", "INF1A", "-1");
        View mockView = new TextUserInterface();
        SharedContext context = new SharedContext(mockView);
        loginAsAdminStaff(context);
        AdminStaffController adminStaffController = new AdminStaffController(context, mockView, new MockAuthenticationService(), new MockEmailService());
        adminStaffController.manageCourses();

        AdminStaffController adminStaffController2 = new AdminStaffController(context, mockView, new MockAuthenticationService(), new MockEmailService());
        startOutputCapture();
        adminStaffController2.manageFAQ();
        assertOutputContains("The new FAQ item was added");
    }

    // Test 3: Successfully add FAQ item to subsection
    @Test
    public void testAddFaqQASubsection() throws URISyntaxException, IOException, ParseException {
        View mockView = new TextUserInterface();
        SharedContext context = new SharedContext(mockView);
        loginAsAdminStaff(context);

        setMockInput("-2", "Main topic", "Main question", "Main answer", "N",
                "0", "-2", "Y", "Subtopic", "Sub question", "Sub answer", "N", "-1", "-1");
        AdminStaffController adminStaffController = new AdminStaffController(context, new TextUserInterface(),
                new MockAuthenticationService(), new MockEmailService());

        startOutputCapture();
        adminStaffController.manageFAQ();

        assertOutputContains("The new FAQ item was added.");
        assertEquals("Subtopic", context.getFAQ().getSections().get(0).getSubsections().get(0).getTopic());
        assertEquals("Sub question", context.getFAQ().getSections().get(0).getSubsections().get(0).getItems().get(0).getQuestion());
    }

    // Test 4: Add FAQ item when FAQ is empty (first addition)
    @Test
    public void testAddFaqQARootEmptyFAQ() throws URISyntaxException, IOException, ParseException {
        View mockView = new TextUserInterface();
        SharedContext context = new SharedContext(mockView);
        loginAsAdminStaff(context);

        setMockInput("-2", "First topic", "First question", "First answer", "N", "-1");
        AdminStaffController adminStaffController = new AdminStaffController(context, new TextUserInterface(),
                new MockAuthenticationService(), new MockEmailService());

        startOutputCapture();
        adminStaffController.manageFAQ();

        assertOutputContains("The new FAQ item was added.");
        assertEquals("First topic", context.getFAQ().getSections().get(0).getTopic());
    }

    // Test 5: Add FAQ item to deep subsection (multiple levels)
    @Test
    public void testAddFaqQADeepSubsection() throws URISyntaxException, IOException, ParseException {
        View mockView = new TextUserInterface();
        SharedContext context = new SharedContext(mockView);
        loginAsAdminStaff(context);

        setMockInput("-2", "Level 1", "L1 question", "L1 answer", "N",
                "0", "-2", "Y", "Level 2", "L2 question", "L2 answer", "N",
                "0", "-2", "Y", "Level 3", "L3 question", "L3 answer", "N", "-1", "-1", "-1");
        AdminStaffController adminStaffController = new AdminStaffController(context, new TextUserInterface(),
                new MockAuthenticationService(), new MockEmailService());

        startOutputCapture();
        adminStaffController.manageFAQ();

        assertOutputContains("The new FAQ item was added.");
        assertEquals("Level 3", context.getFAQ().getSections().get(0)
                .getSubsections().get(0).getSubsections().get(0).getTopic());
        assertEquals("L3 question", context.getFAQ().getSections().get(0)
                .getSubsections().get(0).getSubsections().get(0).getItems().get(0).getQuestion());
    }

    // Test 6: Add FAQ item with long question and answer
    @Test
    public void testAddFaqQALongQuestionAnswer() throws URISyntaxException, IOException, ParseException {
        String longString = "A".repeat(1000);
        View mockView = new TextUserInterface();
        SharedContext context = new SharedContext(mockView);
        loginAsAdminStaff(context);

        setMockInput("-2", "Test topic", longString, longString, "N", "-1");
        AdminStaffController adminStaffController = new AdminStaffController(context, new TextUserInterface(),
                new MockAuthenticationService(), new MockEmailService());

        startOutputCapture();
        adminStaffController.manageFAQ();

        assertOutputContains("The new FAQ item was added.");
        assertEquals(longString, context.getFAQ().getSections().get(0).getItems().get(0).getQuestion());
        assertEquals(longString, context.getFAQ().getSections().get(0).getItems().get(0).getAnswer());
    }

    // Test 7: Add FAQ item with empty question
    @Test
    public void testAddFaqQARootNoQuestion() throws URISyntaxException, IOException, ParseException {
        View mockView = new TextUserInterface();
        SharedContext context = new SharedContext(mockView);
        loginAsAdminStaff(context);

        setMockInput("-2", "Test topic", "", "Answer", "-1");
        AdminStaffController adminStaffController = new AdminStaffController(context, new TextUserInterface(),
                new MockAuthenticationService(), new MockEmailService());

        startOutputCapture();
        adminStaffController.manageFAQ();

        assertOutputContains("The question cannot be empty");
        assertEquals("Test topic", context.getFAQ().getSections().get(0).getTopic());
    }

    // Test 8: Add FAQ item with empty answer
    @Test
    public void testAddFaqQARootNoAnswer() throws URISyntaxException, IOException, ParseException {
        View mockView = new TextUserInterface();
        SharedContext context = new SharedContext(mockView);
        loginAsAdminStaff(context);

        setMockInput("-2", "Test topic", "Question", "", "-1");
        AdminStaffController adminStaffController = new AdminStaffController(context, new TextUserInterface(),
                new MockAuthenticationService(), new MockEmailService());

        startOutputCapture();
        adminStaffController.manageFAQ();

        assertOutputContains("The answer cannot be empty");
        assertEquals("Test topic", context.getFAQ().getSections().get(0).getTopic());
    }

    // Test 9: Add FAQ item with empty topic
    @Test
    public void testAddFaqQARootNoTopic() throws URISyntaxException, IOException, ParseException {
        View mockView = new TextUserInterface();
        SharedContext context = new SharedContext(mockView);
        loginAsAdminStaff(context);

        setMockInput("-2", "", "Question", "Answer", "N", "-1");
        AdminStaffController adminStaffController = new AdminStaffController(context, new TextUserInterface(),
                new MockAuthenticationService(), new MockEmailService());

        startOutputCapture();
        adminStaffController.manageFAQ();

        assertOutputContains("The section topic cannot be empty");
        assertEquals(0, context.getFAQ().getSections().size());
    }

    // Test 10: Add FAQ item with tag but no course available
    @Test
    public void testAddFaqQARootTagNoCourse() throws URISyntaxException, IOException, ParseException {
        View mockView = new TextUserInterface();
        SharedContext context = new SharedContext(mockView);
        loginAsAdminStaff(context);

        setMockInput("-2", "Test topic", "Question", "Answer", "Y", "", "-1");
        AdminStaffController adminStaffController = new AdminStaffController(context, new TextUserInterface(),
                new MockAuthenticationService(), new MockEmailService());

        startOutputCapture();
        adminStaffController.manageFAQ();

        assertOutputContains("The tag must correspond to a course code");
        assertEquals("Test topic", context.getFAQ().getSections().get(0).getTopic());
    }
}