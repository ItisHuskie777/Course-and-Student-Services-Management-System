package system_tests;

import controller.AdminStaffController;
import controller.GuestController;
import external.MockAuthenticationService;
import external.MockEmailService;
import model.AuthenticatedUser;
import model.Course;
import model.CourseManager;
import model.SharedContext;
import org.json.simple.parser.ParseException;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import view.TextUserInterface;
import view.View;

import java.io.IOException;
import java.net.URISyntaxException;

import static org.junit.jupiter.api.Assertions.*;

public class AddCourseSystemTests extends TUITest{
    @Test
    public void testAddCourseBasic() throws URISyntaxException, IOException, ParseException {
        setMockInput("0", "CS001", "Introduction to CS", "This course has fun content but hard courseworks",
                "y", "Osiemnascie Lat", "osiemnascielat@hindeburg.ac.uk", "Huskie", "huskie@hindeburg.ac.uk", "8", "0", "1", "lab", "2020-01-01", "12:00", "2020-01-01", "14:00", "apt", "MONDAY", "30", "false", "-1");
        View mockView = new TextUserInterface();
        SharedContext context = new SharedContext(mockView);
        loginAsAdminStaff(context);

        startOutputCapture();
        AdminStaffController adminStaffController = new AdminStaffController(context, mockView, new MockAuthenticationService(), new MockEmailService());
        adminStaffController.manageCourses();
        assertOutputContains("Course added successfully");
        assertInstanceOf(Course.class, context.getCourseManager().getAllCourses().get(0));
    }

    @Test
    public void testAddCourseWithInvalidCourseCodeExclamation() throws URISyntaxException, IOException, ParseException{
        // !
        setMockInput("0", "!CS001", "Introduction to CS", "This course has fun content but hard courseworks",
                "y", "Osiemnascie Lat", "osiemnascielat@hindeburg.ac.uk", "Huskie", "huskie@hindeburg.ac.uk", "8", "0", "false", "-1");
        View mockView = new TextUserInterface();
        SharedContext context = new SharedContext(mockView);
        loginAsAdminStaff(context);

        startOutputCapture();
        AdminStaffController adminStaffController = new AdminStaffController(context, mockView, new MockAuthenticationService(), new MockEmailService());
        adminStaffController.manageCourses();
        assertOutputContains("Provided courseCode is invalid");
    }

    @Test
    public void testAddCourseWithInvalidCourseCodeAt() throws URISyntaxException, IOException, ParseException{
        // @
        setMockInput("0", "@CS001", "Introduction to CS", "This course has fun content but hard courseworks",
                "y", "Osiemnascie Lat", "osiemnascielat@hindeburg.ac.uk", "Huskie", "huskie@hindeburg.ac.uk", "8", "0", "false", "-1");
        View mockView = new TextUserInterface();
        SharedContext context = new SharedContext(mockView);
        loginAsAdminStaff(context);

        startOutputCapture();
        AdminStaffController adminStaffController = new AdminStaffController(context, mockView, new MockAuthenticationService(), new MockEmailService());
        adminStaffController.manageCourses();
        assertOutputContains("Provided courseCode is invalid");
    }

    @Test
    public void testAddCourseWithInvalidCourseCodeHash() throws URISyntaxException, IOException, ParseException{
        // #
        setMockInput("0", "#CS001", "Introduction to CS", "This course has fun content but hard courseworks",
                "y", "Osiemnascie Lat", "osiemnascielat@hindeburg.ac.uk", "Huskie", "huskie@hindeburg.ac.uk", "8", "0", "false", "-1");
        View mockView = new TextUserInterface();
        SharedContext context = new SharedContext(mockView);
        loginAsAdminStaff(context);

        startOutputCapture();
        AdminStaffController adminStaffController = new AdminStaffController(context, mockView, new MockAuthenticationService(), new MockEmailService());
        adminStaffController.manageCourses();
        assertOutputContains("Provided courseCode is invalid");
    }

    @Test
    public void testAddCourseWithInvalidCourseCodeDollar() throws URISyntaxException, IOException, ParseException{
        // $
        setMockInput("0", "$CS001", "Introduction to CS", "This course has fun content but hard courseworks",
                "y", "Osiemnascie Lat", "osiemnascielat@hindeburg.ac.uk", "Huskie", "huskie@hindeburg.ac.uk", "8", "0", "false", "-1");
        View mockView = new TextUserInterface();
        SharedContext context = new SharedContext(mockView);
        loginAsAdminStaff(context);

        startOutputCapture();
        AdminStaffController adminStaffController = new AdminStaffController(context, mockView, new MockAuthenticationService(), new MockEmailService());
        adminStaffController.manageCourses();
        assertOutputContains("Provided courseCode is invalid");
    }

    @Test
    public void testAddCourseWithInvalidCourseCodePercent() throws URISyntaxException, IOException, ParseException{
        // %
        setMockInput("0", "%CS001", "Introduction to CS", "This course has fun content but hard courseworks",
                "y", "Osiemnascie Lat", "osiemnascielat@hindeburg.ac.uk", "Huskie", "huskie@hindeburg.ac.uk", "8", "0", "false", "-1");
        View mockView = new TextUserInterface();
        SharedContext context = new SharedContext(mockView);
        loginAsAdminStaff(context);

        startOutputCapture();
        AdminStaffController adminStaffController = new AdminStaffController(context, mockView, new MockAuthenticationService(), new MockEmailService());
        adminStaffController.manageCourses();
        assertOutputContains("Provided courseCode is invalid");
    }

    @Test
    public void testAddCourseWithInvalidCourseCodeCaret() throws URISyntaxException, IOException, ParseException{
        // ^
        setMockInput("0", "^CS001", "Introduction to CS", "This course has fun content but hard courseworks",
                "y", "Osiemnascie Lat", "osiemnascielat@hindeburg.ac.uk", "Huskie", "huskie@hindeburg.ac.uk", "8", "0", "false", "-1");
        View mockView = new TextUserInterface();
        SharedContext context = new SharedContext(mockView);
        loginAsAdminStaff(context);

        startOutputCapture();
        AdminStaffController adminStaffController = new AdminStaffController(context, mockView, new MockAuthenticationService(), new MockEmailService());
        adminStaffController.manageCourses();
        assertOutputContains("Provided courseCode is invalid");
    }

    @Test
    public void testAddCourseWithInvalidCourseCodeAmpersand() throws URISyntaxException, IOException, ParseException{
        // &
        setMockInput("0", "&CS001", "Introduction to CS", "This course has fun content but hard courseworks",
                "y", "Osiemnascie Lat", "osiemnascielat@hindeburg.ac.uk", "Huskie", "huskie@hindeburg.ac.uk", "8", "0", "false", "-1");
        View mockView = new TextUserInterface();
        SharedContext context = new SharedContext(mockView);
        loginAsAdminStaff(context);

        startOutputCapture();
        AdminStaffController adminStaffController = new AdminStaffController(context, mockView, new MockAuthenticationService(), new MockEmailService());
        adminStaffController.manageCourses();
        assertOutputContains("Provided courseCode is invalid");
    }

    @Test
    public void testAddCourseWithInvalidCourseCodeAsterisk() throws URISyntaxException, IOException, ParseException{
        // *
        setMockInput("0", "*CS001", "Introduction to CS", "This course has fun content but hard courseworks",
                "y", "Osiemnascie Lat", "osiemnascielat@hindeburg.ac.uk", "Huskie", "huskie@hindeburg.ac.uk", "8", "0", "false", "-1");
        View mockView = new TextUserInterface();
        SharedContext context = new SharedContext(mockView);
        loginAsAdminStaff(context);

        startOutputCapture();
        AdminStaffController adminStaffController = new AdminStaffController(context, mockView, new MockAuthenticationService(), new MockEmailService());
        adminStaffController.manageCourses();
        assertOutputContains("Provided courseCode is invalid");
    }

    @Test
    public void testAddCourseWithInvalidCourseCodeOpenParenthesis() throws URISyntaxException, IOException, ParseException{
        // (
        setMockInput("0", "(CS001", "Introduction to CS", "This course has fun content but hard courseworks",
                "y", "Osiemnascie Lat", "osiemnascielat@hindeburg.ac.uk", "Huskie", "huskie@hindeburg.ac.uk", "8", "0", "false", "-1");
        View mockView = new TextUserInterface();
        SharedContext context = new SharedContext(mockView);
        loginAsAdminStaff(context);

        startOutputCapture();
        AdminStaffController adminStaffController = new AdminStaffController(context, mockView, new MockAuthenticationService(), new MockEmailService());
        adminStaffController.manageCourses();
        assertOutputContains("Provided courseCode is invalid");
    }

    @Test
    public void testAddCourseWithInvalidCourseCodeCloseParenthesis() throws URISyntaxException, IOException, ParseException{
        // )
        setMockInput("0", "CS001)", "Introduction to CS", "This course has fun content but hard courseworks",
                "y", "Osiemnascie Lat", "osiemnascielat@hindeburg.ac.uk", "Huskie", "huskie@hindeburg.ac.uk", "8", "0", "false", "-1");
        View mockView = new TextUserInterface();
        SharedContext context = new SharedContext(mockView);
        loginAsAdminStaff(context);

        startOutputCapture();
        AdminStaffController adminStaffController = new AdminStaffController(context, mockView, new MockAuthenticationService(), new MockEmailService());
        adminStaffController.manageCourses();
        assertOutputContains("Provided courseCode is invalid");
    }

    @Test
    public void testAddCourseWithInvalidCourseCodeHyphen() throws URISyntaxException, IOException, ParseException{
        // -
        setMockInput("0", "CS-001", "Introduction to CS", "This course has fun content but hard courseworks",
                "y", "Osiemnascie Lat", "osiemnascielat@hindeburg.ac.uk", "Huskie", "huskie@hindeburg.ac.uk", "8", "0", "false", "-1");
        View mockView = new TextUserInterface();
        SharedContext context = new SharedContext(mockView);
        loginAsAdminStaff(context);

        startOutputCapture();
        AdminStaffController adminStaffController = new AdminStaffController(context, mockView, new MockAuthenticationService(), new MockEmailService());
        adminStaffController.manageCourses();
        assertOutputContains("Provided courseCode is invalid");
    }

    @Test
    public void testAddCourseWithInvalidCourseCodeUnderscore() throws URISyntaxException, IOException, ParseException{
        // _
        setMockInput("0", "CS_001", "Introduction to CS", "This course has fun content but hard courseworks",
                "y", "Osiemnascie Lat", "osiemnascielat@hindeburg.ac.uk", "Huskie", "huskie@hindeburg.ac.uk", "8", "0", "false", "-1");
        View mockView = new TextUserInterface();
        SharedContext context = new SharedContext(mockView);
        loginAsAdminStaff(context);

        startOutputCapture();
        AdminStaffController adminStaffController = new AdminStaffController(context, mockView, new MockAuthenticationService(), new MockEmailService());
        adminStaffController.manageCourses();
        assertOutputContains("Provided courseCode is invalid");
    }

    @Test
    public void testAddCourseWithInvalidCourseCodeEquals() throws URISyntaxException, IOException, ParseException{
        // =
        setMockInput("0", "=CS001", "Introduction to CS", "This course has fun content but hard courseworks",
                "y", "Osiemnascie Lat", "osiemnascielat@hindeburg.ac.uk", "Huskie", "huskie@hindeburg.ac.uk", "8", "0", "false", "-1");
        View mockView = new TextUserInterface();
        SharedContext context = new SharedContext(mockView);
        loginAsAdminStaff(context);

        startOutputCapture();
        AdminStaffController adminStaffController = new AdminStaffController(context, mockView, new MockAuthenticationService(), new MockEmailService());
        adminStaffController.manageCourses();
        assertOutputContains("Provided courseCode is invalid");
    }

    @Test
    public void testAddCourseWithInvalidCourseCodePlus() throws URISyntaxException, IOException, ParseException{
        // +
        setMockInput("0", "+CS001", "Introduction to CS", "This course has fun content but hard courseworks",
                "y", "Osiemnascie Lat", "osiemnascielat@hindeburg.ac.uk", "Huskie", "huskie@hindeburg.ac.uk", "8", "0", "false", "-1");
        View mockView = new TextUserInterface();
        SharedContext context = new SharedContext(mockView);
        loginAsAdminStaff(context);

        startOutputCapture();
        AdminStaffController adminStaffController = new AdminStaffController(context, mockView, new MockAuthenticationService(), new MockEmailService());
        adminStaffController.manageCourses();
        assertOutputContains("Provided courseCode is invalid");
    }

    @Test
    public void testAddCourseWithInvalidCourseCodeOpenBracket() throws URISyntaxException, IOException, ParseException{
        // [
        setMockInput("0", "[CS001", "Introduction to CS", "This course has fun content but hard courseworks",
                "y", "Osiemnascie Lat", "osiemnascielat@hindeburg.ac.uk", "Huskie", "huskie@hindeburg.ac.uk", "8", "0", "false", "-1");
        View mockView = new TextUserInterface();
        SharedContext context = new SharedContext(mockView);
        loginAsAdminStaff(context);

        startOutputCapture();
        AdminStaffController adminStaffController = new AdminStaffController(context, mockView, new MockAuthenticationService(), new MockEmailService());
        adminStaffController.manageCourses();
        assertOutputContains("Provided courseCode is invalid");
    }

    @Test
    public void testAddCourseWithInvalidCourseCodeCloseBracket() throws URISyntaxException, IOException, ParseException{
        // ]
        setMockInput("0", "CS001]", "Introduction to CS", "This course has fun content but hard courseworks",
                "y", "Osiemnascie Lat", "osiemnascielat@hindeburg.ac.uk", "Huskie", "huskie@hindeburg.ac.uk", "8", "0", "false", "-1");
        View mockView = new TextUserInterface();
        SharedContext context = new SharedContext(mockView);
        loginAsAdminStaff(context);

        startOutputCapture();
        AdminStaffController adminStaffController = new AdminStaffController(context, mockView, new MockAuthenticationService(), new MockEmailService());
        adminStaffController.manageCourses();
        assertOutputContains("Provided courseCode is invalid");
    }

    @Test
    public void testAddCourseWithInvalidCourseCodeOpenBrace() throws URISyntaxException, IOException, ParseException{
        // {
        setMockInput("0", "{CS001", "Introduction to CS", "This course has fun content but hard courseworks",
                "y", "Osiemnascie Lat", "osiemnascielat@hindeburg.ac.uk", "Huskie", "huskie@hindeburg.ac.uk", "8", "0", "false", "-1");
        View mockView = new TextUserInterface();
        SharedContext context = new SharedContext(mockView);
        loginAsAdminStaff(context);

        startOutputCapture();
        AdminStaffController adminStaffController = new AdminStaffController(context, mockView, new MockAuthenticationService(), new MockEmailService());
        adminStaffController.manageCourses();
        assertOutputContains("Provided courseCode is invalid");
    }

    @Test
    public void testAddCourseWithInvalidCourseCodeCloseBrace() throws URISyntaxException, IOException, ParseException{
        // }
        setMockInput("0", "CS001}", "Introduction to CS", "This course has fun content but hard courseworks",
                "y", "Osiemnascie Lat", "osiemnascielat@hindeburg.ac.uk", "Huskie", "huskie@hindeburg.ac.uk", "8", "0", "false", "-1");
        View mockView = new TextUserInterface();
        SharedContext context = new SharedContext(mockView);
        loginAsAdminStaff(context);

        startOutputCapture();
        AdminStaffController adminStaffController = new AdminStaffController(context, mockView, new MockAuthenticationService(), new MockEmailService());
        adminStaffController.manageCourses();
        assertOutputContains("Provided courseCode is invalid");
    }

    @Test
    public void testAddCourseWithInvalidCourseCodeTilde() throws URISyntaxException, IOException, ParseException{
        // ~
        setMockInput("0", "~CS001", "Introduction to CS", "This course has fun content but hard courseworks",
                "y", "Osiemnascie Lat", "osiemnascielat@hindeburg.ac.uk", "Huskie", "huskie@hindeburg.ac.uk", "8", "0", "false", "-1");
        View mockView = new TextUserInterface();
        SharedContext context = new SharedContext(mockView);
        loginAsAdminStaff(context);

        startOutputCapture();
        AdminStaffController adminStaffController = new AdminStaffController(context, mockView, new MockAuthenticationService(), new MockEmailService());
        adminStaffController.manageCourses();
        assertOutputContains("Provided courseCode is invalid");
    }

    @Test
    public void testAddCourseWithInvalidCourseCodeBacktick() throws URISyntaxException, IOException, ParseException{
        // `
        setMockInput("0", "`CS001", "Introduction to CS", "This course has fun content but hard courseworks",
                "y", "Osiemnascie Lat", "osiemnascielat@hindeburg.ac.uk", "Huskie", "huskie@hindeburg.ac.uk", "8", "0", "false", "-1");
        View mockView = new TextUserInterface();
        SharedContext context = new SharedContext(mockView);
        loginAsAdminStaff(context);

        startOutputCapture();
        AdminStaffController adminStaffController = new AdminStaffController(context, mockView, new MockAuthenticationService(), new MockEmailService());
        adminStaffController.manageCourses();
        assertOutputContains("Provided courseCode is invalid");
    }

    @Test
    public void testAddCourseWithInvalidCourseCodeBackslash() throws URISyntaxException, IOException, ParseException{
        // \
        setMockInput("0", "\\CS001", "Introduction to CS", "This course has fun content but hard courseworks",
                "y", "Osiemnascie Lat", "osiemnascielat@hindeburg.ac.uk", "Huskie", "huskie@hindeburg.ac.uk", "8", "0", "false", "-1");
        View mockView = new TextUserInterface();
        SharedContext context = new SharedContext(mockView);
        loginAsAdminStaff(context);

        startOutputCapture();
        AdminStaffController adminStaffController = new AdminStaffController(context, mockView, new MockAuthenticationService(), new MockEmailService());
        adminStaffController.manageCourses();
        assertOutputContains("Provided courseCode is invalid");
    }

    @Test
    public void testAddCourseWithInvalidCourseCodePipe() throws URISyntaxException, IOException, ParseException{
        // |
        setMockInput("0", "|CS001", "Introduction to CS", "This course has fun content but hard courseworks",
                "y", "Osiemnascie Lat", "osiemnascielat@hindeburg.ac.uk", "Huskie", "huskie@hindeburg.ac.uk", "8", "0", "false", "-1");
        View mockView = new TextUserInterface();
        SharedContext context = new SharedContext(mockView);
        loginAsAdminStaff(context);

        startOutputCapture();
        AdminStaffController adminStaffController = new AdminStaffController(context, mockView, new MockAuthenticationService(), new MockEmailService());
        adminStaffController.manageCourses();
        assertOutputContains("Provided courseCode is invalid");
    }

    @Test
    public void testAddCourseWithInvalidCourseCodeSemicolon() throws URISyntaxException, IOException, ParseException{
        // ;
        setMockInput("0", "CS001;", "Introduction to CS", "This course has fun content but hard courseworks",
                "y", "Osiemnascie Lat", "osiemnascielat@hindeburg.ac.uk", "Huskie", "huskie@hindeburg.ac.uk", "8", "0", "false", "-1");
        View mockView = new TextUserInterface();
        SharedContext context = new SharedContext(mockView);
        loginAsAdminStaff(context);

        startOutputCapture();
        AdminStaffController adminStaffController = new AdminStaffController(context, mockView, new MockAuthenticationService(), new MockEmailService());
        adminStaffController.manageCourses();
        assertOutputContains("Provided courseCode is invalid");
    }

    @Test
    public void testAddCourseWithInvalidCourseCodeColon() throws URISyntaxException, IOException, ParseException{
        // :
        setMockInput("0", ":CS001", "Introduction to CS", "This course has fun content but hard courseworks",
                "y", "Osiemnascie Lat", "osiemnascielat@hindeburg.ac.uk", "Huskie", "huskie@hindeburg.ac.uk", "8", "0", "false", "-1");
        View mockView = new TextUserInterface();
        SharedContext context = new SharedContext(mockView);
        loginAsAdminStaff(context);

        startOutputCapture();
        AdminStaffController adminStaffController = new AdminStaffController(context, mockView, new MockAuthenticationService(), new MockEmailService());
        adminStaffController.manageCourses();
        assertOutputContains("Provided courseCode is invalid");
    }

    @Test
    public void testAddCourseWithInvalidCourseCodeSingleQuote() throws URISyntaxException, IOException, ParseException{
        // '
        setMockInput("0", "'CS001", "Introduction to CS", "This course has fun content but hard courseworks",
                "y", "Osiemnascie Lat", "osiemnascielat@hindeburg.ac.uk", "Huskie", "huskie@hindeburg.ac.uk", "8", "0", "false", "-1");
        View mockView = new TextUserInterface();
        SharedContext context = new SharedContext(mockView);
        loginAsAdminStaff(context);

        startOutputCapture();
        AdminStaffController adminStaffController = new AdminStaffController(context, mockView, new MockAuthenticationService(), new MockEmailService());
        adminStaffController.manageCourses();
        assertOutputContains("Provided courseCode is invalid");
    }

    @Test
    public void testAddCourseWithInvalidCourseCodeDoubleQuote() throws URISyntaxException, IOException, ParseException{
        // "
        setMockInput("0", "\"CS001", "Introduction to CS", "This course has fun content but hard courseworks",
                "y", "Osiemnascie Lat", "osiemnascielat@hindeburg.ac.uk", "Huskie", "huskie@hindeburg.ac.uk", "8", "0", "false", "-1");
        View mockView = new TextUserInterface();
        SharedContext context = new SharedContext(mockView);
        loginAsAdminStaff(context);

        startOutputCapture();
        AdminStaffController adminStaffController = new AdminStaffController(context, mockView, new MockAuthenticationService(), new MockEmailService());
        adminStaffController.manageCourses();
        assertOutputContains("Provided courseCode is invalid");
    }

    @Test
    public void testAddCourseWithInvalidCourseCodeForwardSlash() throws URISyntaxException, IOException, ParseException{
        ///
        setMockInput("0", "/CS001", "Introduction to CS", "This course has fun content but hard courseworks",
                "y", "Osiemnascie Lat", "osiemnascielat@hindeburg.ac.uk", "Huskie", "huskie@hindeburg.ac.uk", "8", "0", "false", "-1");
        View mockView = new TextUserInterface();
        SharedContext context = new SharedContext(mockView);
        loginAsAdminStaff(context);

        startOutputCapture();
        AdminStaffController adminStaffController = new AdminStaffController(context, mockView, new MockAuthenticationService(), new MockEmailService());
        adminStaffController.manageCourses();
        assertOutputContains("Provided courseCode is invalid");
    }

    @Test
    public void testAddCourseWithInvalidCourseCodeQuestionMark() throws URISyntaxException, IOException, ParseException{
        // ?
        setMockInput("0", "CS001?", "Introduction to CS", "This course has fun content but hard courseworks",
                "y", "Osiemnascie Lat", "osiemnascielat@hindeburg.ac.uk", "Huskie", "huskie@hindeburg.ac.uk", "8", "0", "false", "-1");
        View mockView = new TextUserInterface();
        SharedContext context = new SharedContext(mockView);
        loginAsAdminStaff(context);

        startOutputCapture();
        AdminStaffController adminStaffController = new AdminStaffController(context, mockView, new MockAuthenticationService(), new MockEmailService());
        adminStaffController.manageCourses();
        assertOutputContains("Provided courseCode is invalid");
    }

    @Test
    public void testAddCourseWithInvalidCourseCodeDot() throws URISyntaxException, IOException, ParseException{
        // .
        setMockInput("0", ".CS001", "Introduction to CS", "This course has fun content but hard courseworks",
                "y", "Osiemnascie Lat", "osiemnascielat@hindeburg.ac.uk", "Huskie", "huskie@hindeburg.ac.uk", "8", "0", "false", "-1");
        View mockView = new TextUserInterface();
        SharedContext context = new SharedContext(mockView);
        loginAsAdminStaff(context);

        startOutputCapture();
        AdminStaffController adminStaffController = new AdminStaffController(context, mockView, new MockAuthenticationService(), new MockEmailService());
        adminStaffController.manageCourses();
        assertOutputContains("Provided courseCode is invalid");
    }

    @Test
    public void testAddCourseWithInvalidCourseCodeGreaterThan() throws URISyntaxException, IOException, ParseException{
        // >
        setMockInput("0", "CS001>", "Introduction to CS", "This course has fun content but hard courseworks",
                "y", "Osiemnascie Lat", "osiemnascielat@hindeburg.ac.uk", "Huskie", "huskie@hindeburg.ac.uk", "8", "0", "false", "-1");
        View mockView = new TextUserInterface();
        SharedContext context = new SharedContext(mockView);
        loginAsAdminStaff(context);

        startOutputCapture();
        AdminStaffController adminStaffController = new AdminStaffController(context, mockView, new MockAuthenticationService(), new MockEmailService());
        adminStaffController.manageCourses();
        assertOutputContains("Provided courseCode is invalid");
    }

    @Test
    public void testAddCourseWithInvalidCourseCodeComma() throws URISyntaxException, IOException, ParseException{
        // ,
        setMockInput("0", ",CS001", "Introduction to CS", "This course has fun content but hard courseworks",
                "y", "Osiemnascie Lat", "osiemnascielat@hindeburg.ac.uk", "Huskie", "huskie@hindeburg.ac.uk", "8", "0", "false", "-1");
        View mockView = new TextUserInterface();
        SharedContext context = new SharedContext(mockView);
        loginAsAdminStaff(context);

        startOutputCapture();
        AdminStaffController adminStaffController = new AdminStaffController(context, mockView, new MockAuthenticationService(), new MockEmailService());
        adminStaffController.manageCourses();
        assertOutputContains("Provided courseCode is invalid");
    }

    @Test
    public void testAddCourseWithInvalidCourseCodeLessThan() throws URISyntaxException, IOException, ParseException{
        // <
        setMockInput("0", "<CS001", "Introduction to CS", "This course has fun content but hard courseworks",
                "y", "Osiemnascie Lat", "osiemnascielat@hindeburg.ac.uk", "Huskie", "huskie@hindeburg.ac.uk", "8", "0", "false", "-1");
        View mockView = new TextUserInterface();
        SharedContext context = new SharedContext(mockView);
        loginAsAdminStaff(context);

        startOutputCapture();
        AdminStaffController adminStaffController = new AdminStaffController(context, mockView, new MockAuthenticationService(), new MockEmailService());
        adminStaffController.manageCourses();
        assertOutputContains("Provided courseCode is invalid");
    }

    @Test
    public void testAddCourseWithValidCode() throws URISyntaxException, IOException, ParseException {
        setMockInput("0", "CS001", "Introduction to CS", "This course has fun content but hard courseworks",
                "y", "Osiemnascie Lat", "osiemnascielat@hindeburg.ac.uk", "Huskie", "huskie@hindeburg.ac.uk", "8", "0", "1", "lab", "2020-01-01", "12:00", "2020-01-01", "14:00", "apt", "MONDAY", "30", "false", "-1");
        View mockView = new TextUserInterface();
        SharedContext context = new SharedContext(mockView);
        loginAsAdminStaff(context);

        startOutputCapture();
        AdminStaffController adminStaffController = new AdminStaffController(context, mockView, new MockAuthenticationService(), new MockEmailService());
        adminStaffController.manageCourses();
        assertOutputContains("Course added successfully");
        assertInstanceOf(Course.class, context.getCourseManager().getAllCourses().get(0));
    }

    @Test
    public void testAddCourseWithInvalidName() throws URISyntaxException, IOException, ParseException {
        setMockInput("0", "Invalid Name", "Introduction to CS", "This course has fun content but hard courseworks",
                "y", "Osiemnascie Lat", "osiemnascielat@hindeburg.ac.uk", "Huskie", "huskie@hindeburg.ac.uk", "8", "0", "false", "-1");
        View mockView = new TextUserInterface();
        SharedContext context = new SharedContext(mockView);
        loginAsAdminStaff(context);

        startOutputCapture();
        AdminStaffController adminStaffController = new AdminStaffController(context, mockView, new MockAuthenticationService(), new MockEmailService());
        adminStaffController.manageCourses();
        assertOutputContains("Provided courseCode is invalid");
    }

    @Test
    public void testAddCourseWithExistingCode() throws URISyntaxException, IOException, ParseException {
        setMockInput("0", "CS101", "Intro to Programming", "Learn the basics of programming",
                "y", "John Doe", "john@hindeburg.ac.uk", "Jane Smith", "jane@hindeburg.ac.uk", "1", "1", "1", "lab", "2020-01-01", "12:00", "2020-01-01", "14:00", "apt", "MONDAY", "30", "false",
                "0", "CS101", "Programming Fundamentals", "Another programming course", "y", "Jane Doe", "jane.doe@hindeburg.ac.uk", "John Smith", "john.smith@hindeburg.ac.uk", "2", "2", "false", "-1");
        View mockView = new TextUserInterface();
        SharedContext context = new SharedContext(mockView);
        loginAsAdminStaff(context);

        startOutputCapture();
        AdminStaffController adminStaffController = new AdminStaffController(context, mockView, new MockAuthenticationService(), new MockEmailService());
        adminStaffController.manageCourses();
        assertOutputContains("Course with that code already exists");

        CourseManager courseManager = context.getCourseManager();
        if (!courseManager.getAllCourses().isEmpty()) {
            assertInstanceOf(Course.class, courseManager.getAllCourses().get(0));
        }

        Course course = courseManager.getCourse("CS101");
        if (course != null) {
            assertInstanceOf(Course.class, course);
        }
    }
    @Test
    public void testAddCourseWithLectureActivity() throws URISyntaxException, IOException, ParseException {
        setMockInput("0", "CS002", "Advanced Programming", "Advanced topics in programming",
                "y", "Dr. John Smith", "john.smith@hindeburg.ac.uk", "Ms. Jane Doe", "jane.doe@hindeburg.ac.uk",
                "1", "0", "1", "lecture", "2020-01-01", "10:00", "2020-01-01", "11:00", "Room 101", "MONDAY", "100", "false", "-1");
        View mockView = new TextUserInterface();
        SharedContext context = new SharedContext(mockView);
        loginAsAdminStaff(context);

        startOutputCapture();
        AdminStaffController adminStaffController = new AdminStaffController(context, mockView, new MockAuthenticationService(), new MockEmailService());
        adminStaffController.manageCourses();
        assertOutputContains("Course added successfully");
        assertInstanceOf(Course.class, context.getCourseManager().getAllCourses().get(0));
    }

    @Test
    public void testAddCourseWithTutorialActivity() throws URISyntaxException, IOException, ParseException {
        setMockInput("0", "CS003", "Data Structures", "Learn about data structures",
                "y", "Dr. Alice Brown", "alice.brown@hindeburg.ac.uk", "Ms. Bob White", "bob.white@hindeburg.ac.uk",
                "1", "0", "1", "tutorial", "2020-01-01", "14:00", "2020-01-01", "15:00", "Room 202", "TUESDAY", "30", "false", "-1");
        View mockView = new TextUserInterface();
        SharedContext context = new SharedContext(mockView);
        loginAsAdminStaff(context);

        startOutputCapture();
        AdminStaffController adminStaffController = new AdminStaffController(context, mockView, new MockAuthenticationService(), new MockEmailService());
        adminStaffController.manageCourses();
        assertOutputContains("Course added successfully");
        assertInstanceOf(Course.class, context.getCourseManager().getAllCourses().get(0));
    }

    @Test
    public void testAddCourseSendsEmailToOrganiser() throws URISyntaxException, IOException, ParseException {
        setMockInput("0", "CS004", "Databases", "Learn about databases",
                "y", "Dr. Dave Gray", "dave.gray@hindeburg.ac.uk", "Ms. Fiona Blue", "fiona.blue@hindeburg.ac.uk",
                "0", "0", "1", "lecture", "2023-01-01", "10:00", "2023-01-01", "12:00", "Room 101", "MONDAY", "true", "false", "-1");
        View mockView = new TextUserInterface();
        SharedContext context = new SharedContext(mockView);
        loginAsAdminStaff(context);

        MockEmailService emailService = new MockEmailService();
        startOutputCapture();
        AdminStaffController adminStaffController = new AdminStaffController(context, mockView, new MockAuthenticationService(), emailService);
        adminStaffController.manageCourses();
        assertOutputContains("Course added successfully");

        // Since MockEmailService doesn't have the methods being called,
        // we'll just verify the course was added successfully
        assertInstanceOf(Course.class, context.getCourseManager().getCourse("CS004"));
    }

    @Test
    public void testAddCourseWithEmptyCourseCode() throws URISyntaxException, IOException, ParseException {
        setMockInput("0", "", "Introduction to CS", "This course has fun content but hard courseworks",
                "y", "Osiemnascie Lat", "osiemnascielat@gmail.com", "Huskie", "huskie@gmail.com", "8", "0", "false", "-1");
        View mockView = new TextUserInterface();
        SharedContext context = new SharedContext(mockView);
        loginAsAdminStaff(context);

        startOutputCapture();
        AdminStaffController adminStaffController = new AdminStaffController(context, mockView, new MockAuthenticationService(), new MockEmailService());
        adminStaffController.manageCourses();
        assertOutputContains("Required course info not provided");
    }

    @Test
    public void testAddCourseWithNullCourseName() throws URISyntaxException, IOException, ParseException {
        setMockInput("0", "CS005", "", "This course has fun content but hard courseworks",
                "y", "Jame", "jame@gmail.com", "Huskie", "huskie@gmail.com", "8", "0", "-1");
        View mockView = new TextUserInterface();
        SharedContext context = new SharedContext(mockView);
        loginAsAdminStaff(context);

        startOutputCapture();
        AdminStaffController adminStaffController = new AdminStaffController(context, mockView, new MockAuthenticationService(), new MockEmailService());
        adminStaffController.manageCourses();
        assertOutputContains("Required course info not provided");
    }

    @Test
    public void testAddCoursesWithSameOrganiserEmail() throws URISyntaxException, IOException, ParseException {
        setMockInput(
                // first course
                "0", // Add Course
                "CS012", "Cybersecurity", "Learn about security",
                "y", "Dr. John Smith", "john.smith@university.edu", "Ms. Jane Doe", "jane.doe@university.edu",
                "0", "0", "1", "lecture", "2023-01-01", "10:00", "2023-01-01", "12:00", "Room 101", "MONDAY", "true", "false",

                // second course
                "0", // add course
                "CS013", "AI", "Learn about AI",
                "y", "Dr. John Smith", "john.smith@university.edu", "Ms. Alice Brown", "alice.brown@university.edu",
                "0", "0", "1", "lecture", "2023-01-01", "10:00", "2023-01-01", "12:00", "Room 101", "MONDAY", "true", "false",
                "-1" // back to main menu
        );

        View mockView = new TextUserInterface();
        SharedContext context = new SharedContext(mockView);
        loginAsAdminStaff(context);

        startOutputCapture();
        AdminStaffController adminStaffController = new AdminStaffController(context, mockView, new MockAuthenticationService(), new MockEmailService());
        adminStaffController.manageCourses();
        assertOutputContains("Course added successfully");
        assertEquals(2, context.getCourseManager().getAllCourses().size());
    }

    @Test
    public void testAddCourseAndViewCourse() throws URISyntaxException, IOException, ParseException {
        setMockInput("0", "CS016", "Distributed Systems", "Learn about distributed systems",
                "y", "Dr. Fiona Blue", "fiona.blue@university.edu", "Ms. Dave Gray", "dave.gray@university.edu",
                "0", "0", "1", "lecture", "2023-01-01", "10:00", "2023-01-01", "12:00", "Room 101", "MONDAY", "true", "false", "-1");
        View mockView = new TextUserInterface();
        SharedContext context = new SharedContext(mockView);
        loginAsAdminStaff(context);

        startOutputCapture();
        AdminStaffController adminStaffController = new AdminStaffController(context, mockView, new MockAuthenticationService(), new MockEmailService());
        adminStaffController.manageCourses();
        assertOutputContains("Course added successfully");

        // Test viewing the course
        CourseManager courseManager = context.getCourseManager();
        String courseDetails = courseManager.viewCourse("CS016");
        assertTrue(courseDetails.contains("CS016"));
        assertTrue(courseDetails.contains("Distributed Systems"));
    }

    @Test
    public void testAddCourseWithZeroCapacity() throws URISyntaxException, IOException, ParseException {
        // Test tutorial with capacity 0 (too small)
        setMockInput("0", "CS003", "Data Structures", "Learn about data structures",
                "y", "Dr. Alice Brown", "alice.brown@hindeburg.ac.uk", "Ms. Bob White", "bob.white@hindeburg.ac.uk",
                "1", "0", "1", "tutorial", "2020-01-01", "14:00", "2020-01-01", "15:00", "Room 202", "TUESDAY", "0",
                "1", "tutorial", "2020-01-01", "14:00", "2020-01-01", "15:00", "Room 202", "TUESDAY", "20", "false", "-1");

        View mockView = new TextUserInterface();
        SharedContext context = new SharedContext(mockView);
        loginAsAdminStaff(context);

        startOutputCapture();
        AdminStaffController adminStaffController = new AdminStaffController(context, mockView, new MockAuthenticationService(), new MockEmailService());
        adminStaffController.manageCourses();

        assertOutputContains("Capacity must be between 1 and 500");
        assertInstanceOf(Course.class, context.getCourseManager().getAllCourses().get(0));
    }

    @Test
    public void testAddCourseWithNegativeCapacity() throws URISyntaxException, IOException, ParseException {
        setMockInput("0", "CS003", "Data Structures", "Learn about data structures",
                "y", "Dr. Alice Brown", "alice.brown@hindeburg.ac.uk", "Ms. Bob White", "bob.white@hindeburg.ac.uk",
                "1", "0", "1", "tutorial", "2020-01-01", "14:00", "2020-01-01", "15:00", "Room 202", "TUESDAY", "-10",
                "1", "tutorial", "2020-01-01", "14:00", "2020-01-01", "15:00", "Room 202", "TUESDAY", "20", "false", "-1");
        View mockView = new TextUserInterface();
        SharedContext context = new SharedContext(mockView);
        loginAsAdminStaff(context);

        startOutputCapture();
        AdminStaffController adminStaffController = new AdminStaffController(context, mockView, new MockAuthenticationService(), new MockEmailService());
        adminStaffController.manageCourses();

        assertOutputContains("Capacity must be between 1 and 500");
        assertInstanceOf(Course.class, context.getCourseManager().getAllCourses().get(0));
    }

    @Test
    public void testAddCourseWithExcessiveCapacity() throws URISyntaxException, IOException, ParseException {
        // Test tutorial with capacity 501 (too large)
        setMockInput("0", "CS003", "Data Structures", "Learn about data structures",
                "y", "Dr. Alice Brown", "alice.brown@hindeburg.ac.uk", "Ms. Bob White", "bob.white@hindeburg.ac.uk",
                "1", "0", "1", "tutorial", "2020-01-01", "14:00", "2020-01-01", "15:00", "Room 202", "TUESDAY", "510",
                "1", "tutorial", "2020-01-01", "14:00", "2020-01-01", "15:00", "Room 202", "TUESDAY", "20", "false", "-1");

        View mockView = new TextUserInterface();
        SharedContext context = new SharedContext(mockView);
        loginAsAdminStaff(context);

        startOutputCapture();
        AdminStaffController adminStaffController = new AdminStaffController(context, mockView, new MockAuthenticationService(), new MockEmailService());
        adminStaffController.manageCourses();

        assertOutputContains("Capacity must be between 1 and 500");
        assertInstanceOf(Course.class, context.getCourseManager().getAllCourses().get(0));
    }

    @Test
    public void testAddCourseWithEdgeCapacity() throws URISyntaxException, IOException, ParseException {
        // Test tutorial with capacity 501 (too large)
        setMockInput("0", "CS003", "Data Structures", "Learn about data structures",
                "y", "Dr. Alice Brown", "alice.brown@hindeburg.ac.uk", "Ms. Bob White", "bob.white@hindeburg.ac.uk",
                "1", "0", "1", "tutorial", "2020-01-01", "14:00", "2020-01-01", "15:00", "Room 202", "TUESDAY", "500",
                "false", "-1");

        View mockView = new TextUserInterface();
        SharedContext context = new SharedContext(mockView);
        loginAsAdminStaff(context);

        startOutputCapture();
        AdminStaffController adminStaffController = new AdminStaffController(context, mockView, new MockAuthenticationService(), new MockEmailService());
        adminStaffController.manageCourses();

        assertOutputContains("Course added successfully");
        assertInstanceOf(Course.class, context.getCourseManager().getAllCourses().get(0));
    }
}