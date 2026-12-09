package com.github.mxiwbr.snowmelt.utils;

import com.github.mxiwbr.snowmelt.SnowMelt;

public class ConsoleUtils {

    /**
     * The types of console logging messages:
     * INFO, ADDITIONAL_INFO, WARNING, SEVERE
     */
    public enum LogType {

        INFO,

        ADDITIONAL_INFO,
        WARNING,
        SEVERE,

    }

    /**
     * Logs something in the console if console logging is enabled in the config.yml
     * @param message the message which should be logged in the server console
     * @param type the type of the log (INFO, ADDITIONAL_INFO, WARNING, SEVERE)
     */
    public static void log(String message, LogType type) {

        if (SnowMelt.CONFIG.isEnableConsoleLogging()) {

            switch (type) {

                case INFO:
                    SnowMelt.LOGGER.info(message);
                    break;
                case ADDITIONAL_INFO:
                    if (SnowMelt.CONFIG.isEnableAdditionalConsoleLogging()) {
                        SnowMelt.LOGGER.info(message);
                    }
                    break;
                case WARNING:
                    SnowMelt.LOGGER.warning(message);
                    break;
                case SEVERE:
                    SnowMelt.LOGGER.severe(message);
                    break;

            }

        }

    }

    /**
     * Sends the "If you think that this is a bug, please create an issue" message in the server console
     */
    public static void logCreateIssueMessage(LogType type) {

        log("If you think that this is a bug, please create a GitHub issue: https://github.com/mxiwbr/capture-biomes/issues", type);

    }

}
