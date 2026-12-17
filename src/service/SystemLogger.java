
package service;

import java.util.logging.Logger;

public class SystemLogger {

    private static final Logger LOGGER =
            Logger.getLogger("UrbanWildlifeRescueSystem");

    private SystemLogger() {
    }

    public static void info(String message) {
        LOGGER.info(message);
    }

    public static void warning(String message) {
        LOGGER.warning(message);
    }

    public static void error(String message, Exception exception) {
        LOGGER.severe(message + " | " + exception.getMessage());
    }
}
