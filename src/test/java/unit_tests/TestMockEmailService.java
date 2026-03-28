package unit_tests;

import external.MockEmailService;
import org.json.simple.parser.ParseException;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;

import java.io.IOException;
import java.net.URISyntaxException;

public class TestMockEmailService {

    private MockEmailService testService;

    @Before
    public void setUp() throws URISyntaxException, IOException, ParseException {
        testService = new MockEmailService();
    }

    // Success with 2 valid admin emails
    @Test
    public void testMockEmailService_SUCCESS_ADMIN_TO_ADMIN() {
        int response = testService.sendEmail(
                "admin1@hindeburg.ac.uk",
                "admin2@hindeburg.ac.uk",
                "This is the Subject.",
                "This is the Content.");
        Assert.assertEquals(MockEmailService.STATUS_SUCCESS, response);
    }

    // Success with 2 valid student emails
    @Test
    public void testMockEmailService_SUCCESS_STUDENT_TO_STUDENT() {
        int response = testService.sendEmail(
                "student1@hindeburg.ac.uk",
                "student2@hindeburg.ac.uk",
                "This is the Subject.",
                "This is the Content.");
        Assert.assertEquals(MockEmailService.STATUS_SUCCESS, response);
    }

    // Success with 2 valid staff emails
    @Test
    public void testMockEmailService_SUCCESS_STAFF_TO_STAFF() {
        int response = testService.sendEmail(
                "teacher1@hindeburg.ac.uk",
                "teacher2@hindeburg.ac.uk",
                "This is the Subject.",
                "This is the Content.");
        Assert.assertEquals(MockEmailService.STATUS_SUCCESS, response);
    }

    // Success - student and staff emails
    @Test
    public void testMockEmailService_SUCCESS_STUDENT_TO_STAFF() {
        int response = testService.sendEmail(
                "student1@hindeburg.ac.uk",
                "teacher1@hindeburg.ac.uk",
                "This is the Subject.",
                "This is the Content.");
        Assert.assertEquals(MockEmailService.STATUS_SUCCESS, response);
    }

    // SUCCESS - Send email to self
    @Test
    public void testMockEmailService_SUCCESS_SELF_EMAIL() {
        int response = testService.sendEmail(
                "student1@hindeburg.ac.uk",
                "student1@hindeburg.ac.uk",
                "This is the Subject.",
                "This is the Content.");
        Assert.assertEquals(MockEmailService.STATUS_SUCCESS, response);
    }

    // Success - Teacher and Admin emails
    @Test
    public void testMockEmailService_SUCCESS_STAFF_TO_ADMIN() {
        int response = testService.sendEmail(
                "teacher1@hindeburg.ac.uk",
                "admin1@hindeburg.ac.uk",
                "This is the Subject.",
                "This is the Content.");
        Assert.assertEquals(MockEmailService.STATUS_SUCCESS, response);
    }


    // ---------------------FAILURE TEST CASES ---------------------------------

    // Fail - blank subject
    @Test
    public void testMockEmailService_SUCCESS_BLANK_SUBJECT() {
        int response = testService.sendEmail(
                "student1@hindeburg.ac.uk",
                "teacher1@hindeburg.ac.uk",
                "",
                "This is the Content.");
        Assert.assertEquals(MockEmailService.STATUS_UNKNOWN_ERROR, response);
    }

    // Fail - Blank Content
    @Test
    public void testMockEmailService_SUCCESS_BLANK_CONTENT() {
        int response = testService.sendEmail(
                "student1@hindeburg.ac.uk",
                "teacher1@hindeburg.ac.uk",
                "This is the Subject.",
                "");
        Assert.assertEquals(MockEmailService.STATUS_UNKNOWN_ERROR, response);
    }

    // Fail - Blank Subject and Content
    @Test
    public void testMockEmailService_SUCCESS_BLANK_SUBJECT_AND_CONTENT() {
        int response = testService.sendEmail(
                "student1@hindeburg.ac.uk",
                "teacher1@hindeburg.ac.uk",
                "",
                "");
        Assert.assertEquals(MockEmailService.STATUS_UNKNOWN_ERROR, response);
    }

    // Fail - no sender provided
    @Test
    public void testMockEmailService_FAIL_NO_SENDER() {
        int response = testService.sendEmail(
                "",
                "admin2@hindeburg.ac.uk",
                "This is the Subject.",
                "This is the Content.");
        Assert.assertEquals(MockEmailService.STATUS_INVALID_SENDER_EMAIL, response);
    }

    // Fail - No recipient
    @Test
    public void testMockEmailService_FAIL_NO_RECIPIENT() {
        int response = testService.sendEmail(
                "admin1@hindeburg.ac.uk",
                "",
                "This is the Subject.",
                "This is the Content.");
        Assert.assertEquals(MockEmailService.STATUS_INVALID_RECIPIENT_EMAIL, response);
    }

    // Fail - sender email does not exist
    @Test
    public void testMockEmailService_FAIL_SENDER_DOES_NOT_EXIST() {
        int response = testService.sendEmail(
                "fake_email1@hindeburg.ac.uk",
                "admin2@hindeburg.ac.uk",
                "This is the subject.",
                "This is the content.");
        Assert.assertEquals(MockEmailService.STATUS_INVALID_SENDER_EMAIL, response);
    }


    // Fail - recipient email does not exist
    @Test
    public void testMockEmailService_FAIL_RECIPIENT_DOES_NOT_EXIST() {
        int response = testService.sendEmail(
                "admin1@hindeburg.ac.uk",
                "fake_email2@hindeburg.ac.uk",
                "This is the subject.",
                "This is the content.");
        Assert.assertEquals(MockEmailService.STATUS_INVALID_RECIPIENT_EMAIL, response);
    }

    // null sender
    @Test
    public void testMockEmailService_FAIL_NULL_SENDER() {
        int response = testService.sendEmail(
                null,
                "admin2@hindeburg.ac.uk",
                "Subject",
                "Content");
        Assert.assertEquals(MockEmailService.STATUS_INVALID_SENDER_EMAIL, response);
    }

    // null sender
    @Test
    public void testMockEmailService_FAIL_NULL_RECIPIENT() {
        int response = testService.sendEmail(
                "admin2@hindeburg.ac.uk",
                null,
                "Subject",
                "Content");
        Assert.assertEquals(MockEmailService.STATUS_INVALID_RECIPIENT_EMAIL, response);
    }


    // Subject == null
    // Content == null
    // Subject and content == null
    // invali email format
    // null sender or and recipient
    // special chars or invalid patterns in emails


}