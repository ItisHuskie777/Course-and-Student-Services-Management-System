package controller;

import external.AuthenticationService;
import external.EmailService;
import model.*;
import view.View;

import org.tinylog.Logger;
import java.time.LocalDateTime;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.*;
import java.util.Arrays;

import static java.awt.SystemColor.text;

public class AdminStaffController extends StaffController {
    public AdminStaffController(SharedContext sharedContext, View view, AuthenticationService auth, EmailService email) {
        super(sharedContext, view, auth, email);
    }

    public void manageFAQ() {
        view.displayInfo("=== Manage FAQ ===");

        FAQSection currentSection = null;

        boolean running = true;
        while (running) {
            // Display current section path or "root" if at the top level
            view.displayInfo("Current section: ");

            if (currentSection == null) {
                view.displayFAQ(sharedContext.getFAQ());
                view.displayInfo("[-1] Return to main menu");
            } else {
                view.displayFAQSection(currentSection, null);
                view.displayInfo("[-1] Return to " + "'" + (currentSection.getParent() == null ? "FAQ" : currentSection.getParent().getTopic()) + "'");
            }

            view.displayInfo("[-2] Add FAQ Q-A");
            view.displayInfo("[-3] Remove FAQ Q-A pair");

            String input = view.getInput("Please choose an option: ");

            try {
                int optionNo = Integer.parseInt(input);

                if (optionNo == -2) {
                    view.displayInfo("Adding FAQ item...");
                    addFAQItem(currentSection);
                    view.displaySuccess("FAQ item added successfully");
                } else if (optionNo == -1) {
                    if (currentSection == null) {
                        break;
                    } else {
                        currentSection = currentSection.getParent();
                    }
                } else if (optionNo == -3) {
                    if (currentSection == null) {
                        view.displayError("No section selected. Please select a section first");
                    } else {
                        removeFAQItem(currentSection);
                    }
                } else {
                    try {
                        if (currentSection == null) {
                            currentSection = sharedContext.getFAQ().getSections().get(optionNo);
                        } else {
                            currentSection = currentSection.getSubsections().get(optionNo);
                        }
                    } catch (IndexOutOfBoundsException e) {
                        view.displayError("Invalid option: " + optionNo);
                    }
                }
            } catch (NumberFormatException e) {
                view.displayError("Invalid option: " + input);
            }
        }
    }

    private void addFAQItem(FAQSection currentSection) {
        // Display header
        view.displayInfo("=== Add New FAQ Question-Answer Pair ===");
        
        // Get the current user's email for logging
        String email = sharedContext.getCurrentUserEmail();
        
        // Get section topic for logging
        String FAQSectionTopic = currentSection != null ? currentSection.getTopic() : "root";
        
        // Note: The sequence diagram omits the functionality to add a new section if needed,
        // which remains unchanged from the old system design
        
        // Check if we need to add a new section
        boolean addSection = (currentSection == null);
        
        if (!addSection) {
            addSection = view.getYesNoInput("Would you like to add a new section?");
        }

        if (addSection) {
            // Get section topic
            String newTopic = view.getInput("Enter the new section topic: ");
            if (newTopic.trim().isEmpty()) {
                // Use CustomLogger instead of Logger
                CustomLogger.getInstance().error(email, "addFAQItem", newTopic, "The section topic cannot be empty");
                view.displayError("The section topic cannot be empty");
                return;
            }

            // Create new section and add it to the current section
            FAQSection newSection = new FAQSection(newTopic);

            List<FAQSection> searchFAQSections = (currentSection == null) ? sharedContext.getFAQ().getSections() : currentSection.getSubsections();
            FAQSection existedSection = null;
            for (FAQSection section : searchFAQSections) {
                if (section.getTopic().equalsIgnoreCase(newTopic)) {
                    existedSection = section;
                    break;
                }
            }

            if (existedSection != null) {
                view.displayWarning("Topic: " + newTopic + " already exists");
                newSection = existedSection;
            } else {
                // Create new section and add to hierarchy
                newSection = new FAQSection(newTopic);

                if (currentSection == null) {
                    sharedContext.getFAQ().addSection(newSection);
                    view.displayInfo("Created topic '" + newTopic + "'");
                } else {
                    currentSection.addSubsection(newSection);
                    view.displayInfo("Created topic '" + newTopic + "' under '" + currentSection.getTopic() + "'");
                }
            }

            currentSection = newSection;
        }
        
        // Get question from user
        String question = view.getInput("Enter the question: ");
        
        // Check if question is empty
        if (question.trim().isEmpty()) {
            // Use CustomLogger instead of Logger
            CustomLogger.getInstance().error(email, "addFAQItem", FAQSectionTopic, "The question cannot be empty");
            view.displayError("The question cannot be empty");
            return;
        }

        // Get answer from user
        String answer = view.getInput("Enter the answer: ");
        
        // Check if answer is empty
        if (answer.trim().isEmpty()) {
            // Use CustomLogger instead of Logger
            CustomLogger.getInstance().error(email, "addFAQItem", FAQSectionTopic, "The answer cannot be empty");
            view.displayError("The answer cannot be empty");
            return;
        }

        // Ask about course tag
        boolean addTag = view.getYesNoInput("Would you like to add a course tag?");

        if (addTag) {
            // Get course manager to access course information
            CourseManager courseManager = sharedContext.getCourseManager();
            // Get list of all courses as a string
            String fullCourseDetailsAsString = courseManager.viewCourses();

            // Check if there are any courses in the system
            if (fullCourseDetailsAsString.trim().isEmpty()) {
                view.displayInfo("No courses available in the system");
                return;
            } else {
                // Display available courses to the user
                view.displayInfo("Available courses:");

                // Parse the course details string and display each course
                String[] courseLines = fullCourseDetailsAsString.split("\n");
                for (String line : courseLines) {
                    // Skip header line and empty lines
                    if (line.startsWith("===") || line.trim().isEmpty()) {
                        continue;
                    }
                    // Split the line at " : " to separate course code and name
                    String[] parts = line.split(" : ");
                    if (parts.length == 2) {
                        String courseCode = parts[0].trim();
                        String courseName = parts[1].trim();
                        view.displayInfo(courseCode + " : " + courseName);
                    }
                }

                // Get course tag from user
                String courseTag = view.getInput("Enter course code to tag: ");

                // Verify course exists
                if (!courseManager.hasCourse(courseTag)) {
                    // Use CustomLogger instead of Logger
                    CustomLogger.getInstance().error(email, "addFAQItem", FAQSectionTopic, "The tag must correspond to a course code");
                    view.displayError("The tag must correspond to a course code");
                    return;
                }

                // Add FAQ item with course tag using the section's addItem method
                currentSection.addItem(question, answer, courseTag);
            }
        } else {
            // Add FAQ item without course tag
            currentSection.addItem(question, answer);
        }

        // Use CustomLogger instead of Logger for success logging
        CustomLogger.getInstance().info(email, "addFAQItem", FAQSectionTopic);
        
        // Display success message to user
        view.displaySuccess("The new FAQ item was added.");
    }

    public void manageInquiries() {
        view.displayInfo("=== Manage Inquiries ===");
        
        // Get current user's email for logging
        String userEmail = sharedContext.getCurrentUserEmail();
        
        // Filter inquiries that are assigned to the current user or unassigned
        List<Inquiry> relevantInquiries = new ArrayList<>();
        for (Inquiry inquiry : sharedContext.inquiries) {
            // Include inquiries that are unassigned or assigned to the current user
            if (inquiry.getAssignedTo() == null || userEmail.equals(inquiry.getAssignedTo())) {
                relevantInquiries.add(inquiry);
            }
        }
        
        if (relevantInquiries.isEmpty()) {
            view.displayInfo("No pending inquiries to handle.");
            return;
        }
        
        String[] inquiryTitles = getInquiryTitles(relevantInquiries);

        while (true) {
            view.displayInfo("Pending inquiries:");
            int selection = selectFromMenu(inquiryTitles, "Back to main menu");
            if (selection == -1) {
                return;
            }
            Inquiry selectedInquiry = relevantInquiries.get(selection);

            // Display inquiry details
            view.displayDivider();
            view.displayInquiry(selectedInquiry);
            view.displayDivider();
            
            // Options for handling the inquiry
            String[] followUpOptions = { "Redirect inquiry", "Respond to inquiry" };
            int followUpSelection = selectFromMenu(followUpOptions, "Back to all inquiries");

            if (followUpSelection == -1) {
                // Go back to inquiry list
                continue;
            } else if (followUpOptions[followUpSelection].equals("Redirect inquiry")) {
                // Redirect the inquiry to another staff member
                redirectInquiry(selectedInquiry);
                // Update the list of titles after redirection (inquiry may no longer be relevant)
                relevantInquiries.clear();
                for (Inquiry inquiry : sharedContext.inquiries) {
                    if (inquiry.getAssignedTo() == null || userEmail.equals(inquiry.getAssignedTo())) {
                        relevantInquiries.add(inquiry);
                    }
                }
                inquiryTitles = getInquiryTitles(relevantInquiries);
                
                if (relevantInquiries.isEmpty()) {
                    view.displayInfo("No more pending inquiries to handle.");
                    return;
                }
            } else if (followUpOptions[followUpSelection].equals("Respond to inquiry")) {
                // Respond to the inquiry and remove it from the list
                respondToInquiry(selectedInquiry);
                
                // Update the list after response
                relevantInquiries.remove(selectedInquiry);
                inquiryTitles = getInquiryTitles(relevantInquiries);
                
                if (relevantInquiries.isEmpty()) {
                    view.displayInfo("No more pending inquiries to handle.");
                    return;
                }
                
                // Go back to main inquiry list
                break;
            }
        }
    }

    private void redirectInquiry(Inquiry inquiry) {
        // Get current user's email for logging
        String userEmail = sharedContext.getCurrentUserEmail();
        
        // Ask for the assignee email
        String assigneeEmail = view.getInput("Enter assignee email: ");
        
        // Basic validation - check if email is not empty
        if (assigneeEmail.trim().isEmpty()) {
            view.displayError("Invalid assignee email: Cannot be empty.");
            return;
        }
        
        // Set the assignee in the inquiry
        inquiry.setAssignedTo(assigneeEmail);
        
        // Send notification email to the assignee
        email.sendEmail(
                SharedContext.ADMIN_STAFF_EMAIL,
                assigneeEmail,
                "New inquiry from " + inquiry.getInquirerEmail(),
                "Subject: " + inquiry.getSubject() + "\nPlease log into the Self Service Portal to review and respond to the inquiry."
        );
        
        // Log the action
        CustomLogger.getInstance().info(userEmail, "redirectInquiry", inquiry.getSubject());
        
        // Confirm to user
        view.displaySuccess("Inquiry has been reassigned to " + assigneeEmail);
    }

    public void manageCourses() {
        while (true) {
            String[] options = {"Add Course", "Remove Course"};
            int selection = selectFromMenu(options, "Back to main menu");
            
            if (selection == -1) {
                return;
            }
            
            CourseManager courseManager = sharedContext.getCourseManager();
            
            switch (selection) {
                case 0: // Add Course
                    addCourse();
                    break;
                case 1: // Remove Course
                    String courseCode = view.getInput("Enter the course code to remove: ");
                    removeCourse(courseCode);
                    break;
                case 2: // View All Courses
                    String courses = courseManager.viewCourses();
                    view.displayInfo(courses);
                    break;
                default:
                    view.displayError("Invalid option selected");
                    break;
            }
        }
    }

    // Helper method for adding a new course
    private void addCourse() {
        view.displayInfo("=== Add New Course ===");
        
        // Get course information
        String code = view.getInput("Enter course code: ");
        String name = view.getInput("Enter course name: ");
        String description = view.getInput("Enter course description: ");
        boolean requiresComputers = view.getYesNoInput("Does this course require computers?");
        
        String COName = view.getInput("Enter course organiser name: ");
        String COEmail = view.getInput("Enter course organiser email: ");
        String CSName = view.getInput("Enter course secretary name: ");
        String CSEmail = view.getInput("Enter course secretary email: ");
        
        int reqTutorials = 0;
        int reqLabs = 0;
        try {
            reqTutorials = Integer.parseInt(view.getInput("Enter number of required tutorials: "));
            reqLabs = Integer.parseInt(view.getInput("Enter number of required labs: "));
            
            // Add validation for reasonable limits
            if (reqTutorials < 0 || reqTutorials > 10) {
                view.displayWarning("Number of tutorials must be between 0 and 10. Setting to 0.");
                reqTutorials = 0;
            }
            
            if (reqLabs < 0 || reqLabs > 10) {
                view.displayWarning("Number of labs must be between 0 and 10. Setting to 0.");
                reqLabs = 0;
            }
        } catch (NumberFormatException e) {
            view.displayError("Invalid number format. Using default values of 0.");
        }

        String adminEmail = sharedContext.getCurrentUserEmail();
        // Add course to system
        CourseManager courseManager = sharedContext.getCourseManager();
        boolean success = courseManager.addCourse(code, name, description, requiresComputers, 
                                                  COName, COEmail, CSName, CSEmail, 
                                                  reqTutorials, reqLabs, adminEmail);
        
        if (success) {
            // Send notification email to Course Organiser
            String courseInfo = "\nCourse Code: " + code + 
                              "\nCourse Name: " + name + 
                              "\nDescription: " + description + 
                              "\nRequires Computers: " + requiresComputers +
                              "\nRequired Tutorials: " + reqTutorials +
                              "\nRequired Labs: " + reqLabs +
                              "\nCourse Organiser: " + COName + " (" + COEmail + ")" +
                              "\nCourse Secretary: " + CSName + " (" + CSEmail + ")";
            
            email.sendEmail(
                SharedContext.ADMIN_STAFF_EMAIL,
                COEmail,
                "Course Created - " + code,
                "A course has been provided with the following details: " + courseInfo
            );
            view.displaySuccess("Course added successfully and notification sent to Course Organiser!");
        } else {
            view.displayError("Failed to add course. Please check the input and try again.");
        }
    }

    // Helper method for removing a course
    private void removeCourse(String courseCode) {
        CourseManager courseManager = sharedContext.getCourseManager();
        String[] affectedEmails = courseManager.removeCourse(courseCode);
        
        if (affectedEmails != null && affectedEmails.length > 0) {
            // First email in the array is the course organiser's email
            String courseOrganiserEmail = affectedEmails[0];
            
            // Send notification to course organiser
            email.sendEmail(
                SharedContext.ADMIN_STAFF_EMAIL,
                courseOrganiserEmail,
                "Course Removed: " + courseCode,
                "Dear Course Organiser,\n\n" +
                "The course with code " + courseCode + " has been removed from the system.\n" +
                "All affected students have been notified of this change."
            );
            
            // Send notifications to affected students (if any)
            for (int i = 1; i < affectedEmails.length; i++) {
                String studentEmail = affectedEmails[i];
                email.sendEmail(
                    SharedContext.ADMIN_STAFF_EMAIL,
                    studentEmail,
                    "Course Removed from Your Timetable: " + courseCode,
                    "Dear Student,\n\n" +
                    "The course with code " + courseCode + " has been removed from the system " +
                    "and has been automatically removed from your timetable.\n" +
                    "Please contact your Personal Tutor if you need to discuss alternative course options."
                );
            }
            
            view.displaySuccess("Course removed successfully and notifications sent to all affected users!");
        } else {
            view.displayError("Failed to remove course. The course may not exist or could not be removed.");
        }
    }

    private void removeFAQItem(FAQSection currentSection) {
        // Display header
        view.displayInfo("=== Remove FAQ Question-Answer Pair ===");
        String email = sharedContext.getCurrentUserEmail();
        String faqSectionTopic = currentSection.getTopic();

        // Get the items in the current section
        List<FAQItem> items = currentSection.getItems();
        if (items.isEmpty()) {
            view.displayError("This section has no questions to remove");
            return;
        }

        // Display items with their IDs
        view.displayInfo("Questions in this section:");
        for (FAQItem item : items) {
            view.displayInfo("[" + item.getId() + "] " + item.getQuestion());
        }

        // Get the question number to remove
        String input = view.getInput("Enter the ID of the question to remove: ");
        try {
            int questionId = Integer.parseInt(input);
            
            // Remove the item using the ID
            boolean removed = currentSection.removeItem(questionId);
            
            if (!removed) {
                // Use CustomLogger instead of Logger
                CustomLogger.getInstance().error(email, "removeFAQItem", faqSectionTopic, "Question ID not found");
                view.displayError("Question ID not found");
                return;
            }
            
            // Use CustomLogger instead of Logger for success logging
            CustomLogger.getInstance().info(email, "removeFAQItem", faqSectionTopic);
            view.displaySuccess("Question removed successfully");
            
            // Check if the section is now empty of questions
            if (currentSection.getItems().isEmpty()) {
                view.displayInfo("This was the last question in this section. Section will be removed and subsections promoted.");
                
                // Get FAQManager from SharedContext to handle subsection promotion
                FAQManager faqManager = sharedContext.getFAQManager();
                
                // Need to add current section to FAQManager's sections if it's not already there
                // FAQManager.removeSection only works if the section is in its sections list
                // We'll clone the FAQManager's sections list to avoid modifying the actual state
                List<FAQSection> managerSections = new ArrayList<>(faqManager.getSections());
                boolean sectionFound = false;
                
                for (FAQSection section : managerSections) {
                    if (section == currentSection) {
                        sectionFound = true;
                        break;
                    }
                }
                
                if (!sectionFound) {
                    // Add section to FAQManager sections for temporary operation
                    faqManager.getSections().add(currentSection);
                }
                
                // Use FAQManager to handle the section promotion logic
                faqManager.removeSection(currentSection);
                
                // Update the actual FAQ if needed
                if (currentSection.getParent() == null) {
                    // Remove section from FAQ's sections list if it's a top-level section
                    List<FAQSection> sections = sharedContext.getFAQ().getSections();
                    sections.remove(currentSection);
                } else {
                    // Remove from parent's subsections list if it's a subsection
                    List<FAQSection> parentSubsections = currentSection.getParent().getSubsections();
                    parentSubsections.remove(currentSection);
                }
                
                view.displayInfo("Empty section removed and subsections promoted");
            }
        } catch (NumberFormatException e) {
            // Use CustomLogger instead of Logger
            CustomLogger.getInstance().error(email, "removeFAQItem", faqSectionTopic, "Invalid question ID format");
            view.displayError("Invalid question ID format");
        }
    }
}