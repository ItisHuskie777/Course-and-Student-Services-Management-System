package view;

import model.*;

import java.io.PrintWriter;
import java.io.StringWriter;
import java.util.List;
import java.util.Scanner;

public class TextUserInterface implements View {
    private final Scanner scanner = new Scanner(System.in);
    private static final String ANSI_RED = "\u001B[31m";
    private static final String ANSI_GREEN = "\u001B[32m";
    private static final String ANSI_YELLOW = "\u001B[33m";
    private static final String ANSI_RESET = "\u001B[0m";

    @Override
    public String getInput(String prompt) {
        System.out.print(prompt);
        return scanner.nextLine();
    }

    @Override
    public boolean getYesNoInput(String prompt) {
        System.out.println(prompt + " [y/n]");
        String line = scanner.nextLine();
        if (line.equalsIgnoreCase("y") || line.equalsIgnoreCase("yes")) {
            return true;
        } else if (line.equalsIgnoreCase("n") || line.equalsIgnoreCase("no")) {
            return false;
        }
        return Boolean.parseBoolean(line);
    }

    @Override
    public void displayInfo(String text) {
        System.out.println(text);
    }

    @Override
    public void displaySuccess(String text) {
        System.out.println(ANSI_GREEN + text + ANSI_RESET);
    }

    @Override
    public void displayWarning(String text) {
        System.out.println(ANSI_YELLOW + text + ANSI_RESET);
    }

    @Override
    public void displayError(String text) {
        System.out.println(ANSI_RED + text + ANSI_RESET);
    }

    @Override
    public void displayException(Exception e) {
        StringWriter sw = new StringWriter();
        e.printStackTrace(new PrintWriter(sw));
        displayError(sw.toString());
    }

    @Override
    public void displayDivider() {
        System.out.println("-------------------------");
    }

    @Override
    public void displayFAQ(FAQ faq) {
        System.out.println("Frequently Asked Questions");
        displayDivider();
        int i = 0;
        for (FAQSection section : faq.getSections()) {
            System.out.print("[");
            System.out.print(i++);
            System.out.print("] ");
            System.out.println(section.getTopic());
        }
    }

    @Override
    public void displayFAQSection(FAQSection section, String filterCourseCode) {
        // Display the topic of the current section
        System.out.println(section.getTopic());
        displayDivider();
        
        // Track if there are visible items after filtering
        boolean hasVisibleItems = false;
        
        // Iterate through all items in the section
        for (FAQItem item : section.getItems()) {
            // Skip items that don't match the course filter if filtering is active
            if (filterCourseCode != null && !item.hasTag(filterCourseCode)) {
                continue;
            }
            
            hasVisibleItems = true;
            
            // Display question text
            System.out.println(item.getQuestion());
            
            // Display answer with a preceding ">" character as shown in sequence diagram
            System.out.print("> ");
            System.out.println(item.getAnswer());
            
            // Only show course tag if not filtering by course code
            // This aligns with the requirement R14.a where admin staff should see course tags
            if (filterCourseCode == null && item.getCourseTag() != null) {
                System.out.println("Course: " + item.getCourseTag());
            }
            
            // Add blank line between items for better readability
            System.out.println();
        }
        
        // If no items match the filter, inform the user
        if (!hasVisibleItems && filterCourseCode != null) {
            System.out.println("No questions available for course " + filterCourseCode);
        }

        // Show parent topic information if available
        // This helps navigation in the FAQ hierarchy
        if (section.getParent() != null) {
            System.out.println("Parent topic: " + section.getParent().getTopic());
        }
        
        // Display subsections if available (not explicitly shown in sequence diagram
        // but necessary for hierarchy navigation)
        if (!section.getSubsections().isEmpty()) {
            System.out.println("\nSubsections:");
            int i = 0;
            for (FAQSection subsection : section.getSubsections()) {
                System.out.println("[" + i++ + "] " + subsection.getTopic());
            }
        }
    }

    @Override
    public void displayInquiry(Inquiry inquiry) {
        System.out.println("Inquirer: " + inquiry.getInquirerEmail());
        System.out.println("Created at: " + inquiry.getCreatedAt());
        System.out.println("Assigned to: " + (inquiry.getAssignedTo() == null ? "No one" : inquiry.getAssignedTo()));
        System.out.println("Query:");
        System.out.println(inquiry.getContent());
    }


    //TODO where is this going to be used? timetable?
    @Override
    public void displayCourse(Course course) {
        System.out.println("Course Code: " + course.getCourseCode());
        System.out.println("Name: " + course.getName());
        System.out.println("Description: " + course.getDescription());
        System.out.println("Requires Computers:" + course.getRequiresComputers());
        System.out.println("Course Organiser Name: " + course.getCourseOrganiserName());
        System.out.println("Course Organiser Email: " + course.getCourseOrganiserEmail());
        System.out.println("Course Secretary Name: " + course.getCourseSecretaryName());
        System.out.println("Course Secretary Email: " + course.getCourseSecretaryEmail());
        System.out.println("Required Tutorials: " + course.getRequiredTutorials());
        System.out.println("Required Labs: " + course.getRequiredLabs());

    }
}
