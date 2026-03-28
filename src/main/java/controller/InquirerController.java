package controller;

import external.AuthenticationService;
import external.EmailService;
import model.*;
import org.apache.lucene.queryparser.classic.ParseException;
import org.apache.lucene.search.highlight.InvalidTokenOffsetsException;
import org.tinylog.Logger;
import view.View;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

public class InquirerController extends Controller {
    public InquirerController(SharedContext sharedContext, View view, AuthenticationService auth, EmailService email) {
        super(sharedContext, view, auth, email);
    }

    public void consultFAQ() {
        // TODO check whose email appears, is this the right email (staff vs inquirer)
        // TODO add try catch for if there are no courses yet in CourseManager.hasCourse
        String logMessage = System.currentTimeMillis() + "," + email + ", consultFAQ";
        FAQSection currentSection = null;
        int optionNo = 0;

        boolean courseCodeAdded = view.getYesNoInput("Would you like to filter FAQ by course code? (y/n): ");
        String courseCode = null;

        if (courseCodeAdded) {
            CourseManager courseManager = sharedContext.getCourseManager();
            courseCode = view.getInput("Enter your course code: ");

            if (courseCode.strip().isBlank()) {
                String courseCodeBlankError = logMessage + "FAILURE (Error: the course code cannot be empty)";
                Logger.error(courseCodeBlankError);
                view.displayError("Course code cannot be empty.");
                return;
            }

            // Check if course code is valid
            try {
                boolean hasCourse = courseManager.hasCourse(courseCode);

                if (!hasCourse) {
                    String hasCourseTagError = logMessage + "FAILURE (Error: the course code must correspond to a course in the system)";
                    Logger.error(hasCourseTagError);
                    view.displayError("The course code must correspond to a course in the system.");
                    return;
                }
            } catch (NullPointerException e) {
                String hasCourseTagError = logMessage + "FAILURE (Error: No courses in the system)";
                Logger.error(hasCourseTagError);
                view.displayError("No courses are recorded yet in the system.");
                return;
            }
        }

        while (currentSection != null || optionNo != -1) {
            if (currentSection == null) {
                view.displayFAQ(sharedContext.getFAQ());
                view.displayInfo("[-1] Return to main menu");
            } else {
                view.displayFAQSection(currentSection, courseCode);
                view.displayInfo("[-1] Return to " + "'" + (currentSection.getParent() == null ? "FAQ" : currentSection.getParent().getTopic()) + "'");
            }

            String input = view.getInput("Please choose an option: ");

            try {
                optionNo = Integer.parseInt(input);

                if (optionNo != -1) {
                    try {
                        if (currentSection == null) { // if we are at the top level FAQ
                            currentSection = sharedContext.getFAQ().getSections().get(optionNo);
                        } else {
                            currentSection = currentSection.getSubsections().get(optionNo);
                        }
                        String optionLog = logMessage + " " + optionNo + "SUCCESS (User entered valid option)";
                        Logger.info(optionLog);

                    } catch (IndexOutOfBoundsException e) {
                        String invalidOptionError = logMessage + " " + optionNo + "FAILURE (Error: Invalid option)";
                        Logger.error(invalidOptionError);
                        view.displayError("Invalid option: " + optionNo);
                        return;
                    }
                } else if (currentSection != null) {
                    currentSection = currentSection.getParent();
                    optionNo = 0;
                } else {
                    return; // Exit if at top level and -1 is selected
                }
            } catch (NumberFormatException e) {
                String invalidOptionError = logMessage + " " + optionNo + "FAILURE (Error: Invalid option)";
                Logger.error(invalidOptionError);
                view.displayError("Invalid option: " + input);
                return;
            }
        }
    }

    public void contactStaff() {
        // Get inquirer's email
        String inquirerEmail;
        if (sharedContext.currentUser instanceof AuthenticatedUser) {
            AuthenticatedUser user = (AuthenticatedUser) sharedContext.currentUser;
            inquirerEmail = user.getEmail();
        } else {
            inquirerEmail = view.getInput("Enter your email address: ");
            // From https://owasp.org/www-community/OWASP_Validation_Regex_Repository
            if (!inquirerEmail.matches("^[a-zA-Z0-9_+&*-]+(?:\\.[a-zA-Z0-9_+&*-]+)*@(?:[a-zA-Z0-9-]+\\.)+[a-zA-Z]{2,7}$")) {
                view.displayError("Invalid email address! Please try again");
                return;
            }
        }

        // Get inquiry subject
        String subject = view.getInput("Describe the topic of your inquiry in a few words: ");
        if (subject.strip().isBlank()) {
            view.displayError("Inquiry subject cannot be blank! Please try again");
            return;
        }

        // Get inquiry content
        String text = view.getInput("Write your inquiry:" + System.lineSeparator());
        if (text.strip().isBlank()) {
            view.displayError("Inquiry content cannot be blank! Please try again");
            return;
        }

        // Get the course manager for validation
        CourseManager courseManager = sharedContext.getCourseManager();

        // Handle optional course code (requirement R15.a)
        String courseCode = view.getInput("Enter your course code (leave blank if not applicable): ");
        boolean courseCodeEntered = !courseCode.strip().isBlank();

        Inquiry inquiry;
        String staffRecipient = SharedContext.ADMIN_STAFF_EMAIL; // Default recipient (requirement R15.b)
        String courseOrganizerName = null;

        // If course code provided, validate and determine recipient (requirement R15.c)
        if (courseCodeEntered) {
            // Validate course code
            if (courseManager.hasCourse(courseCode)) {
                // Get course details to find the teaching staff responsible
                Course course = courseManager.getCourse(courseCode);
                if (course != null) {
                    staffRecipient = course.getCourseOrganiserEmail();
                    courseOrganizerName = course.getCourseOrganiserName();

                    // Create inquiry with course code
                    inquiry = new Inquiry(inquirerEmail, subject, text, courseCode);
                    inquiry.setAssignedTo(staffRecipient); // Assign directly to course organizer

                    view.displayInfo("Your inquiry will be directed to " + courseOrganizerName +
                            " (" + staffRecipient + "), the course organizer for " + courseCode);
                } else {
                    // Fallback to admin staff if course retrieval fails
                    view.displayWarning("Could not find details for course " + courseCode +
                            ". Your inquiry will be sent to the admin staff instead.");
                    inquiry = new Inquiry(inquirerEmail, subject, text);
                }
            } else {
                // Invalid course code, fallback to admin staff
                view.displayWarning("The course code '" + courseCode + "' is not recognized. " +
                        "Your inquiry will be sent to the admin staff instead.");
                inquiry = new Inquiry(inquirerEmail, subject, text);
            }
        } else {
            // No course code provided, create general inquiry (requirement R15.b)
            inquiry = new Inquiry(inquirerEmail, subject, text);
        }

        // Add inquiry to the system
        sharedContext.inquiries.add(inquiry);

        // Prepare email notification content
        String emailSubject = "New inquiry from " + inquirerEmail;
        String emailBody = "Subject: " + subject + System.lineSeparator();

        if (courseCodeEntered && courseManager.hasCourse(courseCode)) {
            emailBody += "Course: " + courseCode + System.lineSeparator();
        }

        emailBody += "Please log into the Self Service Portal to review and respond to the inquiry.";

        // Send email notification to appropriate staff
        email.sendEmail(
                SharedContext.ADMIN_STAFF_EMAIL,
                staffRecipient,
                emailSubject,
                emailBody
        );

        // Log the inquiry submission
        String operation = courseCodeEntered && courseManager.hasCourse(courseCode) ?
                "contactStaff:" + courseCode : "contactStaff:admin";
        CustomLogger.getInstance().info(inquirerEmail, operation, subject);

        // Confirm to user
        view.displaySuccess("Your inquiry has been recorded. Someone will be in touch via email soon!");
    }
}