package controller;

import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * [EXTRA-5] Login audit log — not required by SRS.
 * Appends one line per login attempt to logs/login_audit.log:
 *   timestamp | email | ip | SUCCESS/FAILURE
 */
public class LoginAuditLogger {

    private static final String LOG_PATH = System.getProperty("catalina.home", ".")
            + "/logs/login_audit.log";
    private static final DateTimeFormatter FMT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public static void log(String email, String ip, boolean success) {
        String line = String.format("%s | %s | %s | %s",
                LocalDateTime.now().format(FMT),
                email,
                ip,
                success ? "SUCCESS" : "FAILURE");
        try (PrintWriter pw = new PrintWriter(new FileWriter(LOG_PATH, true))) {
            pw.println(line);
        } catch (IOException e) {
            System.err.println("[LoginAuditLogger] Could not write to " + LOG_PATH + ": " + e.getMessage());
        }
    }
}
