package system_tests;

import controller.AdminStaffController;
import controller.InquirerController;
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

import static org.junit.jupiter.api.Assertions.assertEquals;

public class ConsultMemberOfStaffSystemTests extends TUITest{

    @Test
    public void testConsultMemberOfStaffWithoutLogIn() throws URISyntaxException, IOException, ParseException {
        setMockInput("guest@gmail.com", "What is topic", "What is inquiry", " ", "-1");

        View mockView = new TextUserInterface();
        SharedContext context = new SharedContext(mockView);

        InquirerController inquirerController = new InquirerController(context, mockView, new MockAuthenticationService(), new MockEmailService());
        startOutputCapture();
        inquirerController.contactStaff();

        assertOutputContains("Your inquiry has been recorded. Someone will be in touch via email soon!");
    }

    @Test
    public void testConsultMemberOfStaffWithLogIn() throws URISyntaxException, IOException, ParseException {
        setMockInput("What is topic", "What is inquiry", " ", "-1");

        View mockView = new TextUserInterface();
        SharedContext context = new SharedContext(mockView);
        loginAsStudent(context);

        InquirerController inquirerController = new InquirerController(context, mockView, new MockAuthenticationService(), new MockEmailService());
        startOutputCapture();
        inquirerController.contactStaff();

        assertOutputContains("Your inquiry has been recorded. Someone will be in touch via email soon!");
    }

    @Test
    public void testWithoutLogInAndCourseCode() throws URISyntaxException, IOException, ParseException {
        setMockInput("0", "INF1A", "Introduction to Programming", "Intro to programming",
                "y", "Dr. John Smith", "john.smith@hindeburg.ac.uk", "Ms. Jane Doe", "jane.doe@hindeburg.ac.uk", "1", "1",
                "1", "lecture", "2020-01-01", "09:00", "2020-01-01", "10:00", "Room 101", "MONDAY", "true", "false",
                "-1", "guest@gmail.com", "What is topic", "What is inquiry","INF1A", "-1");

        View mockView = new TextUserInterface();
        SharedContext context = new SharedContext(mockView);
        loginAsAdminStaff(context);
        AdminStaffController adminStaffController = new AdminStaffController(context, mockView, new MockAuthenticationService(), new MockEmailService());
        adminStaffController.manageCourses();

        InquirerController inquirerController = new InquirerController(context, mockView, new MockAuthenticationService(), new MockEmailService());
        startOutputCapture();
        inquirerController.contactStaff();

        assertOutputContains("Your inquiry has been recorded. Someone will be in touch via email soon!");
    }

    @Test
    public void testWithLogInAndCourseCode() throws URISyntaxException, IOException, ParseException {
        setMockInput("0", "INF1A", "Introduction to Programming", "Intro to programming",
                "y", "Dr. John Smith", "john.smith@hindeburg.ac.uk", "Ms. Jane Doe", "jane.doe@hindeburg.ac.uk", "1", "1",
                "1", "lecture", "2020-01-01", "09:00", "2020-01-01", "10:00", "Room 101", "MONDAY", "true", "false",
                "-1", "What is topic", "What is inquiry","INF1A", "-1");

        View mockView = new TextUserInterface();
        SharedContext context = new SharedContext(mockView);
        loginAsAdminStaff(context);
        AdminStaffController adminStaffController = new AdminStaffController(context, mockView, new MockAuthenticationService(), new MockEmailService());
        adminStaffController.manageCourses();

        loginAsStudent(context);
        InquirerController inquirerController = new InquirerController(context, mockView, new MockAuthenticationService(), new MockEmailService());
        startOutputCapture();
        inquirerController.contactStaff();

        assertOutputContains("Your inquiry has been recorded. Someone will be in touch via email soon!");
    }

    @Test
    public void testWithoutLogInAndCourseCodeDirectToCO() throws URISyntaxException, IOException, ParseException {
        setMockInput("0", "INF1A", "Introduction to Programming", "Intro to programming",
                "y", "Dr. John Smith", "john.smith@hindeburg.ac.uk", "Ms. Jane Doe", "jane.doe@hindeburg.ac.uk", "1", "1",
                "1", "lecture", "2020-01-01", "09:00", "2020-01-01", "10:00", "Room 101", "MONDAY", "true", "false",
                "-1", "guest@gmail.com", "What is topic", "What is inquiry","0","INF1A", "-1");


        View mockView = new TextUserInterface();
        SharedContext context = new SharedContext(mockView);
        loginAsAdminStaff(context);
        AdminStaffController adminStaffController = new AdminStaffController(context, mockView, new MockAuthenticationService(), new MockEmailService());
        adminStaffController.manageCourses();

        InquirerController inquirerController = new InquirerController(context, mockView, new MockAuthenticationService(), new MockEmailService());
        startOutputCapture();
        inquirerController.contactStaff();

        assertOutputContains("Your inquiry has been recorded. Someone will be in touch via email soon!");
    }

    @Test
    public void testWithLogInAndCourseCodeDirectToCO() throws URISyntaxException, IOException, ParseException {
        setMockInput("0", "INF1A", "Introduction to Programming", "Intro to programming",
                "y", "Dr. John Smith", "john.smith@hindeburg.ac.uk", "Ms. Jane Doe", "jane.doe@hindeburg.ac.uk", "1", "1",
                "1", "lecture", "2020-01-01", "09:00", "2020-01-01", "10:00", "Room 101", "MONDAY", "true", "false",
                "-1", "What is topic", "What is inquiry", "INF1A", "-1");

        View mockView = new TextUserInterface();
        SharedContext context = new SharedContext(mockView);
        loginAsAdminStaff(context);
        AdminStaffController adminStaffController = new AdminStaffController(context, mockView, new MockAuthenticationService(), new MockEmailService());
        adminStaffController.manageCourses();

        loginAsStudent(context);
        InquirerController inquirerController = new InquirerController(context, mockView, new MockAuthenticationService(), new MockEmailService());
        startOutputCapture();
        inquirerController.contactStaff();

        assertOutputContains("Your inquiry has been recorded. Someone will be in touch via email soon!");
    }

    @Test
    public void testWithoutLogInWithCourseCodeAdminRespond() throws URISyntaxException, IOException, ParseException {
        setMockInput("0", "INF1A", "Introduction to Programming", "Intro to programming",
                "y", "Dr. John Smith", "john.smith@hindeburg.ac.uk", "Ms. Jane Doe", "jane.doe@hindeburg.ac.uk", "1", "1",
                "1", "lecture", "2020-01-01", "09:00", "2020-01-01", "10:00", "Room 101", "MONDAY", "true", "false",
                "-1", "guest@gmail.com", "What is topic", "What is inquiry","0","INF1A", "-1", "0", "1", "This is subject", "This is response", "-1");

        View mockView = new TextUserInterface();
        SharedContext context = new SharedContext(mockView);
        loginAsAdminStaff(context);
        AdminStaffController adminStaffController = new AdminStaffController(context, mockView, new MockAuthenticationService(), new MockEmailService());
        adminStaffController.manageCourses();

        InquirerController inquirerController = new InquirerController(context, mockView, new MockAuthenticationService(), new MockEmailService());
        startOutputCapture();
        inquirerController.contactStaff();

        loginAsAdminStaff(context);
        AdminStaffController adminStaffController1 = new AdminStaffController(context, mockView, new MockAuthenticationService(), new MockEmailService());
        adminStaffController1.manageInquiries();

        assertOutputContains("Your inquiry has been recorded. Someone will be in touch via email soon!");
    }

    @Test
    public void testWithoutLogInWithoutCourseCodeAdminRespond() throws URISyntaxException, IOException, ParseException {
        setMockInput("guest@gmail.com", "What is topic", "What is inquiry", " ", "-1", "0", "1", "This is subject", "This is response", "-1");

        View mockView = new TextUserInterface();
        SharedContext context = new SharedContext(mockView);

        InquirerController inquirerController = new InquirerController(context, mockView, new MockAuthenticationService(), new MockEmailService());
        startOutputCapture();
        inquirerController.contactStaff();

        loginAsAdminStaff(context);
        AdminStaffController adminStaffController = new AdminStaffController(context, mockView, new MockAuthenticationService(), new MockEmailService());
        adminStaffController.manageInquiries();

        assertOutputContains("Your inquiry has been recorded. Someone will be in touch via email soon!");
    }

//    public void testWithoutLogInWithoutCourseCodeAdminRedirect() throws URISyntaxException, IOException, ParseException {
//        setMockInput("guest@gmail.com", "What is topic", "What is inquiry"," ", "-1");
//    }
//    //public void testWithoutLogInWithCourseCodeAdminRedirect() throws URISyntaxException, IOException, ParseException {
//    //public void testWithLogInWithoutCourseCodeAdminRedirect() throws URISyntaxException, IOException, ParseException {
//    //public void testWithLogInWithCourseCodeAdminRedirect() throws URISyntaxException, IOException, ParseException {
    @Test
    public void testInvalidEmail() throws URISyntaxException, IOException, ParseException {
        // Simulate guest user providing invalid email format
        setMockInput("aaaaaa", "What is topic", "What is inquiry");
        
        View mockView = new TextUserInterface();
        SharedContext context = new SharedContext(mockView);

        InquirerController inquirerController = new InquirerController(context, mockView, 
                new external.MockAuthenticationService(), new external.MockEmailService());

        startOutputCapture();
        inquirerController.contactStaff();
        
        // Verify error message is shown
        assertOutputContains("Invalid email address! Please try again");
        assertEquals(0, context.inquiries.size()); // No inquiry should be created
    }
}
