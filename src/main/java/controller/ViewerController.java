package controller;

import external.AuthenticationService;
import external.EmailService;
import model.AuthenticatedUser;
import model.CourseManager;
import model.FAQ;
import model.FAQItem;
import model.FAQSection;
import model.SharedContext;
import view.View;
import java.util.List;

public class ViewerController extends Controller {
    private final CourseManager courseManager;
    
    public ViewerController(SharedContext sharedContext, View view, AuthenticationService authService, EmailService emailService) {
        super(sharedContext, view, authService, emailService);
        this.courseManager = sharedContext.getCourseManager();
    }
    
    public void viewCourses() {
        if (courseManager == null) {
            view.displayInfo("No courses available in the system.");
            return;
        }
        // Get courses information from the CourseManager
        String coursesInfo = courseManager.viewCourses();
        if (coursesInfo == null || coursesInfo.trim().isEmpty()) {
            view.displayInfo("No courses available in the system.");
        } else {
            // Pass the info to the view
            view.displayInfo(coursesInfo);
        }
    }
    
    public void viewSpecificCourse(String courseCode) {
        if (courseManager == null) {
            view.displayError("Course management system is not initialised.");
            return;
        }
        
        if (courseCode == null || courseCode.trim().isEmpty()) {
            view.displayError("Course code cannot be empty.");
            return;
        }

        // Get course details from the CourseManager
        String courseDetails = courseManager.viewCourse(courseCode);
        if (courseDetails.isEmpty()) {
            view.displayError("Course not found or invalid course code.");
        } else {
            view.displayInfo(courseDetails);
        }
    }
} 