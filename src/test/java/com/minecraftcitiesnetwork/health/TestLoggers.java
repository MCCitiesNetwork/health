package com.minecraftcitiesnetwork.health;

import java.util.List;
import java.util.logging.Logger;
import org.jetbrains.annotations.NotNull;

public final class TestLoggers {

    private TestLoggers() {
    }

    /** Adds every message to {@code messages} and prints nothing. */
    public static @NotNull Logger loggingTo(@NotNull List<String> messages) {
        Logger logger = Logger.getAnonymousLogger();
        logger.setUseParentHandlers(false);
        logger.setFilter(record -> messages.add(record.getMessage()));
        return logger;
    }
}
