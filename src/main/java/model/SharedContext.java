package model;

import java.util.*;
import view.View;
import view.TextUserInterface;

public class SharedContext {
    public static final String ADMIN_STAFF_EMAIL = "inquiries@hindeburg.ac.nz";
    public User currentUser;

    public final List<Inquiry> inquiries;
    public final FAQ faq;
    private CourseManager courseManager;
    private FAQManager faqManager;
    private final View view;
    

    /**
     * Constructor used for testing purposes.
     * Creates a SharedContext with a default TextUserInterface.
     */
    public SharedContext() {
        this(new TextUserInterface());
    }

    public SharedContext(View view) {
        this.currentUser = new Guest();
        this.inquiries = new ArrayList<>();
        this.faq = new FAQ();
        this.view = view;
        this.faqManager = new FAQManager(view);
        
        // Initialize FAQManager with existing FAQ sections
        this.faqManager.initializeFromFAQ(this.faq);
        
        if (view instanceof TextUserInterface) {
            this.courseManager = new CourseManager((TextUserInterface) view);
        } else {
            throw new IllegalArgumentException("View must be an instance of TextUserInterface");
        }
    }

    public FAQ getFAQ() {
        return faq;
    }

    public FAQManager getFAQManager() {
        return faqManager;
    }

    public CourseManager getCourseManager() {
        return courseManager;
    }
    
    public void setCourseManager(CourseManager courseManager) {
        this.courseManager = courseManager;
    }
    
    public String getCurrentUserRole() {
        if (currentUser instanceof AuthenticatedUser) {
            return ((AuthenticatedUser) currentUser).getRole();
        }
        return "Guest";
    }
    
    public String getCurrentUserEmail() {
        if (currentUser instanceof AuthenticatedUser) {
            return ((AuthenticatedUser) currentUser).getEmail();
        }else{
            throw new IllegalStateException("Current user is not an authenticated user");
        }
    }
    
    // Static method used by CourseManager for logging - renamed to avoid duplicate method
    public static String getLoggingUserEmail() {
        // This static method is used for logging purposes
        // In a real application, this would not be implemented this way
        // It should use a proper session management system
        return "current.user@example.com";
    }
}
