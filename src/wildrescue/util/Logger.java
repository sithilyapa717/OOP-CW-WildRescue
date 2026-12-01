package wildrescue.util;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Log file writer.
 *
 * @author Y A Sithil Nethsuka Yapa (RGU 2609816)
 */
public class Logger {
    private static final String LOG_FOLDER = "logs";
    private static final String LOG_FILE = "logs/rescue.log";

    private Logger() {
    }

    public static synchronized void info(String message) {
        write("INFO ", message);
    }

    public static synchronized void error(String message) {
        write("ERROR", message);
    }

    private static void write(String level, String message) {
        try {
            File folder = new File(LOG_FOLDER);
            if (!folder.exists()) {
                folder.mkdirs();
            }
            DateTimeFormatter format = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
            String time = LocalDateTime.now().format(format);
            PrintWriter writer = new PrintWriter(new FileWriter(LOG_FILE, true));
            writer.println(time + " [" + level + "] " + message);
            writer.close();
        } catch (IOException e) {
            System.out.println("Warning: could not write to the log file.");
        }
    }
}
