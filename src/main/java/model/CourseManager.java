package model;

import view.TextUserInterface;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.DayOfWeek;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.time.LocalDateTime;
import org.tinylog.Logger;
import model.CustomLogger;

public class CourseManager {
    // The field types are List and Map (interfaces), not ArrayList and HashMap (implementations).
    //This allows flexibility to change the underlying implementation in the future (for example, replacing ArrayList with LinkedList)
    // without affecting the rest of the code.
    private final List<Course> courses;
    private final Map<String, Timetable> studentTimetables;   // Map, key is student email, value is student timetable
    private final TextUserInterface view;

    public CourseManager(TextUserInterface view){
        this.view = view;
        this.courses = new ArrayList<>();
        this.studentTimetables = new HashMap<>();
    }

    //Checks if the course code is alphanumeric.
    private boolean checkCourseCode(String courseCode) {
        if (courseCode == null || courseCode.isEmpty()) {
            return false;
        }

        // Check if all characters in the course code are alphanumeric
        for (char c : courseCode.toCharArray()) {
            if (!Character.isLetterOrDigit(c)) {
                return false;
            }
        }
        return true;
    }

    // Helper method to check if a string has content
    private boolean hasActivityContent(String text) {
        return !text.trim().isEmpty();
    }

    // Helper method to process a single activity entry
    private void addActivityProcess(Course course, String activityEntry) {
        if (activityEntry == null || activityEntry.trim().isEmpty()) {
            return; // Skip empty entries
        }

        try {
            String[] activityDetails = activityEntry.trim().split(",");
            if (activityDetails.length >= 8) { // All activity types need at least 8 elements
                try {
                    int activityId = Integer.parseInt(activityDetails[0].trim());
                    String activityType = activityDetails[1].trim();
                    LocalDate startDate = LocalDate.parse(activityDetails[2].trim());
                    LocalTime startTime = LocalTime.parse(activityDetails[3].trim());
                    LocalDate endDate = LocalDate.parse(activityDetails[4].trim());
                    LocalTime endTime = LocalTime.parse(activityDetails[5].trim());
                    String location = activityDetails[6].trim();
                    DayOfWeek day = DayOfWeek.valueOf(activityDetails[7].trim().toUpperCase());

                    boolean recorded = false;
                    int capacity = 0;

                    if (activityType.equalsIgnoreCase("LECTURE") && activityDetails.length > 8) {
                        recorded = Boolean.parseBoolean(activityDetails[8].trim());
                    } else if ((activityType.equalsIgnoreCase("TUTORIAL") ||
                            activityType.equalsIgnoreCase("LAB")) &&
                            activityDetails.length > 8) {
                        capacity = Integer.parseInt(activityDetails[8].trim());
                        // Add a reasonable limit for capacity
                        if (capacity < 0) capacity = 0;
                        if (capacity > 500) capacity = 500;
                    }

                    // Add activity through course object
                    course.addActivity(activityId, activityType, startDate, startTime,
                            endDate, endTime, location, day, recorded, capacity);
                } catch (Exception e) {
                    CustomLogger.getInstance().error("Failed to process activity entry: " + activityEntry + " - " + e.getMessage());
                    throw e; // Rethrow to be caught by the calling method
                }
            } else {
                CustomLogger.getInstance().error("Invalid activity format (insufficient fields): " + activityEntry);
                throw new IllegalArgumentException("Activity entry does not have enough fields: " + activityEntry);
            }
        } catch (Exception e) {
            CustomLogger.getInstance().error("Failed to process activity entry: " + activityEntry + " - " + e.getMessage());
            throw new IllegalArgumentException("Failed to process activity: " + e.getMessage(), e);
        }
    }

    private void appendCourseDetails(StringBuilder courseDetails, Course course) {
        // Append course details
        courseDetails.append("Course Code: ").append(course.getCourseCode()).append("\n");
        courseDetails.append("Name: ").append(course.getName()).append("\n");
        courseDetails.append("Description: ").append(course.getDescription()).append("\n");
        courseDetails.append("Requires Computers: ").append(course.getRequiresComputers()).append("\n");
        courseDetails.append("Course Organiser: ").append(course.getCourseOrganiserName())
                .append(" (").append(course.getCourseOrganiserEmail()).append(")\n");
        courseDetails.append("Course Secretary: ").append(course.getCourseSecretaryName())
                .append(" (").append(course.getCourseSecretaryEmail()).append(")\n");
        courseDetails.append("Required Tutorials: ").append(course.getRequiredTutorials()).append("\n");
        courseDetails.append("Required Labs: ").append(course.getRequiredLabs()).append("\n\n");


    }

    private void appendCourseActivities(StringBuilder courseDetails, Course course) {
        // Add timetable information as text format
        courseDetails.append("=== Course Timetable ===\n");
        List<Activity> activities = course.getActivities();
        if (activities.isEmpty()) {
            courseDetails.append("No activities scheduled for this course.\n");
        } else {
            for (Activity activity : activities) {
                courseDetails.append("Activity ID: ").append(activity.getId()).append("\n");
                courseDetails.append("Type: ").append(activity.getType()).append("\n");
                courseDetails.append("Day: ").append(activity.getDay()).append("\n");
                courseDetails.append("Start: ").append(activity.getStartDate()).append(" ")
                        .append(activity.getStartTime()).append("\n");
                courseDetails.append("End: ").append(activity.getEndDate()).append(" ")
                        .append(activity.getEndTime()).append("\n");
                courseDetails.append("Location: ").append(activity.getLocation()).append("\n\n");
            }
        }
    }


    public boolean addCourse(String code, String name, String description, boolean requiresComputers,
                             String COName, String COEmail,
                             String CSName, String CSEmail,
                             int reqTutorials, int reqLabs, String email) {

        // Store course information in variables for logging
        String courseInfo = code + "," + name + "," + description + "," + requiresComputers + "," +
                COName + "," + COEmail + "," + CSName + "," + CSEmail + "," +
                reqTutorials + "," + reqLabs;

        // Create log message base that will be reused
        String logMessageBase = System.currentTimeMillis() + "," + email + ",addCourse," +
                courseInfo + ",";

        // Check if required course info is provided
        if (code == null || code.isEmpty() || name == null || name.isEmpty() ||
                description == null || description.isEmpty() || COName == null || COName.isEmpty() ||
                COEmail == null || COEmail.isEmpty() || CSName == null || CSName.isEmpty() ||
                CSEmail == null || CSEmail.isEmpty() || reqTutorials < 0 || reqLabs < 0) {

            String logMessage = logMessageBase + "FAILURE" + "(Error: Required course info not provided)";
            CustomLogger.getInstance().error(logMessage);
            view.displayError("Required course info not provided");
            return false;
        }

        // Check whether the courseCode is invalid
        boolean courseCodeValid = checkCourseCode(code);
        if (!courseCodeValid) {
            String logMessage = logMessageBase + "FAILURE" + "(Error: Provided courseCode is invalid)";
            CustomLogger.getInstance().error(logMessage);
            view.displayError("Provided courseCode is invalid");
            return false;
        }

        // Check if the course code already exists
        boolean hasCode = courses.stream().anyMatch(course -> course.getCourseCode().equals(code));
        if (hasCode) {
            String logMessage = logMessageBase + "FAILURE" + "(Error: Course with that code already exists)";
            CustomLogger.getInstance().error(logMessage);
            view.displayError("Course with that code already exists");
            return false;
        }

        // Display activity information prompt
        view.displayInfo("=== Add Course - Activities===");

        // Create new course
        Course newCourse = new Course(code, name, description, requiresComputers,
                COName, COEmail, CSName, CSEmail, reqTutorials, reqLabs);

        boolean addMoreActivities = true;
        while (addMoreActivities) {
            try {
                // Get and validate activity ID
                String activityIdStr = view.getInput("Enter activity ID: ");
                int activityId;
                try {
                    activityId = Integer.parseInt(activityIdStr);
                    if (activityId <= 0) {
                        view.displayError("Activity ID must be a positive number");
                        continue;
                    }
                } catch (NumberFormatException e) {
                    view.displayError("Invalid activity ID format. Please enter a number");
                    continue;
                }

                // Get and validate activity type
                String activityType = view.getInput("Enter activity type (LECTURE/TUTORIAL/LAB): ").toUpperCase();
                if (!activityType.matches("LECTURE|TUTORIAL|LAB")) {
                    view.displayError("Invalid activity type. Must be LECTURE, TUTORIAL, or LAB");
                    continue;
                }

                // Get and validate start date
                String startDateStr = view.getInput("Enter start date (YYYY-MM-DD): ");
                LocalDate startDate;
                try {
                    startDate = LocalDate.parse(startDateStr);
                } catch (Exception e) {
                    view.displayError("Invalid date format. Please use YYYY-MM-DD");
                    continue;
                }

                // Get and validate start time
                String startTimeStr = view.getInput("Enter start time (HH:mm): ");
                LocalTime startTime;
                try {
                    startTime = LocalTime.parse(startTimeStr);
                } catch (Exception e) {
                    view.displayError("Invalid time format. Please use HH:mm");
                    continue;
                }

                // Get and validate end date
                String endDateStr = view.getInput("Enter end date (YYYY-MM-DD): ");
                LocalDate endDate;
                try {
                    endDate = LocalDate.parse(endDateStr);
                    if (endDate.isBefore(startDate)) {
                        view.displayError("End date cannot be before start date");
                        continue;
                    }
                } catch (Exception e) {
                    view.displayError("Invalid date format. Please use YYYY-MM-DD");
                    continue;
                }

                // Get and validate end time
                String endTimeStr = view.getInput("Enter end time (HH:mm): ");
                LocalTime endTime;
                try {
                    endTime = LocalTime.parse(endTimeStr);
                    if (endDate.equals(startDate) && endTime.isBefore(startTime)) {
                        view.displayError("End time cannot be before start time on the same day");
                        continue;
                    }
                } catch (Exception e) {
                    view.displayError("Invalid time format. Please use HH:mm");
                    continue;
                }

                // Get and validate location
                String location = view.getInput("Enter location: ");
                if (location.trim().isEmpty()) {
                    view.displayError("Location cannot be empty");
                    continue;
                }

                // Get and validate day of week
                String dayStr = view.getInput("Enter day of week (e.g., MONDAY, TUESDAY): ").toUpperCase();
                DayOfWeek day;
                try {
                    day = DayOfWeek.valueOf(dayStr);
                } catch (IllegalArgumentException e) {
                    view.displayError("Invalid day of week. Please enter a valid day (e.g., MONDAY)");
                    continue;
                }

                // Get additional information based on activity type
                boolean recorded = false;
                int capacity = 0;

                if (activityType.equals("LECTURE")) {
                    String recordedStr = view.getInput("Is this lecture recorded? (true/false): ");
                    try {
                        recorded = Boolean.parseBoolean(recordedStr);
                    } catch (Exception e) {
                        view.displayError("Invalid input. Please enter true or false");
                        continue;
                    }
                } else if (activityType.equals("TUTORIAL") || activityType.equals("LAB")) {
                    String capacityStr = view.getInput("Enter capacity (1-500): ");
                    try {
                        capacity = Integer.parseInt(capacityStr);
                        if (capacity < 1 || capacity > 500) {
                            view.displayError("Capacity must be between 1 and 500");
                            continue;
                        }
                    } catch (NumberFormatException e) {
                        view.displayError("Invalid capacity format. Please enter a number");
                        continue;
                    }
                }

                // Add activity to course
                try {
                    newCourse.addActivity(activityId, activityType, startDate, startTime,
                            endDate, endTime, location, day, recorded, capacity);
                    view.displaySuccess("Activity added successfully");
                } catch (Exception e) {
                    view.displayError("Failed to add activity: " + e.getMessage());
                    continue;
                }

                // Ask if user wants to add another activity
                String addMore = view.getInput("Do you want to add another activity? (true/false): ");
                try {
                    addMoreActivities = Boolean.parseBoolean(addMore);
                } catch (Exception e) {
                    view.displayError("Invalid input. Please enter true or false");
                    addMoreActivities = true;  // Continue the loop if invalid input
                }

            } catch (Exception e) {
                Logger.error("Unexpected error while adding activity: " + e.getMessage());
                view.displayError("An unexpected error occurred. Please try again");
            }
        }

        // Add the course to the list
        courses.add(newCourse);

        // Log success information
        String successMessage = logMessageBase + "SUCCESS (New course added)";
        CustomLogger.getInstance().info(successMessage);

        // Display success message
        view.displaySuccess("Course has been successfully created");
        return true;
    }


    public boolean hasCourse(String courseCode) {  // TODO (CL)- changed it to public because of AdminStaffContrller
        //Checking that the entered code matches an existing course
        boolean result = false;

        for (Course course : courses) {
            if (course.hasCode(courseCode)) {
                result = true;
                break;
            }
        }

        return result;
    }

    public String viewCourses() {
        StringBuilder courseList = new StringBuilder();
        courseList.append("=== List of All Courses ===\n");

        if (courses.isEmpty()) {
            courseList.append("No courses available in the system.\n");
            return courseList.toString();
        }

        // Format each course as "courseCode : courseName"
        for (Course course : courses) {
            courseList.append(course.getCourseCode())
                    .append(" : ")
                    .append(course.getName())
                    .append("\n");
        }

        return courseList.toString();
    }

    // finds the course with the matching course code
    // returns detailed information including course details and timetable as per requirement R20
    public String viewCourse(String code) {
        // Get current user email from context for logging
        String email = SharedContext.getLoggingUserEmail();

        // Create log message base that will be reused
        String logMessageBase = System.currentTimeMillis() + "," + email + ",viewCourse," + code + ",";

        // Validate course code
        if (!checkCourseCode(code)) {
            String logMessage = logMessageBase + "FAILURE:" + " (Error: Course code must be alphanumeric)";
            CustomLogger.getInstance().error(logMessage);
            view.displayError("Provided courseCode is invalid");
            return "";
        }

        //hasCode check
        // Check if the course code already exists
        //TODO (CL) -  为什么这边老是有targetCode的check
        boolean hasCode = false;
        for (Course course : courses) {
            hasCode = course.getCourseCode().equals(code);
            if (hasCode) {
                break;
            }
        }
        if (!hasCode) {
            String logMessage = logMessageBase + "FAILURE:" + " (Error: Course with that code does not exist)";
            CustomLogger.getInstance().error(logMessage);
            view.displayError("Course with that code already exists");
            return "";
        }

        // Get course details and activities
        StringBuilder fullCourseDetails = new StringBuilder();
        fullCourseDetails.append("=== Course Details ===\n");

        // Find the course with the matching code
        Course course = null;
        for (Course c : courses) {
            if (c.getCourseCode().equals(code)) {
                course = c;
                break;
            }
        }

        // Append course details
        appendCourseDetails(fullCourseDetails, course);
        // Add timetable information as text format
        appendCourseActivities(fullCourseDetails, course);
        // Log successful view
        String logMessage = logMessageBase + "SUCCESS (Course details viewed)";
        CustomLogger.getInstance().info(logMessage);

        return fullCourseDetails.toString();
    }

    public String[] removeCourse(String courseCode) {     //TODO (CL) - removeCourse NEEDS TO BE CHANGED!!!
        // Get current user email from context for logging
        String email = SharedContext.getLoggingUserEmail();

        // Create log message base
        String logMessageBase = System.currentTimeMillis() + "," + email + ",removeCourse," + courseCode + ",";

        // Check if there are any courses in the system
        if (courses.isEmpty()) {
            String logMessage = logMessageBase + "FAILURE:" + " (Error: No courses exist in the system)";
            CustomLogger.getInstance().error(logMessage);
            view.displayError("There are no courses in the system to remove");
            return new String[0];
        }

        // Check whether the courseCode is invalid
        boolean courseCodeValid = checkCourseCode(courseCode);
        if (!courseCodeValid) {
            String logMessage = logMessageBase + "FAILURE:" + " (Error: Course code must be alphanumeric)";
            CustomLogger.getInstance().error(logMessage);
            view.displayError("Provided courseCode is invalid");
            return new String[0];
        }

        // Check if the course code exists
        boolean hasCode = false;
        Course courseToRemove = null;
        for (Course course : courses) {
            if (course.getCourseCode().equals(courseCode)) {
                hasCode = true;
                courseToRemove = course;
                break;
            }
        }

        if (!hasCode) {
            String logMessage = logMessageBase + "FAILURE:" + " (Error: Course with that code does not exist)";
            CustomLogger.getInstance().error(logMessage);
            view.displayError("Course with that code does not exist");
            return new String[0]; // Return empty array on failure
        }

        // Get list of students who have this course in their timetable
        List<String> affectedStudents = new ArrayList<>();
        // Find students with this course in their timetable
        for (Map.Entry<String, Timetable> entry : studentTimetables.entrySet()) {
            String studentEmail = entry.getKey();
            Timetable timetable = entry.getValue();

            if (timetable.hasSlotsForCourse(courseCode)) {
                affectedStudents.add(studentEmail);
            }
        }

        // Remove course from all student timetables
        for (String studentEmail : affectedStudents) {
            Timetable timetable = studentTimetables.get(studentEmail);
            if (timetable != null) {
                timetable.removeSlotsForCourse(courseCode);
            }
        }

        // Remove the course from the system
        courses.remove(courseToRemove);

        // Get course organiser email for notification
        String courseOrganiserEmail = courseToRemove.getCourseOrganiserEmail();

        // Prepare email notifications
        List<String> emailsToSend = new ArrayList<>();
        emailsToSend.add(courseOrganiserEmail); // Add course organiser
        emailsToSend.addAll(affectedStudents); // Add affected students

        // Log successful removal
        String logMessage = logMessageBase + "SUCCESS (Course removed and notifications prepared)";
        CustomLogger.getInstance().info(logMessage);

        // Return array of emails to notify
        return emailsToSend.toArray(new String[0]);
    }

    public boolean addCourseToStudentTimetable(String studentEmail, String courseCode) {
        long currentTime = System.currentTimeMillis();
        // Create log message base
        String logMessageBase = System.currentTimeMillis() + "," + studentEmail + ",addCoursetoStudentTimetable," + studentEmail + "," + courseCode + ",";

        System.out.println("addCourseToStudentTimetable called with email=" + studentEmail + ", code=" + courseCode);

        //hasCourse check
        boolean courseExists = hasCourse(courseCode);
        System.out.println("hasCourse check result: " + courseExists);

        // hasCode check
        boolean hasCode = false;
        for (Course course : courses) {
            if (course.hasCode(courseCode)) {
                hasCode = true;
                break;
            }
        }
        System.out.println("hasCode check result: " + hasCode);

        if (!hasCode) {
            String logMessage = logMessageBase + "FAILURE:" + " (Error: Incorrect course code provided)";
            CustomLogger.getInstance().error(logMessage);
            view.displayError("Incorrect course code");
            return false;
        }

        // Find target course object (Find corresponding course object in system according to courseCode)
        Course targetCourse = null;
        for (Course course : courses) {
            if (course.getCourseCode().equals(courseCode)) {
                targetCourse = course;
                break;
            }
        }
        System.out.println("Found target course: " + (targetCourse != null ? targetCourse.getCourseCode() : "null"));

        assert targetCourse != null;  //getActivitiesAsString() may cause null pointer exception if targetCourse is null
        String activities = targetCourse.getActivitiesAsString();
        System.out.println("Got activities string, length: " + (activities != null ? activities.length() : "null"));

        // Check if timetable exists for student, otherwise create new one
        Timetable timetable = getTimetable(studentEmail);
        boolean hasEmail = (timetable != null);
        System.out.println("Timetable exists for student: " + hasEmail);

        if (!hasEmail) {
            timetable = new Timetable(studentEmail);
            studentTimetables.put(studentEmail, timetable);
            System.out.println("Created new timetable for student");
        }


        // Check if the course is already in the student's timetable
        boolean existsInTimetable = timetable.hasSlotsForCourse(courseCode);

        if (existsInTimetable) {
            String logMessage = logMessageBase + "FAILURE:" + " (Error: Course already exists in student's timetable)";
            CustomLogger.getInstance().error(logMessage);
            view.displayError("Course '" + courseCode + "' already exists in your timetable");
            return false;
        }

        // Process each activity and check for conflicts
        List<Activity> courseActivities = targetCourse.getActivities();
        System.out.println("Number of activities to process: " + courseActivities.size());

        boolean hasConflict = false;
        for (Activity activity : courseActivities) {
            // Check for time
            String[] conflictingCourseCodeAndActivityId = timetable.checkConflicts(
                    activity.getStartDate(),
                    activity.getStartTime(),
                    activity.getEndDate(),
                    activity.getEndTime()
            );

            if (conflictingCourseCodeAndActivityId != null) {
                hasConflict = true;
                System.out.println("Found conflict with course: " +
                        conflictingCourseCodeAndActivityId[0] +
                        ", activity: " + conflictingCourseCodeAndActivityId[1]);

                // Check if the conflict is with an unrecorded lecture
                boolean unrecordedLecture1 = false;
                boolean unrecordedLecture2 = false;

                // Check first if the current activity is an unrecorded lecture
                if (activity.getType().equalsIgnoreCase("LECTURE")) {
                    unrecordedLecture1 = targetCourse.isUnrecordedLecture(activity.getId());
                }
                // Check if the conflicting activity is an unrecorded lecture
                Course conflictingCourse = null;
                for (Course c : courses) {
                    if (c.getCourseCode().equals(conflictingCourseCodeAndActivityId[0])) {
                        conflictingCourse = c;
                        break;
                    }
                }

                if (conflictingCourse != null) {
                    int conflictingActivityId = Integer.parseInt(conflictingCourseCodeAndActivityId[1]);
                    unrecordedLecture2 = conflictingCourse.isUnrecordedLecture(conflictingActivityId);
                }

                System.out.println("Unrecorded lecture 1: " + unrecordedLecture1 +
                        ", Unrecorded lecture 2: " + unrecordedLecture2);

                // If at least one unrecorded lecture exists, log error and return false
                if (unrecordedLecture1 || unrecordedLecture2) {
                    // Get logger instance
                    String logMessage = logMessageBase + "FAILURE:" + " (Error: at least one clash with an unrecorded lecture )";
                    CustomLogger.getInstance().error(logMessage);
                    view.displayError("You have at least one clash with an unrecorded lecture. The course cannot be added to your timetable");
                    return false;
                } else {
                    // Otherwise it's just a warning for regular activity clash
                    String logMessage = logMessageBase + "FAILURE:" + " (Warning: at least one clash with another activity)";
                    CustomLogger.getInstance().error(logMessage);
                    view.displayWarning("You have at least one clash with another activity");
                }
            }
        }

        view.displayInfo("Adding activities to timetable");
        // Add all activities to the timetable
        for (Activity activity : courseActivities) {
            timetable.addTimeSlot(
                    courseCode,
                    activity.getDay(),
                    activity.getStartDate(),
                    activity.getStartTime(),
                    activity.getEndDate(),
                    activity.getEndTime(),
                    activity.getId(),
                    activity.getLocation()
            );
        }

        // Check chosen tutorials
        boolean tutorialsChosen = checkChosenTutorials(courseCode, timetable);
        int requiredTutorials = targetCourse.getRequiredTutorials();
        System.out.println("Tutorials chosen: " + tutorialsChosen +
                ", Required tutorials: " + requiredTutorials);

        if (requiredTutorials > 0) {
            // Log warning if tutorials are required but not chosen
            String logMessage = logMessageBase + "FAILURE:" + " (Warning: number of required tutorials *" + requiredTutorials + "* not yet chosen)";
            CustomLogger.getInstance().error(logMessage);
            view.displayWarning("You have to choose *" + requiredTutorials + "* tutorials for this course");
        }

        // Check chosen labs
        boolean labsChosen = checkChosenLabs(courseCode, timetable);
        int requiredLabs = targetCourse.getRequiredLabs();
        System.out.println("Labs chosen: " + labsChosen +
                ", Required labs: " + requiredLabs);

        if (requiredLabs > 0) {
            // Log warning if labs are required but not chosen
            String logMessage = logMessageBase + "FAILURE:" + " (Warning: number of required labs *" + requiredLabs + "* not yet chosen)";
            CustomLogger.getInstance().error(logMessage);
            view.displayWarning("You have to choose *" + requiredLabs + "* labs for this course");
        }

        // Log success
        String logMessage = logMessageBase + "SUCCESS";
        CustomLogger.getInstance().info(logMessage);
        view.displaySuccess("The course was successfully added to your timetable");
        System.out.println("Successfully added course to timetable");

        return true;
    }

    // Check if required tutorials are selected for a course
    private boolean checkChosenTutorials(String courseCode, Timetable timetable) {
        // Find the course
        Course course = null;
        for (Course c : courses) {
            if (c.getCourseCode().equals(courseCode)) {
                course = c;
                break;
            }
        }

        if (course == null) {
            return false;
        }

        int requiredTutorials = course.getRequiredTutorials();
        if (requiredTutorials == 0) {
            return true; // No tutorials required
        }

        // Count the chosen tutorials in the timetable
        int chosenTutorials = 0;
        List<Activity> activities = course.getActivities();

        // Get all timeSlots from the timetable that match this course
        for (TimeSlot slot : timetable.getTimeSlots()) {
            if (slot.hasCourseCode(courseCode) && slot.isChosen()) {
                // Find the activity associated with this timeSlot
                for (Activity activity : activities) {
                    if (activity.hasId(slot.activityId) && activity.getType().equalsIgnoreCase("TUTORIAL")) {
                        chosenTutorials++;
                        break;
                    }
                }
            }
        }

        return chosenTutorials >= requiredTutorials;
    }

    // Check if required labs are selected for a course
    private boolean checkChosenLabs(String courseCode, Timetable timetable) {
        // Find the course
        Course course = null;
        for (Course c : courses) {
            if (c.getCourseCode().equals(courseCode)) {
                course = c;
                break;
            }
        }

        if (course == null) {
            return false;
        }

        int requiredLabs = course.getRequiredLabs();
        if (requiredLabs == 0) {
            return true; // No labs required
        }

        // Count the chosen labs in the timetable
        int chosenLabs = 0;
        List<Activity> activities = course.getActivities();

        // Get all timeSlots from the timetable that match this course
        for (TimeSlot slot : timetable.getTimeSlots()) {
            if (slot.hasCourseCode(courseCode) && slot.isChosen()) {
                // Find the activity associated with this timeSlot
                for (Activity activity : activities) {
                    if (activity.hasId(slot.activityId) && activity.getType().equalsIgnoreCase("LAB")) {
                        chosenLabs++;
                        break;
                    }
                }
            }
        }

        return chosenLabs >= requiredLabs;
    }

    // Get a student's timetable
    private Timetable getTimetable(String studentEmail) {
        for (Map.Entry<String, Timetable> entry : studentTimetables.entrySet()) {
            if (entry.getValue().hasStudentEmail(studentEmail)) {
                return entry.getValue();
            }
        }
        return null;
    }

    /**
     * Allows a student to choose a specific activity for a course
     * @param studentEmail The email of the student
     * @param courseCode The course code
     * @param activityId The ID of the activity to choose
     * @return true if the activity was successfully chosen, false otherwise
     */
    public boolean chooseActivityForCourse(String studentEmail, String courseCode, int activityId) {
        // Get current time for logging
        long currentTime = System.currentTimeMillis();

        // Create log message base
        String logMessageBase = currentTime + "," + studentEmail + ",chooseActivityForCourse," + courseCode + "," + activityId + ",";

        // Check if the course code exists
        boolean hasCode = false;
        for (Course course : courses) {
            if (course.hasCode(courseCode)) {
                hasCode = true;
                break;
            }
        }

        if (!hasCode) {
            // Log failure and display error
            String logMessage = logMessageBase + "FAILURE:" + " (Error: Course with that code does not exist)";
            CustomLogger.getInstance().error(logMessage);
            view.displayError("Course with that code does not exist");
            return false;
        }

        // Get the student's timetable
        Timetable timetable = getTimetable(studentEmail);
        if (timetable == null) {
            // Log failure and display error
            String logMessage = logMessageBase + "FAILURE:" + " (Error: No timetable found for student)";
            CustomLogger.getInstance().error(logMessage);
            view.displayError("No timetable found for your account");
            return false;
        }

        // Check if the timetable has this course
        if (!timetable.hasSlotsForCourse(courseCode)) {
            // Log failure and display error
            String logMessage = logMessageBase + "FAILURE:" + " (Error: Course not added to student's timetable)";
            CustomLogger.getInstance().error(logMessage);
            view.displayError("You need to add this course to your timetable first");
            return false;
        }

        // Find the course object
        Course course = null;
        for (Course c : courses) {
            if (c.getCourseCode().equals(courseCode)) {
                course = c;
                break;
            }
        }

        // Check if the activity exists in the course
        if (!course.hasActivityWithId(activityId)) {
            // Log failure and display error
            String logMessage = logMessageBase + "FAILURE:" + " (Error: Activity not found in the course)";
            CustomLogger.getInstance().error(logMessage);
            view.displayError("Activity not found in the course");
            return false;
        }

        // Choose the activity in the timetable
        timetable.chooseActivity(courseCode, activityId);

        // Log success
        String logMessage = logMessageBase + "SUCCESS" + " (Activity chosen successfully)";
        CustomLogger.getInstance().info(logMessage);
        view.displaySuccess("Activity chosen successfully");

        return true;
    }

    /**
     * Gets a student's timetable in a readable format
     * @param studentEmail The email of the student
     * @return A string representation of the timetable or an error message
     */
    public String viewTimetable(String studentEmail) {
        // Get current time for logging
        long currentTime = System.currentTimeMillis();

        // Create log message base
        String logMessageBase = currentTime + "," + studentEmail + ",viewTimetable,";

        // Get the student's timetable
        Timetable timetable = getTimetable(studentEmail);
        if (timetable == null) {
            // Log failure
            String logMessage = logMessageBase + "FAILURE:" + " (Error: No timetable found for student)";
            CustomLogger.getInstance().error(logMessage);
            return "No timetable found for your account";
        }

        // Build a formatted timetable view
        StringBuilder result = new StringBuilder();
        result.append("=== Timetable for ").append(studentEmail).append(" ===\n\n");

        List<TimeSlot> slots = timetable.getTimeSlots();
        if (slots.isEmpty()) {
            result.append("No activities in your timetable yet.");
            return result.toString();
        }

        // Display each time slot directly
        for (TimeSlot slot : slots) {
            // Find course information
            String courseName = "";
            for (Course c : courses) {
                if (c.getCourseCode().equals(slot.courseCode)) {
                    courseName = c.getName();
                    break;
                }
            }

            // Find activity type
            String activityType = "Unknown";
            for (Course c : courses) {
                if (c.getCourseCode().equals(slot.courseCode)) {
                    for (Activity a : c.getActivities()) {
                        if (a.hasId(slot.activityId)) {
                            activityType = a.getType();
                            break;
                        }
                    }
                    break;
                }
            }

            result.append(slot.getDay())
                    .append(" | ")
                    .append(slot.getStartTime()).append(" - ").append(slot.getEndTime())
                    .append(" | ").append(slot.courseCode).append(" - ").append(courseName)
                    .append(" (").append(activityType).append(")")
                    .append(slot.isChosen() ? " [CHOSEN]" : "")
                    .append("\n");
        }

        // Log success
        String logMessage = logMessageBase + "SUCCESS";
        CustomLogger.getInstance().info(logMessage);

        return result.toString();
    }

    public boolean removeCourseFromStudentTimetable(String studentEmail, String courseCode) {
        // Get current time for logging
        long currentTime = System.currentTimeMillis();
        // Create log message base
        String logMessageBase = currentTime + "," + studentEmail + ",removeCourseFromStudentTimetable," + courseCode + ",";

        // Check if the course exists
        boolean hasCode = false;
        for (Course course : courses) {
            if (course.hasCode(courseCode)) {
                hasCode = true;
                break;
            }
        }

        if (!hasCode) {
            // Log failure and display error
            String logMessage = logMessageBase + "FAILURE:" + " (Error: Course with that code does not exist)";
            CustomLogger.getInstance().error(logMessage);
            view.displayError("Course with that code does not exist");
            return false;
        }

        boolean haveEmail = false;
        for (Map.Entry<String, Timetable> entry : studentTimetables.entrySet()) {
            if (entry.getKey().equals(studentEmail)) {
                haveEmail = true;
                break;
            }
        }

        if (!haveEmail) {
            // Log failure and display error
            String logMessage = logMessageBase + "FAILURE:" + " (Error: No timetable found for student)";
            CustomLogger.getInstance().error(logMessage);
            view.displayError("No timetable found for your account");
            return false;
        }

        //Timetable is empty
        Timetable timetable = studentTimetables.get(studentEmail);
        if (timetable == null || timetable.getTimeSlots().isEmpty()) {
            // Log failure and display error
            String logMessage = logMessageBase + "FAILURE:" + " (Error: Timetable is empty)";
            CustomLogger.getInstance().error(logMessage);
            view.displayError("Your timetable is empty");
            return false;
        }

        // Check if the course is in the timetable
        if (!timetable.hasSlotsForCourse(courseCode)) {
            // Log failure and display error
            String logMessage = logMessageBase + "FAILURE:" + " (Error: Course not in student's timetable)";
            CustomLogger.getInstance().error(logMessage);
            view.displayError("This course is not in your timetable");
            return false;
        }

        // Remove all slots for this course from the timetable
        timetable.removeSlotsForCourse(courseCode);

        // Log success
        String logMessage = logMessageBase + "SUCCESS";
        CustomLogger.getInstance().info(logMessage);
        view.displayInfo("Course: " + courseCode + " has been successfully removed from your timetable");
        if (timetable.getTimeSlots().isEmpty()) {
            view.displayInfo("Your timetable is now empty");
        }
        return true;
    }

    public Course getCourse(String courseCode) {
        for (Course course : courses) {
            if (course.getCourseCode().equals(courseCode)) {
                return course;
            }
        }
        return null;
    }

    /**
     * Get all courses
     * @return List of all courses
     */
    public List<Course> getAllCourses() {
        return new ArrayList<>(courses);
    }
}
