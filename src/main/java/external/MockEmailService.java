package external;

import java.io.IOException;
import java.util.*;
import java.util.regex.Pattern;
import org.json.simple.JSONArray;
import org.json.simple.JSONObject;
import org.json.simple.parser.JSONParser;
import org.json.simple.parser.ParseException;

import java.io.File;
import java.io.FileReader;
import java.net.URISyntaxException;
import java.net.URL;
import java.nio.file.Paths;

/**
 * A mock Email Service Provider implementation for testing.
 * This does not actually send any emails, just prints email data to standard output.
 */
public class MockEmailService implements EmailService {
    // Color codes from https://stackoverflow.com/questions/4842424/list-of-ansi-color-escape-sequences
    private static final String ANSI_CYAN = "\u001B[36m";
    private static final String ANSI_RESET = "\u001B[0m";
    // From https://owasp.org/www-community/OWASP_Validation_Regex_Repository
    private static final Pattern OWASP_EMAIL_PATTERN = Pattern.compile("^[a-zA-Z0-9_+&*-]+(?:\\.[a-zA-Z0-9_+&*-]+)*@(?:[a-zA-Z0-9-]+\\.)+[a-zA-Z]{2,7}$");


    private final Set<String> validEmails = new HashSet<>();

    // I used the structure of MockAuthenticationService() and repurposed it
    // Create a set of all valid emails
    public MockEmailService() throws URISyntaxException, IOException, ParseException {
        URL dataPath = getClass().getResource("/MockUserData.json");
        Objects.requireNonNull(dataPath);
        File dataFile = Paths.get(dataPath.toURI()).toFile();

        JSONParser parser = new JSONParser();
        JSONArray userDataArray = (JSONArray) parser.parse(new FileReader(dataFile));
        for (Object userData : userDataArray) {
            JSONObject user = (JSONObject) userData;
            String email = (String) user.get("email");
            if (email != null) {
                validEmails.add(email);
            }
        }
    }

    @Override
    public int sendEmail(String sender, String recipient, String subject, String content) {
        if (sender == null || !OWASP_EMAIL_PATTERN.matcher(sender).matches()) {
            return STATUS_INVALID_SENDER_EMAIL;
        }
        if (recipient == null || !OWASP_EMAIL_PATTERN.matcher(recipient).matches()) {
            return STATUS_INVALID_RECIPIENT_EMAIL;
        }

        if (!validEmails.contains(sender)) {
            return STATUS_INVALID_SENDER_EMAIL;
        }

        if (!validEmails.contains(recipient)) {
            return STATUS_INVALID_RECIPIENT_EMAIL;
        }

        if (subject.isEmpty() || content.isEmpty()) {
            return STATUS_UNKNOWN_ERROR;
        }


        System.out.print(ANSI_CYAN);
        System.out.println("Email from " + sender + " to " + recipient);
        System.out.println(subject);
        System.out.println(content);
        System.out.print(ANSI_RESET);
        return STATUS_SUCCESS;
    }
}
