package model;

import java.time.DayOfWeek;
import java.time.LocalDate;
//TODO (CL) - LocalDateTime (?) Random (?)
import java.time.LocalDateTime;  //Used when generated ID
import java.util.Random;

import java.time.LocalTime;
import java.util.List;
//TODO (CL) - add ArrayList and import Lab, Lecture, Tutorial
import java.util.ArrayList;

public class Course {
    private final String courseCode;
    private final String name;
    private final String description;
    private final boolean requiresComputers;
    private final String courseOrganiserName;
    private final String courseOrganiserEmail;
    private final String courseSecretaryName ;
    private final String courseSecretaryEmail;
    private final int requiredTutorials;
    private final int requiredLabs;

    private final List<Activity> activities; // private: encapsulation, preventing direct external access; final: indicates that the activities list itself cannot be reassigned (but the contents of the list can be modified, lieke adding or removing elements). List<Activity>: uses the interface type list instead ot ArratList(concrete implementation), which conforms to the principle of relying on abstraction

    public Course ( String courseCode, String name, String description,
                    boolean requiresComputers, String courseOrganiserName,
                    String courseOrganiserEmail, String courseSecretaryName,
                    String courseSecretaryEmail, int requiredTutorials,
                    int requiredLabs) {

        //TODO (CL) - I add Null check for all the parameters; int > 0 checking
        if (courseCode == null || name == null || description == null ||
            courseOrganiserName == null || courseOrganiserEmail == null ||
            courseSecretaryName == null || courseSecretaryEmail == null) {
            throw new IllegalArgumentException("Course parameters cannot be null");
        }

        if (requiredTutorials < 0 || requiredLabs < 0) {
            throw new IllegalArgumentException("Required tutorials and labs must be non-negative");
        }
        // end added

        this.courseCode = courseCode;
        this.name = name;
        this.description = description;
        this.requiresComputers = requiresComputers;
        this.courseOrganiserName = courseOrganiserName;
        this.courseOrganiserEmail = courseOrganiserEmail;
        this.courseSecretaryName = courseSecretaryName;
        this.courseSecretaryEmail = courseSecretaryEmail;
        this.requiredTutorials = requiredTutorials;
        this.requiredLabs = requiredLabs;
        this.activities = new ArrayList<>();
    }

    //TODO (CL) - Change "type" to "activityType", make it more clear
    public void addActivity(int activityId, String activityType, LocalDate startDate,
                            LocalTime startTime, LocalDate endDate, LocalTime endTime,
                            String location, DayOfWeek day, boolean recorded,
                            int capacity) {

        Activity activity;
        if (hasActivityWithId(activityId)) {
            throw new IllegalArgumentException("Activity with ID " + activityId + " already exists");
        }
        // TODO (CL) - Re-add 'type' and adjust the oder of location and day
        switch (activityType.toUpperCase()) {
            case "LECTURE":
                activity = new Lecture(activityId, activityType, startDate, startTime, endDate, endTime, location, day, recorded) {
                };
                //activities.add(activity);
                break;

            case "TUTORIAL":
                activity = new Tutorial(activityId, activityType, startDate, startTime, endDate, endTime, location, day, capacity);
                //activities.add(activity);
                break;

            case "LAB":
                activity = new Lab(activityId, activityType, startDate, startTime, endDate, endTime, location, day, capacity);
                //activities.add(activity);
                break;
            default:
                throw new IllegalArgumentException("Invalid activity type: " + activityType);
        }
        activities.add(activity);
    }

    public String getCourseCode(){
        return courseCode;
    }

    public String getName(){
        return name;
    }

    public String getDescription(){
        return description;
    }

    public boolean getRequiresComputers(){
        return requiresComputers;
    }

    public String getCourseOrganiserName(){
        return courseOrganiserName;
    }

    public String getCourseOrganiserEmail(){
        return courseOrganiserEmail;
    }

    public String getCourseSecretaryName(){
        return courseSecretaryName;
    }

    public String getCourseSecretaryEmail(){
        return courseSecretaryEmail;
    }

    public int getRequiredTutorials(){
        return requiredTutorials;
    }

    public int getRequiredLabs(){
        return requiredLabs;
    }

    public List<Activity> getActivities() {
        return new ArrayList<>(activities); // Return a copy to prevent external modification
    }

    public void removeActivity(int activityId) {
        //removes the activity with the given ID
        for (Activity activity : activities) {
            if (activity.hasId(activityId)) {
                activities.remove(activity);
                break;
            }
        }
    }

    public boolean hasCode(String code) {
        return this.courseCode.equals(code);
    }

    public boolean hasActivityWithId(int id) {

        boolean idExists = false;

        for (Activity activity : activities) {
            if (activity.hasId(id)){
                idExists = true;
            }
        }

        return idExists;
    }


    public String getActivitiesAsString() {
        StringBuilder fullActivityDetails = new StringBuilder();
        for (Activity activity : activities) {
            // Get activity details through toString()
            String activityDetailsAsString = activity.toString();
            fullActivityDetails.append(activityDetailsAsString).append("\n");
        }
        return fullActivityDetails.toString();
    }

    public boolean isUnrecordedLecture(int activityId) {

        boolean recorded = false;
        //Check each activity to find corresponding ID
        //If that activity is a lecture return if it's recorded
        //else return false
        for (Activity activity : activities) {
            if (activity.hasId(activityId) && activity instanceof Lecture) {
                return !((Lecture) activity).isRecorded();
            }
        }
        return false;
    }

    @Override
    public String toString() {
        return "Course{" +
                "courseCode='" + courseCode + '\'' +
                ", name='" + name + '\'' +
                ", description='" + description + '\'' +
                ", requiresComputers=" + requiresComputers +
                ", courseOrganiserName='" + courseOrganiserName + '\'' +
                ", courseOrganiserEmail='" + courseOrganiserEmail + '\'' +
                ", courseSecretaryName='" + courseSecretaryName + '\'' +
                ", courseSecretaryEmail='" + courseSecretaryEmail + '\'' +
                ", requiredTutorials=" + requiredTutorials +
                ", requiredLabs=" + requiredLabs +
                '}';
    }

    public static int generateID() {
    // generate an id in the format YYYYMMDDhhmmssrr

        LocalDateTime now = LocalDateTime.now();
        String timestamp = String.format("%d%02d%02d%02d%02d%02d",
                now.getYear(),
                now.getMonthValue(),
                now.getDayOfMonth(),
                now.getHour(),
                now.getMinute(),
                now.getSecond());

        Random random = new Random();
        int randomDigits = random.nextInt(100);
        String randomPart = String.format("%02d", randomDigits);

        return Integer.parseInt(timestamp + randomPart);
    }
}

