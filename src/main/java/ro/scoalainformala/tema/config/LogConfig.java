package ro.scoalainformala.tema.config;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.logging.*;

public class LogConfig {

    private LogConfig() {
    }

    public static Logger createFileLogger(String loggerName, Path logFile) {
        Logger logger = Logger.getLogger(loggerName);

        logger.setUseParentHandlers(false);
        for (Handler h : logger.getHandlers()) {
            logger.removeHandler(h);
        }

        try {
            Path parent = logFile.getParent();
            if (parent != null) {
                Files.createDirectories(parent);
            }

            FileHandler fh = new FileHandler(logFile.toString(), true);
            fh.setLevel(Level.ALL);
            fh.setFormatter(new SimpleFormatter() {
                @Override
                public synchronized String format(LogRecord r) {
                    return String.format(
                            "%1$tF %1$tT | %-7s | %s | %s%n",
                            r.getMillis(),
                            r.getLevel().getName(),
                            r.getLoggerName(),
                            r.getMessage()
                    );
                }
            });

            logger.addHandler(fh);
            logger.setLevel(Level.ALL);

        } catch (IOException e) {
            logger.setUseParentHandlers(true);
            logger.log(Level.SEVERE, "Failed to initialize file logger: " + e.getMessage(), e);
        }

        return logger;
    }
}
