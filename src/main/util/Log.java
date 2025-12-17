package main.util;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.logging.*;

public final class Log {
    private Log() {}

    public static Logger get(String role) {
        Logger logger = Logger.getLogger(role);
        logger.setUseParentHandlers(false);

        if (logger.getHandlers().length == 0) {
            ConsoleHandler handler = new ConsoleHandler();
            handler.setFormatter(new SimpleFormatter() {
                @Override
                public synchronized String format(LogRecord r) {
                    String time = LocalTime.now()
                            .format(DateTimeFormatter.ofPattern("HH:mm:ss.SSS"));
                    return "[" + time + "] [" + role + "] " +
                            r.getMessage() + "\n";
                }
            });
            logger.addHandler(handler);
        }

        return logger;
    }
}

