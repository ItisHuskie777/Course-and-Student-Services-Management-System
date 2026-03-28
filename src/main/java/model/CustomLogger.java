package model;

import org.tinylog.Logger;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;

public class CustomLogger {
    private static final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd - HH:mm:ss");
    private static final String GUEST_USER = "GUEST";
    private static final String LOG_FILE_PATH = "system.log";
    
    // Singleton instance
    private static CustomLogger instance = null;
    private final PrintWriter logWriter;
    
    // Private constructor for singleton
    private CustomLogger() {
        try {
            // Create or append to log file
            this.logWriter = new PrintWriter(new FileWriter(LOG_FILE_PATH, true));
        } catch (IOException e) {
            throw new RuntimeException("Failed to initialise logger: " + e.getMessage());
        }
    }

    // Get singleton instance
    public static CustomLogger getInstance() {
        if (instance == null) {
            instance = new CustomLogger();
        }
        return instance;
    }
    
    private void writeToLog(String message) {
        logWriter.println(message);
        logWriter.flush();
    }

    public void info(String message) {
        Logger.info(message);
        writeToLog(message);
    }

    public void info(String userID, String actionName, String inputs) {
        String formattedDateTime = LocalDateTime.now().format(formatter);
        String logMessage = formattedDateTime + " - " + userID + " - " + actionName + " - " + inputs + " - SUCCESS";
        Logger.info(logMessage);
        writeToLog(logMessage);
    }

    public void infoGuest(String actionName, String inputs) {
        String formattedDateTime = LocalDateTime.now().format(formatter);
        String logMessage = formattedDateTime + " - " + GUEST_USER + " - " + actionName + " - " + inputs + " - SUCCESS";
        Logger.info(logMessage);
        writeToLog(logMessage);
    }

    public void error(String userID, String actionName, String inputs, String errorMessage) {
        String formattedDateTime = LocalDateTime.now().format(formatter);
        String logMessage = formattedDateTime + " - " + userID + " - " + actionName + " - " + inputs + " - FAILURE (" + errorMessage + ")";
        Logger.error(logMessage);
        writeToLog(logMessage);
    }

    public void errorGuest(String actionName, String inputs, String errorMessage) {
        String formattedDateTime = LocalDateTime.now().format(formatter);
        String logMessage = formattedDateTime + " - " + GUEST_USER + " - " + actionName + " - " + inputs + " - FAILURE (" + errorMessage + ")";
        Logger.error(logMessage);
        writeToLog(logMessage);
    }

    public void error(String message) {
        Logger.error(message);
        writeToLog(message);
    }
    
    // Ensure resources are properly closed
    @Override
    protected void finalize() {
        if (logWriter != null) {
            logWriter.close();
        }
    }
}