package controller;

import external.AuthenticationService;
import external.EmailService;
import model.AuthenticatedUser;
import model.CustomLogger;
import model.Inquiry;
import model.SharedContext;
import view.View;

import java.util.ArrayList;
import java.util.List;

public class TeachingStaffController extends StaffController {
    public TeachingStaffController(SharedContext sharedContext, View view, AuthenticationService auth, EmailService email) {
        super(sharedContext, view, auth, email);
    }

    public void manageReceivedInquiries() {
        view.displayInfo("=== Manage Assigned Inquiries ===");
        
        // Get current user's email
        String userEmail = ((AuthenticatedUser) sharedContext.currentUser).getEmail();
        
        // Filter inquiries assigned to the current teaching staff
        List<Inquiry> assignedInquiries = new ArrayList<>();
        for (Inquiry inquiry : sharedContext.inquiries) {
            if (userEmail.equals(inquiry.getAssignedTo())) {
                assignedInquiries.add(inquiry);
            }
        }
        
        // Check if there are any assigned inquiries
        if (assignedInquiries.isEmpty()) {
            view.displayInfo("You have no assigned inquiries to handle.");
            CustomLogger.getInstance().info(userEmail, "manageReceivedInquiries", "NoInquiriesFound");
            return;
        }
        
        // Get inquiry titles for the menu
        String[] inquiryTitles = getInquiryTitles(assignedInquiries);
        CustomLogger.getInstance().info(userEmail, "manageReceivedInquiries", "InquiriesFound:" + assignedInquiries.size());

        while (true) {
            view.displayInfo("Your assigned inquiries:");
            int selection = selectFromMenu(inquiryTitles, "Back to main menu");
            
            // Exit if user selects back option
            if (selection == -1) {
                return;
            }
            
            // Handle the selected inquiry
            Inquiry selectedInquiry = assignedInquiries.get(selection);
            
            // Display inquiry details
            view.displayDivider();
            view.displayInfo("INQUIRY DETAILS:");
            view.displayInquiry(selectedInquiry);
            view.displayDivider();
            
            // Show options for the selected inquiry
            String[] followUpOptions = { "Respond to inquiry" };
            int followUpSelection = selectFromMenu(followUpOptions, "Back to assigned inquiries");

            if (followUpSelection == -1) {
                // Go back to list of inquiries
                continue;
            } else if (followUpOptions[followUpSelection].equals("Respond to inquiry")) {
                // Log that user is responding to an inquiry
                CustomLogger.getInstance().info(userEmail, "respondToInquiry", "Inquiry:" + selectedInquiry.getSubject());
                
                // Respond to the inquiry
                respondToInquiry(selectedInquiry);
                
                // Update the assigned inquiries list after responding
                assignedInquiries.remove(selectedInquiry);
                
                // Check if there are any more assigned inquiries
                if (assignedInquiries.isEmpty()) {
                    view.displayInfo("You have no more assigned inquiries to handle.");
                    return;
                }
                
                // Update inquiry titles
                inquiryTitles = getInquiryTitles(assignedInquiries);
            }
        }
    }
    
    @Override
    protected void respondToInquiry(Inquiry inquiry) {
        String userEmail = ((AuthenticatedUser) sharedContext.currentUser).getEmail();
        
        // Get response details
        view.displayInfo("=== Respond to Inquiry ===");
        String subject = view.getInput("Enter response subject: ");
        
        // Validate subject
        if (subject.trim().isEmpty()) {
            view.displayWarning("Subject is empty. Using default: 'Re: " + inquiry.getSubject() + "'");
            subject = "Re: " + inquiry.getSubject();
        }
        
        // Get response content
        String response = view.getInput("Enter your response:\n");
        
        // Validate response
        if (response.trim().isEmpty()) {
            view.displayError("Response content cannot be empty");
            CustomLogger.getInstance().error(userEmail, "respondToInquiry", inquiry.getSubject(), "Empty response content");
            return;
        }
        
        // Send email response
        int emailStatus = email.sendEmail(userEmail, inquiry.getInquirerEmail(), subject, response);
        
        if (emailStatus == EmailService.STATUS_SUCCESS) {
            // Remove the inquiry from the system as it's been answered
            sharedContext.inquiries.remove(inquiry);
            
            // Log success
            CustomLogger.getInstance().info(userEmail, "respondToInquiry", "Success:" + inquiry.getSubject());
            
            // Notify user
            view.displaySuccess("Your response has been sent to " + inquiry.getInquirerEmail());
        } else {
            // Log failure with status code
            CustomLogger.getInstance().error(userEmail, "respondToInquiry", inquiry.getSubject(), 
                                          "Failed to send email response (Status: " + emailStatus + ")");
            
            // Notify user with more specific error message
            String errorMessage = "Failed to send email response.";
            
            if (emailStatus == EmailService.STATUS_INVALID_SENDER_EMAIL) {
                errorMessage += " Your email address appears to be invalid.";
            } else if (emailStatus == EmailService.STATUS_INVALID_RECIPIENT_EMAIL) {
                errorMessage += " The recipient email address appears to be invalid.";
            }
            
            errorMessage += " The inquiry remains in your list.";
            view.displayError(errorMessage);
        }
    }
}
