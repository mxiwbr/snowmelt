package com.github.mxiwbr.template.utils;

import com.github.mxiwbr.template.Template;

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

        if (Template.CONFIG.isEnableConsoleLogging()) {

            switch (type) {

                case INFO:
                    Template.LOGGER.info(message);
                    break;
                case ADDITIONAL_INFO:
                    if (Template.CONFIG.isEnableAdditionalConsoleLogging()) {
                        Template.LOGGER.info(message);
                    }
                    break;
                case WARNING:
                    Template.LOGGER.warning(message);
                    break;
                case SEVERE:
                    Template.LOGGER.severe(message);
                    break;

            }

        }

    }

}
