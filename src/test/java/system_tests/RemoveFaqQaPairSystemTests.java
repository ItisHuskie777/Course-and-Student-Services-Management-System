package system_tests;

import controller.AdminStaffController;
import controller.InquirerController;
import model.FAQItem;
import model.FAQSection;
import model.SharedContext;
import org.json.simple.parser.ParseException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import view.TextUserInterface;
import view.View;
import external.MockAuthenticationService;
import external.MockEmailService;

import java.io.IOException;
import java.net.URISyntaxException;
import java.util.NoSuchElementException;

import static org.junit.jupiter.api.Assertions.*;

public class RemoveFaqQaPairSystemTests extends TUITest {

    @Test
    public void testRemoveFaqQAItemWithoutCourseTag() throws URISyntaxException, IOException, ParseException {
        // First add a FAQ section and an item to be removed later
        setMockInput("-2", "What is topic", "What is question", "What is answer", "n", "0", "-3", "0", "-1", "-1");

        View mockView = new TextUserInterface();
        SharedContext context = new SharedContext(mockView);
        loginAsAdminStaff(context);

        AdminStaffController adminStaffController = new AdminStaffController(context, mockView, new MockAuthenticationService(), new MockEmailService());
        startOutputCapture();
        adminStaffController.manageFAQ();

        // Verify the item was removed
        assertEquals(0, context.getFAQ().getSections().size()); // Section should be removed since it was empty
        assertOutputContains("Question removed successfully");
    }


    // Test 2: Navigate to subsection and back
    @Test
    public void testRemoveFaqQAItemWithCourseTag() throws URISyntaxException, IOException, ParseException {
        // First add a FAQ section and an item to be removed later
        setMockInput("0", "CS003", "Data Structures", "Learn about data structures",
                "y", "Dr. Alice Brown", "alice.brown@hindeburg.ac.uk", "Ms. Bob White", "bob.white@hindeburg.ac.uk",
                "1", "0", "1", "tutorial", "2020-01-01", "14:00", "2020-01-01", "15:00", "Room 202", "TUESDAY", "500",
                "false", "-1", "2", "-2", "What is CS003", "What is question of CS003", "What is answer OF CS003", "y", "CS003", "0", "-3", "0", "-1", "-1");

        View mockView = new TextUserInterface();
        SharedContext context = new SharedContext(mockView);
        loginAsAdminStaff(context);

        AdminStaffController adminStaffController = new AdminStaffController(context, mockView, new MockAuthenticationService(), new MockEmailService());
        adminStaffController.manageCourses();
        AdminStaffController adminStaffController1 = new AdminStaffController(context, mockView, new MockAuthenticationService(), new MockEmailService());
        startOutputCapture();
        adminStaffController1.manageFAQ();

        // Verify the item was removed
        assertEquals(0, context.getFAQ().getSections().size()); // Section should be removed since it was empty
        assertOutputContains("Question removed successfully");
    }

    @Test
    public void testRemoveCourseWith2Sections() throws URISyntaxException, IOException, ParseException {
        setMockInput("-2", "Main topic", "Main question", "Main answer", "n", "0", "-2", "y", "Sub topic", "Sub question", "Sub answer", "n", "0",
                "-2", "y", "Sub Sub topic", "Sub Sub question", "Sub Sub answer", "n", "-3", "0", "-1", "-1", "-1", "n", "0", "0" , "-1", "-1", "-1");
        View mockView = new TextUserInterface();
        SharedContext context = new SharedContext(mockView);
        loginAsAdminStaff(context);
        AdminStaffController adminStaffController = new AdminStaffController(context, mockView, new MockAuthenticationService(), new MockEmailService());
        adminStaffController.manageFAQ();
        InquirerController inquirerController = new InquirerController(context, mockView, new MockAuthenticationService(), new MockEmailService());
        startOutputCapture();
        inquirerController.consultFAQ();
        assertOutputContains("Frequently Asked Questions");
        assertOutputContains("[0] Main topic");
        assertOutputContains("[-1] Return to main menu");
        assertOutputContains("Main topic");
        assertOutputContains("Main question");
        assertOutputContains("> Main answer");
        assertOutputContains("Subsections:");
        assertOutputContains("[0] Sub Sub topic");
        assertOutputContains("[-1] Return to 'FAQ'");
        assertOutputContains("Sub Sub topic");
        assertOutputContains("Sub Sub question");
        assertOutputContains("> Sub Sub answer");
        assertOutputContains("Parent topic: Main topic");
        assertOutputContains("[-1] Return to 'Main topic'");
        assertEquals(1, context.getFAQ().getSections().size());

    }

    @Test
    public void testRemoveCourseWith3Sections() throws URISyntaxException, IOException, ParseException {
        setMockInput("-2", "Main topic", "Main question", "Main answer", "n", "0", "-2", "y", "Sub topic", "Sub question", "Sub answer", "n", "0",
                "-2", "y", "Sub Sub topic", "Sub Sub question", "Sub Sub answer", "n", "0", "-2", "n", "Sub Sub question 2", "Sub Sub answer 2", "n", "-2", "y",
                "Sub Sub Sub topic", "Sub Sub Sub question", "Sub Sub Sub answer", "n", "-3", "0", "-3", "1", "-1", "-1", "-1", "-1", "n", "0", "0", "0", "-1", "-1", "-1", "-1");
        View mockView = new TextUserInterface();
        SharedContext context = new SharedContext(mockView);
        loginAsAdminStaff(context);
        AdminStaffController adminStaffController = new AdminStaffController(context, mockView, new MockAuthenticationService(), new MockEmailService());
        adminStaffController.manageFAQ();
        InquirerController inquirerController = new InquirerController(context, mockView, new MockAuthenticationService(), new MockEmailService());
        startOutputCapture();
        inquirerController.consultFAQ();
        assertOutputContains("Frequently Asked Questions");
        assertOutputContains("[0] Main topic");
        assertOutputContains("[-1] Return to main menu");
        assertOutputContains("Main topic");
        assertOutputContains("Main question");
        assertOutputContains("> Main answer");
        assertOutputContains("Subsections:");
        assertOutputContains("[0] Sub topic");
        assertOutputContains("[-1] Return to 'FAQ'");
        assertOutputContains("Sub topic");
        assertOutputContains("Sub question");
        assertOutputContains("> Sub answer");
        assertOutputContains("Parent topic: Main topic");
        assertOutputContains("Subsections:");
        assertOutputContains("[0] Sub Sub Sub topic");
        assertOutputContains("[-1] Return to 'Main topic'");
        assertOutputContains("Sub Sub Sub topic");
        assertOutputContains("Sub Sub Sub question");
        assertOutputContains("> Sub Sub Sub answer");
        assertOutputContains("Parent topic: Sub topic");
        assertOutputContains("[-1] Return to 'Sub topic'");
        // assertOutputContains("[0] Sub Sub topic"); This is false! So meaning successfully remove the Sub topic section!
        // assertOutputContains("Sub Sub question 2"); This is false! So meaning successfully remove the Sub Sub question answer pairs!
        assertEquals(1, context.getFAQ().getSections().size());

    }

}