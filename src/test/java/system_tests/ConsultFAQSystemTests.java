package system_tests;

import controller.AdminStaffController;
import controller.InquirerController;
import controller.StudentController;
import model.FAQItem;
import model.FAQSection;
import model.SharedContext;
import external.MockAuthenticationService;
import external.MockEmailService;
import view.TextUserInterface;
import view.View;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import java.io.IOException;
import java.net.URISyntaxException;

import org.json.simple.parser.ParseException;

public class ConsultFAQSystemTests extends TUITest {

    // Test 1: View FAQ with one section and exit immediately
    @Test
    public void testConsultFAQWithOneSectionExitImmediately() throws URISyntaxException, IOException, ParseException {
        setMockInput("-2", "Main topic", "Main question", "Main answer", "N",
                "-1", "n", "0", "-1", "-1");

        View mockView = new TextUserInterface();
        SharedContext context = new SharedContext(mockView);
        loginAsAdminStaff(context);
        AdminStaffController adminStaffController = new AdminStaffController(context, mockView, new MockAuthenticationService(), new MockEmailService());
        adminStaffController.manageFAQ();

        loginAsStudent(context);
        InquirerController inquirerController = new InquirerController(context, mockView, new MockAuthenticationService(), new MockEmailService());
        startOutputCapture();
        inquirerController.consultFAQ();
        assertOutputContains("Return to 'FAQ'");
        assertOutputContains("Main topic");
        assertOutputContains("Main question");
        assertOutputContains("Main answer");
        assertOutputContains("Return to main menu");
    }

    // Test 2: Navigate to subsection and back
    @Test
    public void testConsultFAQNavigateToSubsectionAndBack() throws URISyntaxException, IOException, ParseException {
        setMockInput("-2", "Main topic", "Main question", "Main answer", "N",
                "0", "-2", "Y", "Subtopic", "Sub question", "Sub answer", "N", "-1", "-1", "n", "0", "0", "-1", "-1", "-1");

        View mockView = new TextUserInterface();
        SharedContext context = new SharedContext(mockView);
        loginAsAdminStaff(context);
        AdminStaffController adminStaffController = new AdminStaffController(context, mockView, new MockAuthenticationService(), new MockEmailService());
        adminStaffController.manageFAQ();

        loginAsStudent(context);
        InquirerController inquirerController = new InquirerController(context, mockView, new MockAuthenticationService(), new MockEmailService());
        startOutputCapture();
        inquirerController.consultFAQ();
        assertOutputContains("Return to 'FAQ'");
        assertOutputContains("Return to 'Main topic'");
        assertOutputContains("Return to main menu");
        assertOutputContains("Subsections:");
        assertOutputContains("[0] Subtopic");
        assertOutputContains("Sub question");
        assertOutputContains("Sub answer");
        assertOutputContains("[-1] Return to 'Main topic'");
        assertOutputContains("Main question");
        assertOutputContains("Main answer");
    }

    // Test 3: Search FAQ by course code with matching items
    @Test
    public void testConsultFAQWithCourseCodeSearchMatch() throws URISyntaxException, IOException, ParseException {

        setMockInput("0", "INF1A", "Introduction to Programming", "Intro to programming",
                "y", "Dr. John Smith", "john.smith@hindeburg.ac.uk", "Ms. Jane Doe", "jane.doe@hindeburg.ac.uk", "1", "1",
                "1", "lecture", "2020-01-01", "09:00", "2020-01-01", "10:00", "Room 101", "MONDAY", "true", "fasle",
                "-1", "-2", "Main topic", "Main question", "Main answer", "Y", "INF1A",
                "0", "-2", "Y", "Subtopic", "Sub question", "Sub answer", "Y", "INF1A", "-1", "-1", "y", "INF1A","0", "0", "-1", "-1", "-1");

        View mockView = new TextUserInterface();
        SharedContext context = new SharedContext(mockView);
        loginAsAdminStaff(context);
        AdminStaffController adminStaffController = new AdminStaffController(context, mockView, new MockAuthenticationService(), new MockEmailService());
        adminStaffController.manageCourses();
        AdminStaffController adminStaffController2 = new AdminStaffController(context, mockView, new MockAuthenticationService(), new MockEmailService());
        adminStaffController2.manageFAQ();

        loginAsStudent(context);
        InquirerController inquirerController = new InquirerController(context, mockView, new MockAuthenticationService(), new MockEmailService());
        startOutputCapture();
        inquirerController.consultFAQ();
        assertOutputContains("Frequently Asked Questions");
        assertOutputContains("[0] Main topic");
        assertOutputContains("Main topic");
        assertOutputContains("Main question");
        assertOutputContains("> Main answer");
        assertOutputContains("Subsections:");
        assertOutputContains("[0] Subtopic");
        assertOutputContains("[-1] Return to 'FAQ'");
        assertOutputContains("Subtopic");
        assertOutputContains("Sub question");
        assertOutputContains("> Sub answer");
        assertOutputContains("Parent topic: Main topic");
        assertOutputContains("[-1] Return to 'Main topic'");
    }

    // Test 4: Search FAQ by course code which is not in the system
    @Test
    public void testConsultFAQWithCourseCodeSearchNoMatch() throws URISyntaxException, IOException, ParseException {
        setMockInput("-2", "Main topic", "Main question", "Main answer", "Y", "INF1A",
                "0", "-2", "Y", "Subtopic", "Sub question", "Sub answer", "Y", "INF1A", "-1", "-1", "y", "INF1A","0", "0", "-1", "-1", "-1");

        View mockView = new TextUserInterface();
        SharedContext context = new SharedContext(mockView);
        loginAsAdminStaff(context);
        AdminStaffController adminStaffController = new AdminStaffController(context, mockView, new MockAuthenticationService(), new MockEmailService());
        adminStaffController.manageFAQ();

        loginAsStudent(context);
        InquirerController inquirerController = new InquirerController(context, mockView, new MockAuthenticationService(), new MockEmailService());
        startOutputCapture();
        inquirerController.consultFAQ();
        assertOutputContains("The course code must correspond to a course in the system.");
    }

    // Test 5: View FAQ when FAQ is empty
    @Test
    public void testConsultFAQEmptyFAQ() throws URISyntaxException, IOException, ParseException {
        setMockInput("n", "-1");

        View mockView = new TextUserInterface();
        SharedContext context = new SharedContext(mockView);

        loginAsStudent(context);
        InquirerController inquirerController = new InquirerController(context, mockView, new MockAuthenticationService(), new MockEmailService());
        startOutputCapture();
        inquirerController.consultFAQ();
        assertOutputContains("Frequently Asked Questions");
        assertOutputContains("Return to main menu");
    }

    // Test 6: Navigate deep hierarchy (multiple levels)
    @Test
    public void testConsultFAQDeepHierarchy() throws URISyntaxException, IOException, ParseException {
        setMockInput("-2", "Main topic", "Main question", "Main answer", "N",
                "0", "-2", "Y", "Subtopic", "Sub question", "Sub answer", "N", "0", "-2", "Y", "SubSubTopic", "Sub Sub question", "Sub Sub answer", "N", "-1","-1", "-1", "n", "0", "0", "0","-1", "-1", "-1", "-1");

        View mockView = new TextUserInterface();
        SharedContext context = new SharedContext(mockView);
        loginAsAdminStaff(context);
        AdminStaffController adminStaffController = new AdminStaffController(context, mockView, new MockAuthenticationService(), new MockEmailService());
        adminStaffController.manageFAQ();

        loginAsStudent(context);
        InquirerController inquirerController = new InquirerController(context, mockView, new MockAuthenticationService(), new MockEmailService());
        startOutputCapture();
        inquirerController.consultFAQ();
        assertOutputContains("Frequently Asked Questions");
        assertOutputContains("[0] Main topic");
        assertOutputContains("Main topic");
        assertOutputContains("Main question");
        assertOutputContains("> Main answer");
        assertOutputContains("Subsections:");
        assertOutputContains("[0] Subtopic");
        assertOutputContains("[-1] Return to 'FAQ'");
        assertOutputContains("Subtopic");
        assertOutputContains("Sub question");
        assertOutputContains("> Sub answer");
        assertOutputContains("Parent topic: Main topic");
        assertOutputContains("Subsections:");
        assertOutputContains("[0] SubSubTopic");
        assertOutputContains("[-1] Return to 'Subtopic'");
        assertOutputContains("SubSubTopic");
        assertOutputContains("Sub Sub question");
        assertOutputContains("> Sub Sub answer");
        assertOutputContains("Parent topic: Subtopic");
        assertOutputContains("[-1] Return to 'Subtopic'");
    }

    // Test 10: Search FAQ by course code with empty input
    @Test
    public void testConsultFAQWithCourseCodeSearchEmptyInput() throws URISyntaxException, IOException, ParseException {
        setMockInput("y", "");

        View mockView = new TextUserInterface();
        SharedContext context = new SharedContext(mockView);

        loginAsStudent(context);
        InquirerController inquirerController = new InquirerController(context, mockView, new MockAuthenticationService(), new MockEmailService());
        startOutputCapture();
        inquirerController.consultFAQ();

        assertOutputContains("Course code cannot be empty.");
    }

    // Test 11: Navigate FAQ with invalid option (non-numeric)
    @Test
    public void testConsultFAQInvalidOptionNonNumeric() throws URISyntaxException, IOException, ParseException {
        setMockInput("-2", "Main topic", "Main question", "Main answer", "N",
                "-1", "n", "xyz");

        View mockView = new TextUserInterface();
        SharedContext context = new SharedContext(mockView);
        loginAsAdminStaff(context);
        AdminStaffController adminStaffController = new AdminStaffController(context, mockView, new MockAuthenticationService(), new MockEmailService());
        adminStaffController.manageFAQ();

        loginAsStudent(context);
        InquirerController inquirerController = new InquirerController(context, mockView, new MockAuthenticationService(), new MockEmailService());
        startOutputCapture();
        inquirerController.consultFAQ();

        assertOutputContains("Invalid option: xyz");
    }

    // Test 12: Navigate FAQ with invalid option (out of bounds)
    @Test
    public void testConsultFAQInvalidOptionOutOfBounds() throws Exception {
        setMockInput("-2", "Main topic", "Main question", "Main answer", "N",
                "-1", "n", "1");

        View mockView = new TextUserInterface();
        SharedContext context = new SharedContext(mockView);
        loginAsAdminStaff(context);
        AdminStaffController adminStaffController = new AdminStaffController(context, mockView, new MockAuthenticationService(), new MockEmailService());
        adminStaffController.manageFAQ();

        loginAsStudent(context);
        InquirerController inquirerController = new InquirerController(context, mockView, new MockAuthenticationService(), new MockEmailService());
        startOutputCapture();
        inquirerController.consultFAQ();

        assertOutputContains("Invalid option: 1");
    }

    // Test 13: View FAQ with multiple items in one section
    @Test
    public void testConsultFAQMultipleItemsInSection() throws Exception {
        setMockInput("-2", "Main topic", "Main question", "Main answer", "N",
                "0", "-2" ,"n", "Main question 2", "Answer question 2", "N", "-1", "-1", "n", "0", "-1", "-1");

        View mockView = new TextUserInterface();
        SharedContext context = new SharedContext(mockView);
        loginAsAdminStaff(context);
        AdminStaffController adminStaffController = new AdminStaffController(context, mockView, new MockAuthenticationService(), new MockEmailService());
        adminStaffController.manageFAQ();

        loginAsStudent(context);
        InquirerController inquirerController = new InquirerController(context, mockView, new MockAuthenticationService(), new MockEmailService());
        startOutputCapture();
        inquirerController.consultFAQ();

        assertOutputContains("Main topic");
        assertOutputContains("Main question");
        assertOutputContains("> Main answer");
        assertOutputContains("Main question 2");
        assertOutputContains("> Answer question 2");
        assertOutputContains("[-1] Return to 'FAQ'");
        assertOutputContains("[-1] Return to main menu");
    }
}