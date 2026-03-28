package controller;

import external.AuthenticationService;
import external.EmailService;
import model.AuthenticatedUser;
import model.CourseManager;
import model.CustomLogger;
import model.SharedContext;
import view.View;

public class StudentController extends Controller {
    private final CourseManager courseManager;
    
    public StudentController(SharedContext sharedContext, View view, AuthenticationService authService, EmailService emailService) {
        super(sharedContext, view, authService, emailService);
        this.courseManager = sharedContext.getCourseManager();
    }

    public void manageTimetable() {
        view.displayInfo("=== Student Timetable Management ===");
        
        while (true) {
            String[] options = {"View Courses", "View Specific Course", "Add Course to Timetable", "Remove Course From Timetable", "View Timetable", "Choose Activity For Course"};
            
            int choice = selectFromMenu(options, "Return to Main Menu");
            
            if (choice == -1) {
                return;
            }
            
            switch (choice) {
                case 0:
                    // View courses
                    new ViewerController(sharedContext, view, auth, email).viewCourses();
                    break;
                case 1:
                    // View specific course
                    String courseCode = view.getInput("Enter the course code: ");
                    new ViewerController(sharedContext, view, auth, email).viewSpecificCourse(courseCode);
                    break;
                case 2:
                    // Add course to timetable
                    addCourseToTimetable();
                    break;
                case 3:
                    // Remove course from timetable
                    removeCourseFromTimetable();
                    break;
                case 4:
                    // View timetable
                    viewTimetable();
                    break;
                case 5:
                    // Choose activity for course
                    chooseActivityForCourse();
                    break;
                default:
                    view.displayError("Invalid option selected");
            }
        }
    }
    
    private void addCourseToTimetable() {
        // Get current user email
        String studentEmail = sharedContext.getCurrentUserEmail();
        
        // Display info message
        view.displayInfo("=== Add Course to Timetable ===");
        
        // Get course code from user
        String courseCode = view.getInput("Enter the course code: ");
        
        // Validate course code
        if (courseCode == null || courseCode.trim().isEmpty()) {
            view.displayError("Course code cannot be empty");
            CustomLogger.getInstance().error(studentEmail, "addCourseToTimetable", "EmptyCourseCode", "Course code cannot be empty");
            return;
        }
        
        // Verify the course exists
        if (!courseManager.hasCourse(courseCode)) {
            view.displayError("Course does not exist in the system");
            CustomLogger.getInstance().error(studentEmail, "addCourseToTimetable", courseCode, "Course does not exist");
            return;
        }
        
        // Add course to student timetable
        boolean success = courseManager.addCourseToStudentTimetable(studentEmail, courseCode);
        
        if (success) {
            CustomLogger.getInstance().info(studentEmail, "addCourseToTimetable", courseCode);
            view.displaySuccess("Course '" + courseCode + "' has been added to your timetable");
            
            // Send email notification to student
            email.sendEmail(
                SharedContext.ADMIN_STAFF_EMAIL,
                studentEmail,
                "Course Added to Your Timetable: " + courseCode,
                "The course " + courseCode + " has been added to your timetable.\n" +
                "Please remember to choose the required tutorials and labs for this course."
            );
        } else {
            CustomLogger.getInstance().error(studentEmail, "addCourseToTimetable", courseCode, "Failed to add course to timetable");
            view.displayError("Failed to add course to timetable. The course may have unrecorded lecture clashes with your existing timetable.");
        }
    }
    
    private void removeCourseFromTimetable() {
        String studentEmail = sharedContext.getCurrentUserEmail();
        
        view.displayInfo("=== Remove Course from Timetable ===");
        
        // First show the current timetable
        String timetable = courseManager.viewTimetable(studentEmail);
        if (timetable == null || timetable.trim().isEmpty()) {
            view.displayInfo("Your timetable is empty");
            return;
        }
        
        view.displayInfo("Your current timetable:");
        view.displayInfo(timetable);
        
        // Get the course code to remove
        String courseCode = view.getInput("Enter the course code to remove: ");
        if (courseCode == null || courseCode.trim().isEmpty()) {
            view.displayError("Course code cannot be empty");
            CustomLogger.getInstance().error(studentEmail, "removeCourseFromTimetable", "EmptyCourseCode", "Course code cannot be empty");
            return;
        }

        // Verify the course exists in the system
        if (!courseManager.hasCourse(courseCode)) {
            view.displayError("Course does not exist in the system");
            CustomLogger.getInstance().error(studentEmail, "removeCourseFromTimetable", courseCode, "Course does not exist");
            return;
        }

        // Remove the course from the student's timetable
        boolean success = courseManager.removeCourseFromStudentTimetable(studentEmail, courseCode);
        if (success) {
            CustomLogger.getInstance().info(studentEmail, "removeCourseFromTimetable", courseCode);
            view.displaySuccess("Course '" + courseCode + "' has been removed from your timetable");
            
            // Send email notification to student
            email.sendEmail(
                SharedContext.ADMIN_STAFF_EMAIL,
                studentEmail,
                "Course Removed from Your Timetable: " + courseCode,
                "The course " + courseCode + " has been removed from your timetable."
            );
        } else {
            CustomLogger.getInstance().error(studentEmail, "removeCourseFromTimetable", courseCode, "Course not in timetable");
            view.displayError("Failed to remove course from timetable. The course may not be in your timetable.");
        }
    }
    
    private void viewTimetable() {
        String studentEmail = sharedContext.getCurrentUserEmail();
        view.displayInfo("=== View Timetable ===");
        
        String timetable = courseManager.viewTimetable(studentEmail);
        if (timetable == null || timetable.trim().isEmpty()) {
            view.displayInfo("Your timetable is empty");
            CustomLogger.getInstance().info(studentEmail, "viewTimetable", "EmptyTimetable");
        } else {
            view.displayInfo(timetable);
            CustomLogger.getInstance().info(studentEmail, "viewTimetable", "ViewSuccess");
        }
    }
    
    private void chooseActivityForCourse() {
        String studentEmail = sharedContext.getCurrentUserEmail();
        
        view.displayInfo("=== Choose Activity for Course ===");
        
        // First show the current timetable
        String timetable = courseManager.viewTimetable(studentEmail);
        if (timetable == null || timetable.trim().isEmpty()) {
            view.displayInfo("Your timetable is empty");
            return;
        }
        
        view.displayInfo("Your current timetable:");
        view.displayInfo(timetable);
        
        // Get course code
        String courseCode = view.getInput("Enter the course code: ");
        if (courseCode == null || courseCode.trim().isEmpty()) {
            view.displayError("Course code cannot be empty");
            CustomLogger.getInstance().error(studentEmail, "chooseActivityForCourse", "EmptyCourseCode", "Course code cannot be empty");
            return;
        }
        
        // Verify the course exists in the system
        if (!courseManager.hasCourse(courseCode)) {
            view.displayError("Course does not exist in the system");
            CustomLogger.getInstance().error(studentEmail, "chooseActivityForCourse", courseCode, "Course does not exist");
            return;
        }

        // Get activity ID
        String activityIdStr = view.getInput("Enter the activity ID to choose: ");
        int activityId;
        try {
            activityId = Integer.parseInt(activityIdStr);
        } catch (NumberFormatException e) {
            view.displayError("Invalid activity ID format");
            CustomLogger.getInstance().error(studentEmail, "chooseActivityForCourse", courseCode, "Invalid activity ID format");
            return;
        }

        // Choose the activity
        boolean success = courseManager.chooseActivityForCourse(studentEmail, courseCode, activityId);
        if (success) {
            CustomLogger.getInstance().info(studentEmail, "chooseActivityForCourse", courseCode + ":" + activityId);
            view.displaySuccess("Activity " + activityId + " has been chosen successfully for course " + courseCode);
        } else {
            CustomLogger.getInstance().error(studentEmail, "chooseActivityForCourse", courseCode + ":" + activityId, "Failed to choose activity");
            view.displayError("Failed to choose activity. Please check that the course is in your timetable and the activity ID is valid.");
        }
    }
}